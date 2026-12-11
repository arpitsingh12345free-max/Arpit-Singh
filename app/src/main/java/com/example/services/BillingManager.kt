package com.example.services

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SubscriptionPlanUi(
  val productId: String,
  val title: String,
  val formattedPrice: String,
  val periodLabel: String,
  val badge: String? = null,
)

data class BillingUiState(
  val isConnected: Boolean = false,
  val isLoading: Boolean = false,
  val plans: List<SubscriptionPlanUi> = defaultPlans(),
  val statusMessage: String? = null,
) {
  companion object {
    const val PRODUCT_MONTHLY = "kinetic210_pro_monthly"
    const val PRODUCT_YEARLY = "kinetic210_pro_yearly"

    fun defaultPlans(): List<SubscriptionPlanUi> =
      listOf(
        SubscriptionPlanUi(
          productId = PRODUCT_YEARLY,
          title = "Kinetic 210 Pro Yearly",
          formattedPrice = "$39.99",
          periodLabel = "per year • Save 44%",
          badge = "Best value",
        ),
        SubscriptionPlanUi(
          productId = PRODUCT_MONTHLY,
          title = "Kinetic 210 Pro Monthly",
          formattedPrice = "$5.99",
          periodLabel = "per month",
        ),
      )
  }
}

class BillingManager(
  context: Context,
  private val onEntitlementChanged: (Boolean) -> Unit,
) {

  private val _state = MutableStateFlow(BillingUiState())
  val state: StateFlow<BillingUiState> = _state.asStateFlow()

  private var productDetailsMap: Map<String, ProductDetails> = emptyMap()

  private val purchasesUpdatedListener =
    PurchasesUpdatedListener { billingResult, purchases ->
      when (billingResult.responseCode) {
        BillingClient.BillingResponseCode.OK -> {
          purchases?.forEach { handlePurchase(it) }
        }
        BillingClient.BillingResponseCode.USER_CANCELED -> {
          _state.update { it.copy(statusMessage = "Purchase canceled.") }
        }
        else -> {
          _state.update {
            it.copy(statusMessage = "Play Billing: ${billingResult.debugMessage.ifBlank { "Unavailable (${billingResult.responseCode})" }}")
          }
        }
      }
    }

  private val billingClient: BillingClient =
    BillingClient.newBuilder(context.applicationContext)
      .setListener(purchasesUpdatedListener)
      .enablePendingPurchases(
        PendingPurchasesParams.newBuilder().enableOneTimeProducts().enablePrepaidPlans().build()
      )
      .build()

  fun startConnection() {
    if (billingClient.isReady) {
      queryProducts()
      restorePurchases(silent = true)
      return
    }
    _state.update { it.copy(isLoading = true) }
    billingClient.startConnection(
      object : BillingClientStateListener {
        override fun onBillingSetupFinished(billingResult: BillingResult) {
          if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            _state.update { it.copy(isConnected = true, isLoading = false, statusMessage = null) }
            queryProducts()
            restorePurchases(silent = true)
          } else {
            _state.update {
              it.copy(
                isConnected = false,
                isLoading = false,
                statusMessage =
                  "Google Play Billing unavailable on this device (${billingResult.debugMessage.ifBlank { billingResult.responseCode.toString() }}).",
              )
            }
          }
        }

        override fun onBillingServiceDisconnected() {
          _state.update { it.copy(isConnected = false) }
        }
      }
    )
  }

  private fun queryProducts() {
    val productList =
      listOf(BillingUiState.PRODUCT_MONTHLY, BillingUiState.PRODUCT_YEARLY).map { id ->
        QueryProductDetailsParams.Product.newBuilder()
          .setProductId(id)
          .setProductType(BillingClient.ProductType.SUBS)
          .build()
      }
    val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()
    billingClient.queryProductDetailsAsync(params) { result, detailsList ->
      if (result.responseCode == BillingClient.BillingResponseCode.OK && detailsList.isNotEmpty()) {
        productDetailsMap = detailsList.associateBy { it.productId }
        val mapped =
          detailsList.map { pd ->
            val offer = pd.subscriptionOfferDetails?.firstOrNull()
            val price =
              offer?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice ?: "--"
            val isYearly = pd.productId == BillingUiState.PRODUCT_YEARLY
            SubscriptionPlanUi(
              productId = pd.productId,
              title = pd.title,
              formattedPrice = price,
              periodLabel = if (isYearly) "per year • Best value" else "per month",
              badge = if (isYearly) "Best value" else null,
            )
          }
        _state.update { it.copy(plans = mapped.sortedByDescending { p -> p.productId.contains("yearly") }) }
      }
    }
  }

  fun launchPurchase(activity: Activity, productId: String) {
    val details = productDetailsMap[productId]
    if (!billingClient.isReady || details == null) {
      _state.update {
        it.copy(
          statusMessage =
            "Google Play Store subscription products are not configured in this test environment yet."
        )
      }
      return
    }
    val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
    if (offerToken == null) {
      _state.update { it.copy(statusMessage = "No active subscription offer found.") }
      return
    }
    val productParams =
      BillingFlowParams.ProductDetailsParams.newBuilder()
        .setProductDetails(details)
        .setOfferToken(offerToken)
        .build()
    val flowParams =
      BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(productParams)).build()
    billingClient.launchBillingFlow(activity, flowParams)
  }

  fun restorePurchases(silent: Boolean = false) {
    if (!billingClient.isReady) {
      if (!silent) {
        _state.update {
          it.copy(statusMessage = "Cannot reach Google Play Billing to restore purchases.")
        }
      }
      return
    }
    val params =
      QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
    billingClient.queryPurchasesAsync(params) { result, purchases ->
      if (result.responseCode == BillingClient.BillingResponseCode.OK) {
        val active = purchases.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        purchases.forEach { handlePurchase(it) }
        onEntitlementChanged(active)
        if (!silent) {
          _state.update {
            it.copy(
              statusMessage =
                if (active) "Pro subscription restored!" else "No active Pro subscriptions found."
            )
          }
        }
      } else if (!silent) {
        _state.update { it.copy(statusMessage = "Restore failed: ${result.debugMessage}") }
      }
    }
  }

  private fun handlePurchase(purchase: Purchase) {
    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
      onEntitlementChanged(true)
      _state.update { it.copy(statusMessage = "Kinetic 210 Pro unlocked!") }
      if (!purchase.isAcknowledged) {
        val ackParams =
          AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
        billingClient.acknowledgePurchase(ackParams) {}
      }
    }
  }

  fun clearStatusMessage() {
    _state.update { it.copy(statusMessage = null) }
  }

  fun endConnection() {
    if (billingClient.isReady) {
      billingClient.endConnection()
    }
  }
}
