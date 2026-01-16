# Google Sign-In Setup Guide

## Error Code 10 (DEVELOPER_ERROR) - Configuration Steps

You're getting error code 10 because your Google Cloud Console OAuth client needs to be configured with your app's details.

## Your App Information

- **Package Name**: `com.test.authsigning`
- **SHA-1 Fingerprint**: `D1:49:5C:DE:34:B0:98:75:2F:C6:30:A6:8E:71:E1:96:18:69:9E:98`
- **Web Client ID**: `Your_Web_Client_ID`

## Setup Steps in Google Cloud Console

1. **Go to Google Cloud Console**

   - Visit: https://console.cloud.google.com/apis/credentials?project=fitness-app-6bc71
   - Or navigate to: APIs & Services > Credentials

2. **Create an Android OAuth 2.0 Client ID** (Recommended)

   - Click "Create Credentials" > "OAuth client ID"
   - Select "Android" as the application type
   - Enter the following:
     - **Name**: `AuthSigning Android Client` (or any name you prefer)
     - **Package name**: `com.test.authsigning`
     - **SHA-1 certificate fingerprint**: `D1:49:5C:DE:34:B0:98:75:2F:C6:30:A6:8E:71:E1:96:18:69:9E:98`
   - Click "Create"
   - **Note**: You can use the Web Client ID, but creating an Android client is recommended

3. **Alternative: Configure Web Client ID for Android**

   - If you want to use your existing Web Client ID:
   - Edit the Web Client ID (`274444581047-p4hcap5ia3qrqvcikplqsjhe0rsmgq1q`)
   - Add "Authorized redirect URIs" (though not strictly required for Android)
   - Make sure the OAuth consent screen is configured

4. **Configure OAuth Consent Screen** (if not done)

   - Go to: APIs & Services > OAuth consent screen
   - Fill in the required information:
     - User support email
     - Developer contact information
   - Add scopes:
     - `email`
     - `profile`
     - `openid`
   - Add test users if the app is in testing mode

5. **Enable Google Sign-In API**
   - Go to: APIs & Services > Library
   - Search for "Google Sign-In API" or "Google+ API"
   - Click "Enable" if not already enabled

## Verify Configuration

After completing the steps above:

1. Wait a few minutes for changes to propagate
2. Uninstall and reinstall the app (to clear cached credentials)
3. Try signing in again

## Common Issues

- **SHA-1 mismatch**: Make sure you're using the debug keystore SHA-1 for debug builds
- **Package name mismatch**: Ensure the package name in Google Cloud Console exactly matches `com.test.authsigning`
- **API not enabled**: Make sure Google Sign-In API is enabled in your project
- **OAuth consent screen**: Must be configured before you can use OAuth clients

## Getting SHA-1 for Release Builds

For release builds, you'll need the SHA-1 from your release keystore:

```bash
keytool -list -v -keystore /path/to/your/release.keystore -alias your-key-alias
```

## Testing

After configuration:

1. Clean and rebuild the project
2. Uninstall the app from your device/emulator
3. Install and run again
4. Try signing in with Google
