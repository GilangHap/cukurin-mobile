package com.cukurin.app;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final String TAG = "SplashActivity";
    private static final long MIN_SPLASH_DURATION = 2500; // 2.5 seconds
    private static final long MAX_SPLASH_DURATION = 5000; // 5 seconds timeout
    
    private View rootView;
    private ImageView logoImageView;
    private TextView taglineTextView;
    private ProgressBar loadingProgressBar;
    
    private long startTime;
    private boolean webViewReady = false;
    private boolean animationsComplete = false;
    private boolean hasTransitioned = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        startTime = System.currentTimeMillis();
        
        // Initialize views
        rootView = findViewById(R.id.splashRoot);
        logoImageView = findViewById(R.id.logoImageView);
        taglineTextView = findViewById(R.id.taglineTextView);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);
        
        // Start animations
        startSplashAnimations();
        
        // Preload WebView in background (simulated)
        preloadWebView();
        
        // Set timeout
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!hasTransitioned) {
                // Force transition after max duration
                transitionToMain();
            }
        }, MAX_SPLASH_DURATION);
    }

    private void startSplashAnimations() {
        try {
            // Logo fade in + scale animation (0-800ms)
            ObjectAnimator logoFadeIn = ObjectAnimator.ofFloat(logoImageView, "alpha", 0f, 1f);
            logoFadeIn.setDuration(800);
            
            ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(logoImageView, "scaleX", 0.8f, 1f);
            logoScaleX.setDuration(800);
            logoScaleX.setInterpolator(new OvershootInterpolator());
            
            ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(logoImageView, "scaleY", 0.8f, 1f);
            logoScaleY.setDuration(800);
            logoScaleY.setInterpolator(new OvershootInterpolator());
            
            // Logo animation set
            AnimatorSet logoAnimatorSet = new AnimatorSet();
            logoAnimatorSet.playTogether(logoFadeIn, logoScaleX, logoScaleY);
            logoAnimatorSet.start();
            
            // Tagline typewriter effect (800-2300ms)
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                startTypewriterAnimation();
            }, 800);
            
            // Loading spinner (1200ms onwards)
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (loadingProgressBar != null) {
                        ObjectAnimator loadingFadeIn = ObjectAnimator.ofFloat(loadingProgressBar, "alpha", 0f, 1f);
                        loadingFadeIn.setDuration(400);
                        loadingFadeIn.start();
                    }
                    
                    animationsComplete = true;
                    checkReadyToTransition();
                } catch (Exception e) {
                    Log.e(TAG, "Error showing loading spinner", e);
                    animationsComplete = true;
                    checkReadyToTransition();
                }
            }, 1200);
        } catch (Exception e) {
            Log.e(TAG, "Error starting splash animations", e);
            // Fallback: just transition after minimum duration
            animationsComplete = true;
            checkReadyToTransition();
        }
    }

    private void startTypewriterAnimation() {
        try {
            String fullText = "Ritual Cukur Gentlemen Modern";
            taglineTextView.setText("");
            taglineTextView.setAlpha(1f);
            
            Handler handler = new Handler(Looper.getMainLooper());
            final int[] charIndex = {0};
            
            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    if (charIndex[0] < fullText.length()) {
                        taglineTextView.setText(fullText.substring(0, charIndex[0] + 1));
                        charIndex[0]++;
                        handler.postDelayed(this, 50); // 50ms per character
                    }
                }
            };
            
            handler.post(runnable);
        } catch (Exception e) {
            Log.e(TAG, "Error in typewriter animation", e);
            taglineTextView.setText("Ritual Cukur Gentlemen Modern");
            taglineTextView.setAlpha(1f);
        }
    }

    private void preloadWebView() {
        // Simulate WebView loading (in real implementation, you'd actually load the WebView)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            webViewReady = true;
            checkReadyToTransition();
        }, 1500); // Simulate 1.5s loading time
    }

    private void checkReadyToTransition() {
        long elapsedTime = System.currentTimeMillis() - startTime;
        
        if (webViewReady && animationsComplete && elapsedTime >= MIN_SPLASH_DURATION) {
            // Wait a bit more for smooth experience
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!hasTransitioned) {
                    transitionToMain();
                }
            }, 500);
        }
    }

    private void transitionToMain() {
        if (hasTransitioned) {
            return;
        }
        hasTransitioned = true;
        
        try {
            // Fade out animations
            if (rootView != null) {
                ObjectAnimator fadeOut = ObjectAnimator.ofFloat(rootView, "alpha", 1f, 0f);
                fadeOut.setDuration(500);
                fadeOut.start();
            }
            
            // Transition to MainActivity
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                } catch (Exception e) {
                    Log.e(TAG, "Error transitioning to MainActivity", e);
                    // Fallback: just finish
                    finish();
                }
            }, 500);
        } catch (Exception e) {
            Log.e(TAG, "Error in transition", e);
            // Fallback: just transition immediately
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }
}
