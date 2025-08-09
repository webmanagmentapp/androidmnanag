package com.management.app;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SplashActivity - Displays an animated splash screen before launching the main activity
 * Uses a combination of theme-based splash and animation for a smooth experience
 */
public class SplashActivity extends AppCompatActivity {

    private static final int ANIMATION_DURATION = 1000; // 1 second animation

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Prevent screenshots and screen recording for security
        getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE, 
                           android.view.WindowManager.LayoutParams.FLAG_SECURE);
        
        setContentView(R.layout.activity_splash);

        // Get the logo ImageView
        final ImageView logoImageView = findViewById(R.id.splash_logo);
        
        // Create a fade-in and slight zoom animation
        logoImageView.setAlpha(0f);
        logoImageView.setScaleX(0.8f);
        logoImageView.setScaleY(0.8f);
        
        // Start animation after a small delay to ensure smooth transition from theme
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Animate the logo
            ObjectAnimator fadeAnimator = ObjectAnimator.ofFloat(logoImageView, View.ALPHA, 0f, 1f);
            fadeAnimator.setDuration(ANIMATION_DURATION);
            
            ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(logoImageView, View.SCALE_X, 0.8f, 1f);
            scaleXAnimator.setDuration(ANIMATION_DURATION);
            
            ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(logoImageView, View.SCALE_Y, 0.8f, 1f);
            scaleYAnimator.setDuration(ANIMATION_DURATION);
            
            // Use accelerate-decelerate interpolator for smooth animation
            fadeAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleXAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleYAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            
            // Start animations
            fadeAnimator.start();
            scaleXAnimator.start();
            scaleYAnimator.start();
            
            // Add listener to the fade animator to launch main activity when animation completes
            fadeAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    // Start MainActivity when animation ends
                    startMainActivity();
                }
            });
        }, 100); // Small delay to ensure smooth transition
    }
    
    /**
     * Start the MainActivity and finish the splash screen
     */
    private void startMainActivity() {
        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        // Apply a fade transition
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}