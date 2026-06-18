package com.grademasterafrica.tutor.data

import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * API Client for Grade Master Africa backend (Vercel proxy).
 * All AI calls and payment processing go through this proxy.
 * The APK NEVER contains API keys directly.
 */
@Singleton
class ApiClient @Inject constructor() {

    companion object {
        // Update this to your actual Vercel deployment URL
        const val BASE_URL = "https://grademasterafrica.vercel.app"
    }

    // Chat endpoint
    val chatUrl = "$BASE_URL/api/chat"

    // Payment endpoints
    val paypalCreateOrderUrl = "$BASE_URL/api/payment/paypal/create-order"
    val paypalCaptureOrderUrl = "$BASE_URL/api/payment/paypal/capture-order"
    val yocoChargeUrl = "$BASE_URL/api/payment/yoco/charge"

    // Auth endpoints
    val googleAuthUrl = "$BASE_URL/api/auth/google"

    // Subscription endpoint
    val subscriptionStatusUrl = "$BASE_URL/api/subscription/status"
}

@Serializable
data class ChatRequest(
    val messages: List<ChatMessage>,
    val subject: String? = null,
    val grade: String? = null,
    val userId: String? = null,
    val subscriptionTier: String = "free",
)

@Serializable
data class ChatMessage(
    val role: String,
    val content: String,
)

@Serializable
data class PayPalCreateOrderRequest(
    val userId: String,
    val plan: String,
)

@Serializable
data class PayPalCreateOrderResponse(
    val orderId: String,
    val approvalUrl: String? = null,
)

@Serializable
data class PayPalCaptureRequest(
    val orderId: String,
    val userId: String,
    val plan: String,
)

@Serializable
data class YocoChargeRequest(
    val token: String,
    val userId: String,
    val plan: String,
)

@Serializable
data class PaymentResponse(
    val success: Boolean,
    val subscriptionTier: String? = null,
    val expiresAt: String? = null,
    val error: String? = null,
)

@Serializable
data class GoogleAuthRequest(
    val idToken: String,
)

@Serializable
data class GoogleAuthResponse(
    val userId: String,
    val token: String,
    val email: String,
    val name: String,
)
