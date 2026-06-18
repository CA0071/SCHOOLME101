package com.grademasterafrica.tutor.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class SubscriptionStatus(
    val tier: String = "free",
    val expiresAt: String? = null,
    val questionsRemaining: Int = 5,
    val questionsUsed: Int = 0,
    val dailyLimit: Int = 5,
)

@Singleton
class SubscriptionManager @Inject constructor() {

    private val _status = MutableStateFlow(SubscriptionStatus())
    val status: StateFlow<SubscriptionStatus> = _status

    private val baseUrl: String = "https://grademasterafrica.vercel.app"

    suspend fun checkStatus(userId: String) {
        try {
            val url = "$baseUrl/api/subscription/status?userId=$userId"
            // HTTP call to check subscription status
            // In production, use Ktor client
            _status.value = SubscriptionStatus(tier = "free", questionsRemaining = 5)
        } catch (e: Exception) {
            // Default to free tier on error
            _status.value = SubscriptionStatus()
        }
    }

    fun canAskQuestion(): Boolean {
        val current = _status.value
        return current.tier == "gold" || current.tier == "diamond" || current.questionsRemaining > 0
    }

    fun decrementQuestions() {
        val current = _status.value
        if (current.tier != "gold" && current.tier != "diamond") {
            _status.value = current.copy(
                questionsRemaining = (current.questionsRemaining - 1).coerceAtLeast(0),
                questionsUsed = current.questionsUsed + 1,
            )
        }
    }

    fun updateTier(tier: String, expiresAt: String?) {
        val limit = when (tier) {
            "bronze" -> 100
            "gold" -> -1
            "diamond" -> -1
            else -> 5
        }
        _status.value = SubscriptionStatus(
            tier = tier,
            expiresAt = expiresAt,
            questionsRemaining = if (limit == -1) -1 else limit,
            dailyLimit = limit,
        )
    }
}
