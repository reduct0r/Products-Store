package com.example.productsStore

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.productsStore.databinding.ActivityMainBinding
import com.example.productsStore.data.reminder.CartReminderNotifier
import com.example.productsStore.di.AppGraph
import com.example.productsStore.ui.ARG_PRODUCT_ID
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val navHost =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        appBarConfiguration = AppBarConfiguration(setOf(R.id.productsListFragment))
        setupActionBarWithNavController(navController, appBarConfiguration)
        handleNotificationIntent(intent)
        observeNetworkState()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun observeNetworkState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppGraph.observeNetworkConnectivityUseCase().collect { isOnline ->
                    binding.offlineBanner.isVisible = !isOnline
                }
            }
        }
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val productId = intent?.getIntExtra(CartReminderNotifier.EXTRA_PRODUCT_ID, -1) ?: return
        if (productId < 0) return
        intent.removeExtra(CartReminderNotifier.EXTRA_PRODUCT_ID)
        binding.root.post {
            if (navController.currentDestination?.id == R.id.productDetailFragment) {
                navController.popBackStack()
            }
            navController.navigate(
                R.id.productDetailFragment,
                bundleOf(ARG_PRODUCT_ID to productId),
            )
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_cart) {
            if (navController.currentDestination?.id != R.id.cartFragment) {
                navController.navigate(R.id.cartFragment)
            }
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
}
