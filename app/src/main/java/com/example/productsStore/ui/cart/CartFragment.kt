package com.example.productsStore.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.productsStore.R
import com.example.productsStore.databinding.FragmentCartBinding
import com.example.productsStore.di.AppGraph
import com.example.productsStore.ui.ARG_PRODUCT_ID
import kotlinx.coroutines.launch

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CartViewModel by viewModels {
        viewModelFactory {
            initializer {
                CartViewModel(
                    observeCart = AppGraph.observeCartUseCase,
                    clearCart = AppGraph.clearCartUseCase,
                )
            }
        }
    }

    private val adapter = CartListAdapter { productId ->
        findNavController().navigate(
            R.id.action_cartFragment_to_productDetailFragment,
            bundleOf(ARG_PRODUCT_ID to productId),
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding) {
            recycler.layoutManager = LinearLayoutManager(requireContext())
            recycler.adapter = adapter
            clearCartButton.setOnClickListener { viewModel.clearCart() }
        }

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

    private fun render(state: CartState) {
        _binding ?: return
        with(binding) {
            adapter.submitList(state.items)
            emptyText.isVisible = state.isEmpty
            recycler.isVisible = !state.isEmpty
            clearCartButton.isVisible = state.showClearButton
        }
    }
}
