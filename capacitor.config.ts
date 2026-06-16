/// <reference types="@capacitor/splash-screen" />
/// <reference types="@capacitor/push-notifications" />
/// <reference types="@capacitor/status-bar" />

import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.cukurin.app',
  appName: 'CukurIn',
  webDir: 'www',

  // ── Plugin Configuration ──
  plugins: {
    SplashScreen: {
      launchShowDuration: 0, // Disable default splash, use custom
      launchAutoHide: false,
      backgroundColor: '#1F3329',
      androidSplashResourceName: 'splash',
      showSpinner: false,
    },
    PushNotifications: {
      presentationOptions: ['badge', 'sound', 'alert'],
    },
    StatusBar: {
      overlaysWebView: false,
      style: 'DARK',
      backgroundColor: '#000000',
    },
  },

  // ── Android-specific config ──
  android: {
    allowMixedContent: true,
    backgroundColor: '#1F3329',
  },
};

export default config;
