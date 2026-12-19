package com.example.nizam

import android.content.Context
import java.security.MessageDigest

object AuthStore {
    private const val FILE = "nizam_auth"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    private fun hash(email: String, password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest("$email:$password".toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun isLoggedIn(context: Context): Boolean =
        prefs(context).getString("current_email", null) != null

    fun currentName(context: Context): String {
        val p = prefs(context)
        val email = p.getString("current_email", null) ?: return ""
        return p.getString("name_$email", "") ?: ""
    }

    fun register(context: Context, name: String, email: String, password: String): Boolean {
        val key = email.trim().lowercase()
        val p = prefs(context)
        if (p.contains("hash_$key")) return false
        p.edit()
            .putString("name_$key", name.trim())
            .putString("hash_$key", hash(key, password))
            .putString("current_email", key)
            .apply()
        return true
    }

    fun login(context: Context, email: String, password: String): Boolean {
        val key = email.trim().lowercase()
        val p = prefs(context)
        val saved = p.getString("hash_$key", null) ?: return false
        if (saved != hash(key, password)) return false
        p.edit().putString("current_email", key).apply()
        return true
    }

    fun logout(context: Context) {
        prefs(context).edit().remove("current_email").apply()
    }
}