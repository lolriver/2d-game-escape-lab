package com.escapelab.gravityshift.ads

import android.app.Activity
import android.util.Log
import android.widget.FrameLayout
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * Production-ready AdMob implementation utilizing Google Mobile Ads SDK.
 * Includes fallback logic, test unit ids, and lifecycle hooks.
 */
class AdmobAdManager(private val activity: Activity) : AdManager {

    private val tag = "AdmobAdManager"

    // Test Ad Unit IDs (provided by Google for development verification)
    private val bannerTestId = "ca-app-pub-3940256099942544/6300978111"
    private val interstitialTestId = "ca-app-pub-3940256099942544/1033173712"
    private val rewardedTestId = "ca-app-pub-3940256099942544/5224354917"

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private var isInitialized = false

    override fun init() {
        if (isInitialized) return
        MobileAds.initialize(activity) { status ->
            isInitialized = true
            Log.d(tag, "AdMob MobileAds initialized: $status")
            // Preload fullscreen ads for seamless presentation
            loadInterstitial(activity)
            loadRewarded(activity)
        }
    }

    override fun loadBanner(activity: Activity, container: FrameLayout) {
        if (!isInitialized) return
        activity.runOnUiThread {
            container.removeAllViews()
            val adView = AdView(activity).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = bannerTestId
            }
            container.addView(adView)
            val adRequest = AdRequest.Builder().build()
            adView.loadAd(adRequest)
            Log.d(tag, "Banner Ad load request dispatched.")
        }
    }

    override fun loadInterstitial(activity: Activity) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            activity,
            interstitialTestId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    Log.d(tag, "Interstitial Ad successfully preloaded.")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    Log.e(tag, "Interstitial Ad loading failed: ${error.message}")
                }
            }
        )
    }

    override fun showInterstitial(activity: Activity, onAdClosed: () -> Unit) {
        val ad = interstitialAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(tag, "Interstitial dismissed.")
                    interstitialAd = null
                    loadInterstitial(activity) // Preload next
                    onAdClosed()
                }

                override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                    Log.e(tag, "Failed to present Interstitial: ${error.message}")
                    interstitialAd = null
                    onAdClosed()
                }
            }
            ad.show(activity)
        } else {
            Log.d(tag, "Interstitial ad was requested but was not ready. Invoking completion fallback.")
            loadInterstitial(activity)
            onAdClosed()
        }
    }

    override fun loadRewarded(activity: Activity) {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            activity,
            rewardedTestId,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    Log.d(tag, "Rewarded Ad successfully preloaded.")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    Log.e(tag, "Rewarded Ad failed to load: ${error.message}")
                }
            }
        )
    }

    override fun showRewarded(activity: Activity, onRewardEarned: (coins: Int) -> Unit, onAdClosed: () -> Unit) {
        val ad = rewardedAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(tag, "Rewarded Ad dismissed.")
                    rewardedAd = null
                    loadRewarded(activity) // Preload next
                    onAdClosed()
                }

                override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                    Log.e(tag, "Failed to present Rewarded Ad: ${error.message}")
                    rewardedAd = null
                    onAdClosed()
                }
            }
            ad.show(activity) { rewardItem ->
                val amount = rewardItem.amount
                Log.d(tag, "User earned reward: $amount")
                onRewardEarned(amount)
            }
        } else {
            Log.d(tag, "Rewarded ad not ready. Triggering callback fallback.")
            loadRewarded(activity)
            onAdClosed()
        }
    }
}
