package com.example.productsstore.ui.products

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.productsstore.data.ProductRepository
import com.example.productsstore.databinding.ActivityProductsBinding
import com.example.productsstore.ui.detail.ProductDetailActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductsBinding

    private val pageSize by lazy { PageSizeHelper.initialPageSize(resources.displayMetrics) }

    private val viewModel: ProductsViewModel by viewModels {
        ProductsViewModel.Factory(ProductRepository(), pageSize)
    }

    private val adapter = ProductListAdapter { id ->
        startActivity(ProductDetailActivity.intent(this, id))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setTitle(com.example.productsstore.R.string.products_title)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter
        binding.recycler.addOnScrollListener(PaginationScrollListener(pageSize) { viewModel.loadMore() })

        binding.retryButton.setOnClickListener { viewModel.retry() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: ProductsListState) {
        binding.progress.isVisible = state.isLoading
        binding.loadingMore.isVisible = state.isLoadingMore
        binding.errorGroup.isVisible = state.error != null && !state.isLoading
        binding.errorText.text = state.error.orEmpty()
        binding.recycler.isVisible = state.error == null || state.items.isNotEmpty()
        adapter.submitList(state.items)

        val footer = state.footerError
        if (!footer.isNullOrBlank()) {
            Snackbar.make(binding.root, footer, Snackbar.LENGTH_LONG).show()
            viewModel.acknowledgeFooterError()
        }
    }

    private class PaginationScrollListener(
        private val pageSize: Int,
        private val onNeedMore: () -> Unit,
    ) : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            if (dy <= 0) return
            val lm = recyclerView.layoutManager as? LinearLayoutManager ?: return
            val lastVisible = lm.findLastVisibleItemPosition()
            if (lastVisible == RecyclerView.NO_POSITION) return
            val itemCount = recyclerView.adapter?.itemCount ?: 0
            if (itemCount == 0) return
            val quarter = (pageSize / 4).coerceAtLeast(1)
            val thresholdIndex = (itemCount - quarter - 1).coerceAtLeast(0)
            if (lastVisible >= thresholdIndex) {
                onNeedMore()
            }
        }
    }
}
