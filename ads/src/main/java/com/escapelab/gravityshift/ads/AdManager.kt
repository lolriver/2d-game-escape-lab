package com.escapelab.gravityshift.ads

import android.app.Activity
import android.widget.FrameLayout

/**
 * Interface detailing ad network wrappers (AdMob integration).
 */
interface AdManager {
    /**
     * Initializes the Mobile Ads SDK.
     */
    fun init()

    /**
     * Loads and inserts a banner ad view inside a container layout.
     */
    fun loadBanner(activity: Activity, container: FrameLayout)

    /**
     * Pre-loads an interstitial (full-screen interstitial ad).
     */
    fun loadInterstitial(activity: Activity)

    /**
     * Shows the loaded interstitial if ready.
     */
    fun showInterstitial(activity: Activity, onAdClosed: () -> Unit)

    /**
     * Pre-loads a rewarded video ad (e.g. for extra lives or coins).
     */
    fun loadRewarded(activity: Activity)

    /**
     * Shows the loaded rewarded video if ready, granting rewards on completion.
     */
    fun showRewarded(activity: Activity, onRewardEarned: (coins: Int) -> Unit, onAdClosed: () -> Unit)
}
