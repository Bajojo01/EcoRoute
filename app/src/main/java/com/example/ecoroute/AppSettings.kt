package com.example.ecoroute

import android.content.Context

// saves simple settings on the phone
object AppSettings {
    private const val fileName = "ecoRouteSettings"
    private const val rememberMeKey = "rememberMe"

    // default is true, so users stay logged in unless they switch it off
    fun isRememberMe(context: Context): Boolean =
        context.getSharedPreferences(fileName, Context.MODE_PRIVATE)
            .getBoolean(rememberMeKey, true)

    fun setRememberMe(context: Context, value: Boolean) {
        context.getSharedPreferences(fileName, Context.MODE_PRIVATE)
            .edit().putBoolean(rememberMeKey, value).apply()
    }
}