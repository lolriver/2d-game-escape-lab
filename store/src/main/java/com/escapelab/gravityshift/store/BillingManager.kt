package com.escapelab.gravityshift.store

import android.app.Activity

/**
 * Interface detailing In-App Purchases (IAP) and Store management.
 */
interface BillingManager {
    /**
     * Initializes connections to Google Play Billing Services.
     */
    fun initConnection(onServiceConnected: () -> Unit)

    /**
     * Queries available products (e.g. coin packs, remove ads).
     */
    fun queryProducts(productIds: List<String>, onResult: (products: List<StoreProduct>) -> Unit)

    /**
     * Triggers the Google Play purchase flow for a specified product.
     */
    fun purchaseProduct(activity: Activity, productId: String, onPurchaseCompleted: (success: Boolean) -> Unit)

    /**
     * Reconnects and queries owned purchases to restore previous transactions.
     */
    fun restorePurchases(onRestoreCompleted: (ownedProductIds: List<String>) -> Unit)

    /**
     * Releases active BillingClient references.
     */
    fun release()
}

/**
 * Data container representing a product inside the store.
 */
data class StoreProduct(
    val productId: String,
    val title: String,
    val description: String,
    val price: String,
    val isAdRemoval: Boolean
)
