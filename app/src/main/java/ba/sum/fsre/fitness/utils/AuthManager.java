package ba.sum.fsre.fitness.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONException;
import org.json.JSONObject;

public class AuthManager {
    private static final String PREFS_NAME = "auth";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_EMAIL = "email";

    private SharedPreferences prefs;

    public AuthManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public void saveEmail(String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, null);
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }

    public void logout() {
        prefs.edit().clear().apply();
    }

    // === Novo: dohvati UID korisnika iz JWT tokena ===
    public String getUserId() {
        String token = getToken();
        if (token == null) return null;

        try {
            String[] parts = token.split("\\."); // JWT format: header.payload.signature
            String payload = new String(Base64.decode(parts[1], Base64.URL_SAFE));
            JSONObject obj = new JSONObject(payload);
            return obj.getString("sub"); // "sub" je UID korisnika na Supabase
        } catch (JSONException | ArrayIndexOutOfBoundsException e) {
            e.printStackTrace();
            return null;
        }
    }
}
