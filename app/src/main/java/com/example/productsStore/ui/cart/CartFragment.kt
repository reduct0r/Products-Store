package com.example.productsStore.ui.cart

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
import com.example.productsStore.R
import com.example.productsStore.databinding.FragmentCartBinding
import com.example.productsStore.di.AppGraph
import com.example.productsStore.ui.ARG_PRODUCT_ID
import kotlinx.coroutines.launch
import ru.tinkoff.kotea.android.storeViaViewModel
import ru.tinkoff.kotea.core.Store

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    internal var storeFactory: (() -> Store<CartState, CartEvent, CartEffect>)? = null

    private val store by storeViaViewModel {
        storeFactory?.invoke() ?: createCartStore(
            observeCart = AppGraph.observeCartUseCase,
            clearCart = AppGraph.clearCartUseCase,
        )
    }

    private val adapter = CartListAdapter { productId ->
        store.dispatch(CartIntent.OpenProduct(productId))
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
            clearCartButton.setOnClickListener { store.dispatch(CartIntent.ClearCart) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                store.state.collect { render(it) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                store.news.collect { effect ->
                    if (effect is CartEffect.NavigateToProductDetail) {
                        findNavController().navigate(
                            R.id.action_cartFragment_to_productDetailFragment,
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
