package com.example.productsStore.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.productsStore.AppGraph
import com.example.productsStore.R
import com.example.productsStore.databinding.FragmentProductDetailBinding
import com.example.productsStore.ui.ARG_PRODUCT_ID
import com.example.productsStore.ui.asString
import kotlinx.coroutines.launch

class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!

    private val productId: Int
        get() = requireArguments().getInt(ARG_PRODUCT_ID)

    private val viewModel: ProductDetailViewModel by viewModels {
        viewModelFactory {
            initializer {
                ProductDetailViewModel(
                    getProductDetail = AppGraph.getProductDetailUseCase,
                    productId = productId,
                )
            }
        }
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
        binding.retryButton.setOnClickListener { viewModel.load() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun render(state: ProductDetailState) {
        if (_binding == null) return
        with(binding) {
            when (state) {
                ProductDetailState.Loading -> {
                    progress.isVisible = true
                    errorGroup.isVisible = false
                    scrollContent.isVisible = false
                }
                is ProductDetailState.Error -> {
                    progress.isVisible = false
                    errorGroup.isVisible = true
                    scrollContent.isVisible = false
                    errorText.text = state.message.asString(requireContext())
                }
                is ProductDetailState.Content -> {
                    progress.isVisible = false
                    errorGroup.isVisible = false
                    scrollContent.isVisible = true
                    val p = state.product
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
}
