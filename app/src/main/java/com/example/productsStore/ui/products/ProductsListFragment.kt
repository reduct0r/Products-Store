package com.example.productsStore.ui.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.productsStore.R
import com.example.productsStore.databinding.FragmentProductsListBinding
import com.example.productsStore.di.AppGraph
import com.example.productsStore.ui.ARG_PRODUCT_ID
import com.example.productsStore.ui.asString
import com.example.productsStore.ui.navigateSafely
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ru.tinkoff.kotea.android.storeViaViewModel

class ProductsListFragment : Fragment() {

    private var _binding: FragmentProductsListBinding? = null
    private val binding get() = _binding!!

    private var footerErrorConsumed = false

    private val pageSize by lazy { PageSizeHelper.initialPageSize(resources.displayMetrics) }

    private val store by storeViaViewModel {
        createProductsStore(
            getProductsPage = AppGraph.getProductsPageUseCase,
            pageSize = pageSize,
        )
    }

    private val adapter = ProductListAdapter { id ->
        store.dispatch(ProductsIntent.OpenProduct(id))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProductsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding) {
            recycler.layoutManager = LinearLayoutManager(requireContext())
            recycler.adapter = adapter
            recycler.addOnScrollListener(
                PaginationScrollListener(pageSize) { store.dispatch(ProductsIntent.LoadMore) },
            )
            retryButton.setOnClickListener { store.dispatch(ProductsIntent.Retry) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                store.state.collect { render(it) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                store.news.collect { effect ->
                    if (effect is ProductsEffect.NavigateToProductDetail) {
                        findNavController().navigateSafely(
                            R.id.action_productsListFragment_to_productDetailFragment,
                            bundleOf(ARG_PRODUCT_ID to effect.productId),
                        )
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun render(state: ProductsListState) {
        _binding ?: return
        with(binding) {
            progress.isVisible = state.isLoading
            loadingMore.isVisible = state.isLoadingMore
            errorGroup.isVisible = state.error != null && !state.isLoading
            errorText.text = state.error?.asString(requireContext()).orEmpty()
            val showList = state.error == null && state.items.isNotEmpty()
            recycler.isVisible = showList
            emptyText.isVisible = !state.isLoading &&
                state.error == null &&
                state.items.isEmpty()
            adapter.submitList(state.items)

            if (!state.showFooterError) {
                footerErrorConsumed = false
            } else if (!footerErrorConsumed) {
                Snackbar.make(root, getString(R.string.load_error), Snackbar.LENGTH_LONG).show()
                footerErrorConsumed = true
                store.dispatch(ProductsIntent.AcknowledgeFooterError)
            }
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
