package com.example.hivehub.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

object SecurityUtils {
    private const val PREFS_NAME = "HiveHubSecurePrefs"

    fun getEncryptedPrefs(context: Context): SharedPreferences {
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        
        return EncryptedSharedPreferences.create(
            PREFS_NAME,
            masterKeyAlias,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveToken(context: Context, token: String) {
        getEncryptedPrefs(context).edit().putString("auth_token", token).apply()
    }

    fun getToken(context: Context): String? {
        return getEncryptedPrefs(context).getString("auth_token", null)
    }

    fun clearToken(context: Context) {
        getEncryptedPrefs(context).edit().remove("auth_token").apply()
    }
}
