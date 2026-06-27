package com.escapelab.gravityshift.analytics

import android.util.Log

/**
 * Concrete AnalyticsManager that logs event traces to Logcat.
 * In production, this wrapper would delegate directly to FirebaseAnalytics.
 */
class LogcatAnalyticsManager : AnalyticsManager {

    private val tag = "GameAnalytics"

    override fun init() {
        Log.i(tag, "Analytics engine successfully initialized.")
    }

    override fun logEvent(name: String, params: Map<String, Any>) {
        val paramString = params.entries.joinToString(", ") { "${it.key}=${it.value}" }
        Log.i(tag, "Event Logged -> Name: '$name' | Params: [$paramString]")
    }

    override fun setUserProperty(name: String, value: String) {
        Log.i(tag, "User Property Updated -> Name: '$name' = '$value'")
    }

    override fun logScreenView(screenName: String) {
        Log.i(tag, "Screen Viewed -> Screen Name: '$screenName'")
    }
}
