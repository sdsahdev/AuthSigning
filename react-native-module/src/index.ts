import { NativeModules, Platform } from "react-native";

const { GoogleSignInSDK, FacebookSignInSDK } = NativeModules;

export interface GoogleUser {
  id: string;
  email: string | null;
  displayName: string | null;
  photoUrl: string | null;
  idToken: string | null;
  serverAuthCode: string | null;
}

class GoogleSignIn {
  /**
   * Initialize the Google Sign-In SDK
   * @param webClientId Your Web Client ID from Google Cloud Console
   * @returns Promise that resolves when initialization is complete
   */
  async initialize(webClientId: string): Promise<void> {
    if (Platform.OS !== "android") {
      throw new Error("Google Sign-In SDK is only available on Android");
    }
    if (!GoogleSignInSDK) {
      throw new Error("Google Sign-In SDK native module is not available");
    }
    return GoogleSignInSDK.initialize(webClientId);
  }

  /**
   * Sign in with Google
   * @returns Promise that resolves with user information on success
   */
  async signIn(): Promise<GoogleUser> {
    if (Platform.OS !== "android") {
      throw new Error("Google Sign-In SDK is only available on Android");
    }
    if (!GoogleSignInSDK) {
      throw new Error("Google Sign-In SDK native module is not available");
    }
    return GoogleSignInSDK.signIn();
  }

  /**
   * Sign out the current user
   * @returns Promise that resolves when sign out is complete
   */
  async signOut(): Promise<void> {
    if (Platform.OS !== "android") {
      throw new Error("Google Sign-In SDK is only available on Android");
    }
    if (!GoogleSignInSDK) {
      throw new Error("Google Sign-In SDK native module is not available");
    }
    return GoogleSignInSDK.signOut();
  }

  /**
   * Revoke access and sign out
   * @returns Promise that resolves when access is revoked
   */
  async revokeAccess(): Promise<void> {
    if (Platform.OS !== "android") {
      throw new Error("Google Sign-In SDK is only available on Android");
    }
    if (!GoogleSignInSDK) {
      throw new Error("Google Sign-In SDK native module is not available");
    }
    return GoogleSignInSDK.revokeAccess();
  }

  /**
   * Get the last signed-in account (if any)
   * @returns Promise that resolves with user information or null
   */
  async getLastSignedInAccount(): Promise<GoogleUser | null> {
    if (Platform.OS !== "android") {
      throw new Error("Google Sign-In SDK is only available on Android");
    }
    if (!GoogleSignInSDK) {
      throw new Error("Google Sign-In SDK native module is not available");
    }
    return GoogleSignInSDK.getLastSignedInAccount();
  }

  /**
   * Check if user is currently signed in
   * @returns Promise that resolves with boolean indicating sign-in status
   */
  async isSignedIn(): Promise<boolean> {
    if (Platform.OS !== "android") {
      throw new Error("Google Sign-In SDK is only available on Android");
    }
    if (!GoogleSignInSDK) {
      throw new Error("Google Sign-In SDK native module is not available");
    }
    return GoogleSignInSDK.isSignedIn();
  }
}

export default new GoogleSignIn();

export interface FacebookUser {
  id: string;
  email: string | null;
  name: string | null;
  firstName: string | null;
  lastName: string | null;
  pictureUrl: string | null;
  accessToken: string | null;
}

class FacebookSignInClient {
  /**
   * Initialize the Facebook Sign-In SDK
   * @param appId Your Facebook App ID
   */
  async initialize(appId: string): Promise<void> {
    if (Platform.OS !== "android") {
      throw new Error("Facebook Sign-In SDK is only available on Android");
    }
    if (!FacebookSignInSDK) {
      throw new Error("Facebook Sign-In SDK native module is not available");
    }
    return FacebookSignInSDK.initialize(appId);
  }

  /**
   * Sign in with Facebook
   * @param permissions Optional permissions list (default: ["email","public_profile"])
   */
  async signIn(permissions?: string[]): Promise<FacebookUser> {
    if (Platform.OS !== "android") {
      throw new Error("Facebook Sign-In SDK is only available on Android");
    }
    if (!FacebookSignInSDK) {
      throw new Error("Facebook Sign-In SDK native module is not available");
    }
    if (permissions && permissions.length > 0) {
      return FacebookSignInSDK.signInWithPermissions(permissions);
    }
    return FacebookSignInSDK.signIn();
  }

  /**
   * Sign out the current user
   */
  async signOut(): Promise<void> {
    if (Platform.OS !== "android") {
      throw new Error("Facebook Sign-In SDK is only available on Android");
    }
    if (!FacebookSignInSDK) {
      throw new Error("Facebook Sign-In SDK native module is not available");
    }
    return FacebookSignInSDK.signOut();
  }

  /**
   * Check if user is currently signed in
   */
  async isSignedIn(): Promise<boolean> {
    if (Platform.OS !== "android") {
      throw new Error("Facebook Sign-In SDK is only available on Android");
    }
    if (!FacebookSignInSDK) {
      throw new Error("Facebook Sign-In SDK native module is not available");
    }
    return FacebookSignInSDK.isSignedIn();
  }

  /**
   * Get current access token (if any)
   */
  async getCurrentAccessToken(): Promise<string | null> {
    if (Platform.OS !== "android") {
      throw new Error("Facebook Sign-In SDK is only available on Android");
    }
    if (!FacebookSignInSDK) {
      throw new Error("Facebook Sign-In SDK native module is not available");
    }
    return FacebookSignInSDK.getCurrentAccessToken();
  }

  /**
   * Get current user (basic token-derived info; may not include email/name)
   */
  async getCurrentUser(): Promise<FacebookUser | null> {
    if (Platform.OS !== "android") {
      throw new Error("Facebook Sign-In SDK is only available on Android");
    }
    if (!FacebookSignInSDK) {
      throw new Error("Facebook Sign-In SDK native module is not available");
    }
    return FacebookSignInSDK.getCurrentUser();
  }

  /**
   * Fetch full user info via Graph API (requires valid token)
   */
  async fetchCurrentUserInfo(): Promise<FacebookUser | null> {
    if (Platform.OS !== "android") {
      throw new Error("Facebook Sign-In SDK is only available on Android");
    }
    if (!FacebookSignInSDK) {
      throw new Error("Facebook Sign-In SDK native module is not available");
    }
    return FacebookSignInSDK.fetchCurrentUserInfo();
  }
}

export const FacebookSignIn = new FacebookSignInClient();
