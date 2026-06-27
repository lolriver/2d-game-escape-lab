package com.escapelab.gravityshift.store

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import com.escapelab.gravityshift.save.SaveManager

/**
 * Production-ready PlayBillingManager wrapper handling Google Play Billing connections,
 * product queries, product purchases, consumable parsing, and restoration.
 */
class PlayBillingManager(
    private val context: Context,
    private val saveManager: SaveManager
) : BillingManager, PurchasesUpdatedListener {

    private val tag = "PlayBillingManager"
    private var billingClient: BillingClient? = null
    private var isConnected = false
    private var purchaseCallback: ((Boolean) -> Unit)? = null

    init {
        billingClient = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases()
            .build()
    }

    override fun initConnection(onServiceConnected: () -> Unit) {
        val client = billingClient ?: return
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    isConnected = true
                    Log.i(tag, "Google Play Billing Service successfully connected.")
                    onServiceConnected()
                } else {
                    Log.e(tag, "Play Billing Setup failure: ${billingResult.debugMessage}")
                }
            }

            override fun onBillingServiceDisconnected() {
                isConnected = false
                Log.w(tag, "Play Billing Service disconnected. Reconnection will trigger on-demand.")
            }
        })
    }

    override fun queryProducts(productIds: List<String>, onResult: (products: List<StoreProduct>) -> Unit) {
        if (!isConnected) {
            onResult(emptyList())
            return
        }

        val productList = productIds.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient?.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val mappedProducts = productDetailsList.map { details ->
                    val offerPrice = details.oneTimePurchaseOfferDetails?.formattedPrice ?: "N/A"
                    StoreProduct(
                        productId = details.productId,
                        title = details.name,
                        description = details.description,
                        price = offerPrice,
                        isAdRemoval = details.productId.contains("remove_ads")
                    )
                }
                onResult(mappedProducts)
            } else {
                Log.e(tag, "Query products failure: ${billingResult.debugMessage}")
                onResult(emptyList())
            }
        }
    }

    override fun purchaseProduct(activity: Activity, productId: String, onPurchaseCompleted: (success: Boolean) -> Unit) {
        if (!isConnected) {
            onPurchaseCompleted(false)
            return
        }

        purchaseCallback = onPurchaseCompleted

        // Query product details first to get reference for billing flow
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient?.queryProductDetailsAsync(params) { billingResult, detailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && detailsList.isNotEmpty()) {
                val details = detailsList[0]
                val flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(
                        listOf(
                            BillingFlowParams.ProductDetailsParams.newBuilder()
                                .setProductDetails(details)
                                .build()
                        )
                    )
                    .build()

                billingClient?.launchBillingFlow(activity, flowParams)
            } else {
                onPurchaseCompleted(false)
            }
        }
    }

    override fun restorePurchases(onRestoreCompleted: (ownedProductIds: List<String>) -> Unit) {
        if (!isConnected) {
            onRestoreCompleted(emptyList())
            return
        }

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient?.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val ownedIds = purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                    .flatMap { it.products }
                
                // Process and acknowledge purchases if needed
                purchases.forEach { purchase ->
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
                        acknowledgePurchaseIfNeeded(purchase)
                    }
                }
                onRestoreCompleted(ownedIds)
            } else {
                onRestoreCompleted(emptyList())
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    handleSuccessfulPurchase(purchase)
                }
            }
            purchaseCallback?.invoke(true)
            purchaseCallback = null
        } else {
            purchaseCallback?.invoke(false)
            purchaseCallback = null
        }
    }

    private fun handleSuccessfulPurchase(purchase: Purchase) {
        // Consumable vs Non-Consumable
        for (prodId in purchase.products) {
            if (prodId.contains("coins")) {
                // Consumable (e.g., coin packs)
                consumePurchase(purchase)
            } else {
                // Non-Consumable (e.g. ad removal)
                acknowledgePurchaseIfNeeded(purchase)
            }
        }
    }

    private fun consumePurchase(purchase: Purchase) {
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient?.consumeAsync(params) { billingResult, token ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                Log.d(tag, "Purchase consumed successfully: $token")
                // Reward player in save data
                val saveData = saveManager.load()
                val coinReward = if (purchase.products.contains("coins_large")) 5000 else 1000
                saveManager.save(saveData.copy(totalCoins = saveData.totalCoins + coinReward))
            }
        }
    }

    private fun acknowledgePurchaseIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient?.acknowledgePurchase(params) { billingResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                Log.d(tag, "Purchase acknowledged successfully.")
                // Set ad removal flag in save data
                if (purchase.products.any { it.contains("remove_ads") }) {
                    val saveData = saveManager.load()
                    saveManager.save(saveData.copy(unlockedSkins = saveData.unlockedSkins + "no_ads"))
                }
            }
        }
    }

    override fun release() {
        billingClient?.endConnection()
        billingClient = null
    }
}
