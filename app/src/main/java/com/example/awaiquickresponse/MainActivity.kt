package com.example.awaiquickresponse

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.example.awaiquickresponse.databinding.ActivityMainBinding
import com.google.android.material.switchmaterial.SwitchMaterial


class MainActivity : AppCompatActivity() {

    // View Bindings
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up Toolbar
        val toolbar = binding.mainContentInclude.toolbarInclude.toolbar
        setSupportActionBar(toolbar)

        // Connect to the NavHostFragment container that manages fragments and navigation
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // burger (Bind fragments to burger menu)
        appBarConfiguration = AppBarConfiguration(
            setOf(R.id.homeFragment, R.id.aboutFragment, R.id.profileFragment),
            binding.drawerLayout
        )

        // Toolbar and appbar configuration for hamburger/back button handling
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration)

        // Drawer Menu Item Click Handling
        binding.navView.setNavigationItemSelectedListener { menuItem ->

            val handled = NavigationUI.onNavDestinationSelected(menuItem, navController)
            if (handled) {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            }
            handled
        }

        // language toggle
        val languageSwitch = binding.mainContentInclude.toolbarInclude.toolbar.findViewById<SwitchMaterial>(R.id.languageSwitch)

        languageSwitch.setOnCheckedChangeListener { _, isChecked ->
            val newLocale = if (isChecked) "mi" else "en"
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(newLocale)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return NavigationUI.navigateUp(navController, appBarConfiguration)
    }

    // Method to enable/disable burger for back button
    fun setDrawerEnabled(enable: Boolean) {
        val lockMode = if (enable) {
            DrawerLayout.LOCK_MODE_UNLOCKED
        } else  {
            DrawerLayout.LOCK_MODE_LOCKED_CLOSED
        }
        binding.drawerLayout.setDrawerLockMode(lockMode)
    }

    // Handle menu item clicks on toolbar when using custom behaviours
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return super.onOptionsItemSelected(item)
    }
}