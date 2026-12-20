package com.example.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PlayBillingManager(
    context: Context,
    private val onPurchaseVerified: (itemId: String, priceLabel: String) -> Unit,
    private val onBillingMessage: (String, Boolean) -> Unit
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady

    private val _statusText = MutableStateFlow("Connecting to Google Play...")
    val statusText: StateFlow<String> = _statusText

    private val _formattedPrices = MutableStateFlow<Map<String, String>>(emptyMap())
    val formattedPrices: StateFlow<Map<String, String>> = _formattedPrices

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            com.android.billingclient.api.PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    companion object {
        val PRODUCT_ID_MAP = mapOf(
            "Emoji" to "karma_emoji",
            "Face" to "karma_face",
            "Dog" to "karma_dog",
            "Cloth" to "karma_cloth",
            "Voice" to "karma_voice",
            "Bundle" to "karma_bundle",
            "Horse" to "karma_horse",
            "Invisible" to "karma_invisible"
        )

        private val REVERSE_MAP = PRODUCT_ID_MAP.entries.associate { (k, v) -> v to k }
    }

    fun startConnection() {
        if (billingClient.isReady) {
            queryProducts()
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _isReady.value = true
                    _statusText.value = "Google Play Billing Connected"
                    queryProducts()
                } else {
                    _isReady.value = false
                    _statusText.value = "Play Billing unavailable (${result.debugMessage.ifBlank { "publish products in Play Console" }})"
                }
            }

            override fun onBillingServiceDisconnected() {
                _isReady.value = false
                _statusText.value = "Play Billing disconnected"
            }
        })
    }

    private fun queryProducts() {
        val productList = PRODUCT_ID_MAP.values.map { productId ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { result, detailsList ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK && detailsList.isNotEmpty()) {
                val priceMap = mutableMapOf<String, String>()
                detailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                    val itemId = REVERSE_MAP[details.productId]
                    val price = details.oneTimePurchaseOfferDetails?.formattedPrice
                    if (itemId != null && !price.isNullOrBlank()) {
                        priceMap[itemId] = price
                    }
                }
                _formattedPrices.value = priceMap
                _statusText.value = "Live Play Console Products: ${detailsList.size}"
            } else {
                _statusText.value = "Play Billing ready — upload in-app IDs in Play Console for live charge"
            }
        }
    }

    /**
     * Attempts to launch Google Play's real purchase sheet.
     * Returns true if Play sheet launched, false if product isn't active in Play Console yet.
     */
    fun launchPurchase(activity: Activity, itemId: String): Boolean {
        val productId = PRODUCT_ID_MAP[itemId] ?: return false
        val details = productDetailsMap[productId] ?: return false
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            onBillingMessage("Play Billing: ${result.debugMessage}", true)
            return false
        }
        return true
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    handlePurchase(purchase)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                onBillingMessage("Purchase cancelled", false)
            }
            else -> {
                Log.w("PlayBilling", "Billing error: ${result.responseCode} ${result.debugMessage}")
                onBillingMessage("Play Billing error: ${result.debugMessage.ifBlank { result.responseCode.toString() }}", true)
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
        if (!purchase.isAcknowledged) {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(params) { ackResult ->
                if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    grantFromPurchase(purchase)
                } else {
                    onBillingMessage("Purchase acknowledge failed", true)
                }
            }
        } else {
            grantFromPurchase(purchase)
        }
    }

    private fun grantFromPurchase(purchase: Purchase) {
        purchase.products.forEach { productId ->
            val itemId = REVERSE_MAP[productId] ?: return@forEach
            val priceLabel = _formattedPrices.value[itemId] ?: "Google Play"
            onPurchaseVerified(itemId, priceLabel)
        }
    }

    fun endConnection() {
        try {
            billingClient.endConnection()
        } catch (_: Exception) {
        }
    }
}
