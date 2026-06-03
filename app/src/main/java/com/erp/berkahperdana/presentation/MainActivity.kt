package com.erp.berkahperdana.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.view.Menu
import android.view.MenuItem
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.erp.berkahperdana.R

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private val ENTERPRISE_URL = "https://enterprise.pages.dev"

    // AUDIT FIX: Launcher must be declared at class level before STARTED state
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle granted/denied if necessary
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        webView = findViewById(R.id.webView)
        setupWebView()
        checkPermissions()
        setupBackPress()
        
        webView.loadUrl(ENTERPRISE_URL)
    }

    private fun setupWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
        settings.useWideViewPort = true
        settings.userAgentString = "BerkahPerdanaApp/1.0 (Android ${Build.VERSION.RELEASE})"
        
        CookieManager.getInstance().setAcceptCookie(true)
        webView.webViewClient = object : WebViewClient() {}
    }

    private fun checkPermissions() {
        val permissions = mutableListOf(Manifest.permission.INTERNET)
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        
        val missing = permissions.filter { 
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED 
        }
        
        if (missing.isNotEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Permissions Required")
                .setMessage("App needs necessary permissions to function correctly.")
                .setPositiveButton("Allow") { _, _ ->
                    requestPermissionLauncher.launch(missing.toTypedArray())
                }
                .setNegativeButton("Exit") { _, _ -> finishAffinity() }
                .setCancelable(false)
                .show()
        }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack() else finish()
            }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_close -> { closeApp(); true }
            R.id.menu_restart -> { restartApp(); true }
            R.id.menu_update -> { openUpdate(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun closeApp() {
        AlertDialog.Builder(this).setTitle("Close App").setMessage("Force close?")
            .setPositiveButton("Close") { _, _ -> Process.killProcess(Process.myPid()) }
            .setNegativeButton("Cancel", null).show()
    }

    private fun restartApp() {
        AlertDialog.Builder(this).setTitle("Restart").setMessage("Restart app?")
            .setPositiveButton("Restart") { _, _ ->
                webView.clearCache(true)
                val intent = Intent(this, SplashActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                Runtime.getRuntime().exit(0)
            }
            .setNegativeButton("Cancel", null).show()
    }

    private fun openUpdate() {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("$ENTERPRISE_URL/download")))
    }
}
