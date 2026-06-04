package com.example.productsStore.ui.cart

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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
import com.example.productsStore.ui.navigateSafely
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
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
            setCartReminderEnabled = AppGraph.setCartReminderEnabledUseCase,
            isCartReminderEnabled = AppGraph.isCartReminderEnabledUseCase,
        )
    }

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            store.dispatch(CartIntent.ReminderChecked(true))
        } else if (_binding != null) {
            setReminderCheckedSilently(false)
        }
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
            clearCartButton.setOnClickListener { showClearCartConfirmation() }
            bindReminderCheckBox()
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
                        findNavController().navigateSafely(
                            R.id.action_cartFragment_to_productDetailFragment,
                            bundleOf(ARG_PRODUCT_ID to effect.productId),
                        )
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding?.reminderCheckBox?.setOnCheckedChangeListener(null)
        super.onDestroyView()
        _binding = null
    }

    private fun showClearCartConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.clear_cart_confirm_title)
            .setMessage(R.string.clear_cart_confirm_message)
            .setPositiveButton(R.string.clear_cart_confirm_positive) { _, _ ->
                store.dispatch(CartIntent.ClearCart)
                Snackbar.make(binding.root, R.string.cart_cleared, Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.clear_cart_confirm_negative, null)
            .show()
    }

    private fun bindReminderCheckBox() {
        binding.reminderCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && adapter.itemCount == 0) {
                setReminderCheckedSilently(false)
                Snackbar.make(binding.root, R.string.cart_reminder_requires_items, Snackbar.LENGTH_SHORT)
                    .show()
                return@setOnCheckedChangeListener
            }
            if (isChecked && needsNotificationPermission() && !hasNotificationPermission()) {
                setReminderCheckedSilently(false)
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                return@setOnCheckedChangeListener
            }
            store.dispatch(CartIntent.ReminderChecked(isChecked))
        }
    }

    private fun setReminderCheckedSilently(checked: Boolean) {
        binding.reminderCheckBox.setOnCheckedChangeListener(null)
        binding.reminderCheckBox.isChecked = checked
        bindReminderCheckBox()
    }

    private fun render(state: CartState) {
        _binding ?: return
        with(binding) {
            adapter.submitList(state.items)
            emptyText.isVisible = state.isEmpty
            recycler.isVisible = !state.isEmpty
            clearCartButton.isVisible = state.showClearButton
            reminderCheckBox.isEnabled = !state.isEmpty
            if (reminderCheckBox.isChecked != state.reminderEnabled) {
                setReminderCheckedSilently(state.reminderEnabled)
            }
        }
    }

    private fun needsNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    private fun hasNotificationPermission(): Boolean =
        !needsNotificationPermission() ||
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
}
