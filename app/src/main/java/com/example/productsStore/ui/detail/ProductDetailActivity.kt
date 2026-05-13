package com.example.productsstore.ui.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.productsstore.data.ProductRepository
import com.example.productsstore.databinding.ActivityProductDetailBinding
import kotlinx.coroutines.launch

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding

    private val productId: Int by lazy {
        intent.getIntExtra(EXTRA_PRODUCT_ID, INVALID_ID)
    }

    private val viewModel: ProductDetailViewModel by viewModels {
        ProductDetailViewModel.Factory(ProductRepository(), productId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (productId == INVALID_ID) {
            finish()
            return
        }
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setTitle(com.example.productsstore.R.string.product_detail_title)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.retryButton.setOnClickListener { viewModel.load() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: ProductDetailState) {
        binding.progress.isVisible = state is ProductDetailState.Loading
        binding.errorGroup.isVisible = state is ProductDetailState.Error
        binding.scrollContent.isVisible = state is ProductDetailState.Content

        when (state) {
            is ProductDetailState.Error -> {
                binding.errorText.text = state.message
            }
            is ProductDetailState.Content -> {
                val p = state.product
                binding.detailTitle.text = p.title
                binding.detailDescription.text = p.description
                binding.detailRating.text = getString(com.example.productsstore.R.string.detail_rating_format, p.rating)
                binding.detailPrice.text = getString(com.example.productsstore.R.string.product_price_format, p.price)
                binding.detailWeight.text = getString(com.example.productsstore.R.string.detail_weight_format, p.weight)
                binding.detailAvailability.text = p.availabilityStatus
                binding.detailWarranty.text = p.warrantyInformation
            }
            ProductDetailState.Loading -> Unit
        }
    }

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
        private const val INVALID_ID = -1

        fun intent(context: Context, productId: Int): Intent =
            Intent(context, ProductDetailActivity::class.java).putExtra(EXTRA_PRODUCT_ID, productId)
    }
}
