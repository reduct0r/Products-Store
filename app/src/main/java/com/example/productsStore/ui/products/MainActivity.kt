package com.example.productsstore.ui.products

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.productsstore.data.ProductRepository
import com.example.productsstore.databinding.ActivityProductsBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductsBinding

    private val pageSize by lazy { PageSizeHelper.initialPageSize(resources.displayMetrics) }

    private val viewModel: ProductsViewModel by viewModels {
        ProductsViewModel.Factory(ProductRepository(), pageSize)
    }

    private val adapter = ProductListAdapter(onItemClick = { })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setTitle(com.example.productsstore.R.string.products_title)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.retryButton.setOnClickListener { viewModel.retry() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: ProductsListState) {
        binding.progress.isVisible = state.isLoading
        binding.errorGroup.isVisible = state.error != null && !state.isLoading
        binding.errorText.text = state.error.orEmpty()
        binding.recycler.isVisible = state.error == null || state.items.isNotEmpty()
        adapter.submitList(state.items)
    }
}
