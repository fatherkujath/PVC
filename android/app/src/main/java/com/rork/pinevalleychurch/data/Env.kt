package com.rork.pinevalleychurch.data

import com.rork.pinevalleychurch.BuildConfig
import com.rork.pinevalleychurch.Config

/**
 * Safe accessors for public environment variables.
 * Values are injected at build time into BuildConfig (from the project's
 * .env file), with the auto-generated Config object as a fallback.
 */
object Env {
    private fun value(buildConfigValue: String, name: String): String =
        buildConfigValue.ifEmpty { Config.allValues[name].orEmpty() }

    val bibleApiKey: String
        get() = value(BuildConfig.EXPO_PUBLIC_BIBLE_API_KEY, "EXPO_PUBLIC_BIBLE_API_KEY")

    val youtubeApiKey: String
        get() = value(BuildConfig.EXPO_PUBLIC_YOUTUBE_API_KEY, "EXPO_PUBLIC_YOUTUBE_API_KEY")

    val youtubeChannelId: String
        get() = value(BuildConfig.EXPO_PUBLIC_YOUTUBE_CHANNEL_ID, "EXPO_PUBLIC_YOUTUBE_CHANNEL_ID")

    val functionsUrl: String
        get() = value(BuildConfig.EXPO_PUBLIC_RORK_FUNCTIONS_URL, "EXPO_PUBLIC_RORK_FUNCTIONS_URL")

    val supabaseProjectUrl: String
        get() = value(BuildConfig.EXPO_PUBLIC_SUPABASE_PROJECT_URL, "EXPO_PUBLIC_SUPABASE_PROJECT_URL")

    val pcoAppId: String
        get() = value(BuildConfig.EXPO_PUBLIC_PCO_APP_ID, "EXPO_PUBLIC_PCO_APP_ID")

    val pcoSecret: String
        get() = value(BuildConfig.EXPO_PUBLIC_PCO_SECRET, "EXPO_PUBLIC_PCO_SECRET")
}
