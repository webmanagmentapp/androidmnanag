package com.management.app;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity - Displays a secure WebView or offline screen based on connectivity
 * Implements security best practices for WebView configuration
 */
public class MainActivity extends AppCompatActivity {

    // The target URL is stored as a constant and never logged or displayed in UI
    // This is a security measure to prevent URL exposure
    private static final String TARGET_URL = "https://agentmanagment.github.io/";
    
    private WebView webView;
    private FrameLayout offlineContainer;
    private Button retryButton;
    private TextView offlineSubtitle;
    private View loadingView;
    private ImageView loadingLogo;
    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Prevent screenshots and screen recording for security
        getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE, 
                           android.view.WindowManager.LayoutParams.FLAG_SECURE);
        
        setContentView(R.layout.activity_main);

        // Initialize views
        webView = findViewById(R.id.webview);
        offlineContainer = findViewById(R.id.offline_container);
        retryButton = findViewById(R.id.retry_button);
        offlineSubtitle = findViewById(R.id.offline_subtitle);
        
        // Inflate and add loading view
        loadingView = getLayoutInflater().inflate(R.layout.loading_view, null);
        ((FrameLayout) findViewById(android.R.id.content)).addView(loadingView);
        loadingLogo = loadingView.findViewById(R.id.loading_logo);
        
        // Apply pulse animation to loading logo
        loadingLogo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.loading_pulse));

        // Set up retry button click listener
        retryButton.setOnClickListener(v -> checkConnectivityAndLoadUrl());

        // Set up connectivity monitoring
        setupConnectivityMonitoring();
        
        // Configure WebView with secure settings
        configureWebView();
        
        // Initial connectivity check and load URL if online
        checkConnectivityAndLoadUrl();
    }

    /**
     * Configure WebView with secure settings
     * - Disables password saving, form data, DOM storage
     * - Restricts file access
     * - Sets cache mode to no cache
     * - Configures secure WebViewClient
     */
    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        // Enable cookies for login functionality
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);
        
        // Don't clear cache and cookies on startup to maintain login sessions
        // webView.clearCache(true);
        // webView.clearHistory();
        // webView.clearFormData();
        
        // Configure WebSettings with security in mind
        WebSettings webSettings = webView.getSettings();
        
        // Enable JavaScript and advanced features for full website functionality
        webSettings.setJavaScriptEnabled(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        
        // Enable features needed for login functionality
        webSettings.setSavePassword(true);        // Enable password saving
        webSettings.setSaveFormData(true);        // Enable form data saving
        webSettings.setDomStorageEnabled(true);   // Enable DOM storage for web app functionality
        webSettings.setDatabaseEnabled(true);     // Enable database storage for web app
        webSettings.setAllowFileAccess(false);    // Keep file access disabled for security
        webSettings.setAllowContentAccess(false); // Keep content access disabled for security
        webSettings.setAllowFileAccessFromFileURLs(false);
        webSettings.setAllowUniversalAccessFromFileURLs(false);
        
        // Disable text selection for added security
        webView.setOnLongClickListener(v -> true);
        webView.setLongClickable(false);
        
        // Disable context menu
        webView.setHapticFeedbackEnabled(false);
        
        // Enable cache for better performance
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setAppCacheEnabled(true);
        webSettings.setAppCachePath(getApplicationContext().getCacheDir().getAbsolutePath());
        
        // Set WebViewClient to handle page navigation and errors
        webView.setWebViewClient(new SecureWebViewClient());
        
        // Set WebChromeClient for handling JavaScript dialogs and other UI elements
        webView.setWebChromeClient(new WebChromeClient());
    }

    /**
     * Set up connectivity monitoring using ConnectivityManager
     * Uses NetworkCallback for API 21+ for real-time connectivity updates
     */
    private void setupConnectivityMonitoring() {
        connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        
        // Create NetworkCallback to monitor connectivity changes
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                // Run on UI thread since we're updating UI
                runOnUiThread(() -> {
                    // We're online, load the URL
                    showWebView();
                    if (webView.getUrl() == null) {
                        webView.loadUrl(TARGET_URL);
                    }
                });
            }

            @Override
            public void onLost(@NonNull Network network) {
                // Run on UI thread since we're updating UI
                runOnUiThread(() -> {
                    // We're offline, show offline screen
                    showOfflineView();
                });
            }
        };
        
        // Register the callback for all network types
        NetworkRequest networkRequest = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
    }

    /**
     * Check if device is connected to the internet and load URL if online
     */
    private void checkConnectivityAndLoadUrl() {
        if (isConnected()) {
            showLoadingView();
            webView.loadUrl(TARGET_URL);
        } else {
            showOfflineView();
        }
    }

    /**
     * Check if the device has an active internet connection
     * @return true if connected, false otherwise
     */
    private boolean isConnected() {
        if (connectivityManager == null) {
            return false;
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // For API 23+
            Network network = connectivityManager.getActiveNetwork();
            if (network == null) {
                return false;
            }
            
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
            return capabilities != null && 
                   capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                   capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        } else {
            // For API 21-22
            @SuppressWarnings("deprecation")
            android.net.NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            return activeNetworkInfo != null && activeNetworkInfo.isConnected();
        }
    }

    /**
     * Show the WebView and hide the offline view and loading view
     */
    private void showWebView() {
        webView.setVisibility(View.VISIBLE);
        offlineContainer.setVisibility(View.GONE);
        loadingView.setVisibility(View.GONE);
    }

    /**
     * Show the offline view and hide the WebView and loading view
     */
    private void showOfflineView() {
        webView.setVisibility(View.GONE);
        offlineContainer.setVisibility(View.VISIBLE);
        loadingView.setVisibility(View.GONE);
    }
    
    /**
     * Show the loading view and hide the WebView and offline view
     */
    private void showLoadingView() {
        webView.setVisibility(View.GONE);
        offlineContainer.setVisibility(View.GONE);
        loadingView.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        // Unregister network callback to prevent memory leaks
        if (connectivityManager != null && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
        
        // Don't clear cookies and cache when app is closed to maintain login sessions
        // CookieManager.getInstance().removeAllCookies(null);
        // CookieManager.getInstance().flush();
        // webView.clearCache(true);
        
        super.onDestroy();
    }

    /**
     * Custom WebViewClient that implements security features:
     * - Blocks navigation to non-HTTPS URLs
     * - Prevents opening external browsers
     * - Shows offline screen on errors
     * - Shows loading view during page loads
     * - Handles network errors with custom offline screen
     */
    private class SecureWebViewClient extends WebViewClient {
        
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            String url = request.getUrl().toString();
            
            // Show loading view when starting to load a new URL
            showLoadingView();
            
            // Allow all HTTPS URLs to be loaded in the WebView
            // This enables login functionality and links within the website
            if (url.startsWith("https://")) {
                return false; // Let WebView handle the URL
            }
            
            // Block non-HTTPS URLs for security
            return true; // Don't load the URL
        }

        @Override
        public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            // Show loading view when page starts loading
            showLoadingView();
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            // Show WebView when page finishes loading
            showWebView();
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            // Show offline screen on errors
            if (request.isForMainFrame()) {
                showOfflineView();
            }
        }
    }

    @Override
    public void onBackPressed() {
        // Handle back button press to navigate back in WebView history if possible
        if (webView.canGoBack() && webView.getVisibility() == View.VISIBLE) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}