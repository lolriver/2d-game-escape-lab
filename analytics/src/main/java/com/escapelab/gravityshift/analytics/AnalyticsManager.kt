package com.escapelab.gravityshift.analytics

/**
 * Interface detailing custom event logging contracts (Firebase / Custom analytics).
 */
interface AnalyticsManager {
    /**
     * Prepares the analytics logger.
     */
    fun init()

    /**
     * Logs a basic event.
     */
    fun logEvent(name: String, params: Map<String, Any> = emptyMap())

    /**
     * Sets user profile properties (e.g. current level reached, skin selected).
     */
    fun setUserProperty(name: String, value: String)

    /**
     * Tracks screen views.
     */
    fun logScreenView(screenName: String)
}
