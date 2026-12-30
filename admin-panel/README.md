# Kisan Mitra — Admin Web Panel

This standalone Admin Web Panel shares the exact same Cloud Firestore database (`ai-studio-android-kisanmit-1f0d6f1e-5f67-43c8-8ebb-d611367b27f1`) and security rules as the Kisan Mitra Android Farmer App.

## Admin Access
- **Bootstrapped Super Admin**: Sign in with Google using `funinlife786@gmail.com` (verified email).
- **Additional Admins / Content Managers**: A Super Admin can add documents in the `admin_users/{uid}` Firestore collection with `role: "content_manager"` or `"super_admin"` and `active: true`.
- **In-App Android Admin Panel**: Also built directly into the Android app under **Profile -> Admin Panel** for verified admins (zero extra setup required).

## Running the Standalone Web Admin Panel
1. In Firebase Console (`gen-lang-client-0240296578`), open **Project Settings -> Your apps -> Add Web App** and copy your Web `apiKey`.
2. Paste that `apiKey` into `admin-panel/app.js` replacing `REPLACE_WITH_WEB_API_KEY_FROM_FIREBASE_CONSOLE`.
3. Ensure your hosting domain (or `localhost`) is added under **Authentication -> Settings -> Authorized domains**.
4. Serve the directory locally:
   ```bash
   npx serve admin-panel
   ```
5. Sign in with Google to add, edit, publish/unpublish, or delete Crop Guides, Government Schemes, Mandi Prices, Notifications, and resolve Farmer Complaints. Every change syncs live to all connected Android Farmer Apps.
