package com.example.productsStore.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.example.productsStore.R
import com.example.productsStore.databinding.FragmentProductDetailBinding
import com.example.productsStore.di.AppGraph
import com.example.productsStore.ui.ARG_PRODUCT_ID
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ru.tinkoff.kotea.android.storeViaViewModel
import ru.tinkoff.kotea.core.Store

class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!

    private val productId: Int
        get() = requireArguments().getInt(ARG_PRODUCT_ID)

    internal var storeFactory: (() -> Store<ProductDetailState, ProductDetailEvent, ProductDetailEffect>)? = null

    private val store by storeViaViewModel {
        storeFactory?.invoke() ?: createProductDetailStore(
            getProductDetail = AppGraph.getProductDetailUseCase,
            addToCart = AppGraph.addToCartUseCase,
            productId = productId,
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding) {
            retryButton.setOnClickListener { store.dispatch(ProductDetailIntent.Retry) }
            addToCartButton.setOnClickListener { store.dispatch(ProductDetailIntent.AddToCart) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                store.state.collect { render(it) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                store.news.collect { effect ->
                    if (effect is ProductDetailEffect.AddedToCart) {
                        showAddedToCartSnackbar()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding?.detailImage?.let { Glide.with(this).clear(it) }
        super.onDestroyView()
        _binding = null
    }

    private fun render(state: ProductDetailState) {
        _binding ?: return
        with(binding) {
            when (state) {
                ProductDetailState.Loading -> {
                    progress.isVisible = true
                    errorGroup.isVisible = false
                    scrollContent.isVisible = false
                    addToCartButton.isVisible = false
                    Glide.with(detailImage).clear(detailImage)
                }
                ProductDetailState.Error -> {
                    progress.isVisible = false
                    errorGroup.isVisible = true
                    scrollContent.isVisible = false
                    addToCartButton.isVisible = false
                    errorText.text = getString(R.string.load_error)
                    Glide.with(detailImage).clear(detailImage)
                }
                is ProductDetailState.Content -> {
                    progress.isVisible = false
                    errorGroup.isVisible = false
                    scrollContent.isVisible = true
                    addToCartButton.isVisible = true
                    staleBanner.isVisible = state.isDataStale
                    val p = state.product
                    bindImage(p.imageUrl)
                    detailTitle.text = p.title
                    detailDescription.text = p.description
                    detailRating.text = getString(R.string.detail_rating_format, p.rating)
                    detailPrice.text = getString(R.string.product_price_format, p.price)
                    detailWeight.text = getString(R.string.detail_weight_format, p.weight)
                    detailAvailability.text = p.availabilityStatus
                    detailWarranty.text = p.warrantyInformation
                }
            }
        }
    }

    private fun showAddedToCartSnackbar() {
        val activity = requireActivity()
        val toolbar = activity.findViewById<View>(R.id.toolbar)
        val offlineBanner = activity.findViewById<View>(R.id.offlineBanner)
        val anchor = when {
            offlineBanner?.isVisible == true -> offlineBanner
            toolbar != null -> toolbar
            else -> null
        }
        val snackbar = Snackbar.make(
            activity.window.decorView,
            getString(R.string.added_to_cart),
            Snackbar.LENGTH_SHORT,
        )
        anchor?.let { snackbar.setAnchorView(it) }
        snackbar.show()
    }

    private fun bindImage(imageUrl: String) {
        val imageView = binding.detailImage
        if (imageUrl.isBlank()) {
            imageView.isVisible = false
            Glide.with(imageView).clear(imageView)
            return
        }
        imageView.isVisible = true
        Glide.with(imageView)
            .load(imageUrl)
            .centerCrop()
            .placeholder(R.drawable.outline_book_24)
            .error(R.drawable.outline_book_24)
            .into(imageView)
    }
}
