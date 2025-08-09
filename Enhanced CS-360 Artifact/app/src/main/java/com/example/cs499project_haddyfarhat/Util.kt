package com.example.cs499project_haddyfarhat

import android.Manifest
import android.app.Activity
import androidx.core.content.edit
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

const val SHARED_PREFERENCES_NAME = "Preferences"
const val SMS_REQUEST_CODE = 1
const val PROCESSED_KEY = "welcome_settings_processed"
const val STOCK_KEY = "minimum_stock"
const val SMS_KEY = "sms_enabled"

// General purpose show toast function, displays a message for a short period of time
fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

// Get preference function, allows for easy access to a preference
inline fun <reified T> getPreference(context: Context, key: String, default: T): T {
    val preferences: SharedPreferences = context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE)

    return when (T::class) {
        Boolean::class -> preferences.getBoolean(key, default as Boolean) as T
        String::class -> preferences.getString(key, default as? String ?: "") as T
        Int::class -> preferences.getInt(key, default as Int) as T
        Float::class -> preferences.getFloat(key, default as Float) as T
        else -> throw IllegalArgumentException("Provided preference type is not supported: ${T::class}")
    }
}

// Set preference function, allows for easy modification to a preference
fun setPreference(context: Context, key: String, value: Any) {
    val preferences: SharedPreferences = context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE)

    preferences.edit() {
        when(value) {
            is Boolean -> putBoolean(key, value)
            is String -> putString(key, value)
            is Int -> putInt(key, value)
            is Float -> putFloat(key, value)
            else -> throw IllegalArgumentException("Provided preference type is not supported: ${value::class}")
        }
        apply()
    }
}

// Request permission to send SMS notifications when the setting is toggled
fun requestSMSPermission(context: Context) {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS)
        != PackageManager.PERMISSION_GRANTED
    ) {
        if (context is Activity) {
            ActivityCompat.requestPermissions(
                context,
                arrayOf(
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.READ_SMS,
                    Manifest.permission.SEND_SMS
                ),
                SMS_REQUEST_CODE
            )
        } else {
            throw IllegalArgumentException("Context must be an activity")
        }
    }
}