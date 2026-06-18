package com.grademasterafrica.tutor.ui.subscription

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class PlanInfo(
    val name: String,
    val price: String,
    val priceAmount: Int,
    val tier: String,
    val features: List<String>,
    val accentColor: Color,
    val emoji: String,
)

@Composable
fun PaywallScreen(
    onSelectPlan: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val plans = listOf(
        PlanInfo(
            name = "Bronze",
            price = "R99/month",
            priceAmount = 99,
            tier = "bronze",
            features = listOf(
                "100 AI questions per day",
                "All subjects — Grade R to Grade 9",
                "Basic math solver",
                "Standard response speed",
                "English only responses",
            ),
            accentColor = Color(0xFFCD7F32),
            emoji = "\uD83E\uDD49",
        ),
        PlanInfo(
            name = "Gold",
            price = "R150/month",
            priceAmount = 150,
            tier = "gold",
            features = listOf(
                "UNLIMITED AI questions",
                "All subjects — Grade R to Grade 12",
                "Advanced math + science solver",
                "Photo homework help (OCR)",
                "Past paper analysis",
                "Voice input + read-aloud",
                "Multilingual responses",
                "Priority response speed",
            ),
            accentColor = Color(0xFFFFD700),
            emoji = "\uD83E\uDD47",
        ),
        PlanInfo(
            name = "Diamond",
            price = "R250/month",
            priceAmount = 250,
            tier = "diamond",
            features = listOf(
                "Everything in Gold, plus:",
                "University-level tutor (all faculties)",
                "PDF/textbook upload and analysis",
                "Essay writing assistant",
                "Research help + citation guidance",
                "Fastest AI model (Claude/GPT-4o)",
                "Monthly progress report PDF",
                "Fastest priority queue",
            ),
            accentColor = Color(0xFF00BFFF),
            emoji = "\uD83D\uDC8E",
        ),
    )

    var selectedPlan by remember { mutableStateOf("gold") }
    var paymentMethod by remember { mutableStateOf("paypal") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E27))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Choose Your Plan",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Smash Every Exam. Master Every Subject.",
            fontSize = 14.sp,
            color = Color(0xFF9A9A9A),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Plan cards
        plans.forEach { plan ->
            PlanCard(
                plan = plan,
                isSelected = selectedPlan == plan.tier,
                onClick = { selectedPlan = plan.tier },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Payment method toggle
        Text(
            text = "Payment Method",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PaymentMethodButton(
                label = "PayPal",
                isSelected = paymentMethod == "paypal",
                onClick = { paymentMethod = "paypal" },
                modifier = Modifier.weight(1f),
            )
            PaymentMethodButton(
                label = "Yoco (Card)",
                isSelected = paymentMethod == "yoco",
                onClick = { paymentMethod = "yoco" },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Subscribe button
        Button(
            onClick = { onSelectPlan(selectedPlan) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD700),
                contentColor = Color(0xFF0A0E27),
            ),
        ) {
            Text(
                text = "Subscribe Now",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onDismiss) {
            Text("Maybe Later", color = Color(0xFF9A9A9A))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun PlanCard(
    plan: PlanInfo,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (isSelected) plan.accentColor else Color(0xFF3A4070)
    val bgColor = if (isSelected) plan.accentColor.copy(alpha = 0.1f) else Color(0xFF151A35)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = plan.emoji,
                    fontSize = 24.sp,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = plan.accentColor,
                    )
                }
                Text(
                    text = plan.price,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            plan.features.forEach { feature ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF00FF88),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feature,
                        fontSize = 13.sp,
                        color = Color(0xFFCCCCCC),
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (isSelected) Color(0xFFFFD700) else Color(0xFF3A4070)
    val bgColor = if (isSelected) Color(0xFFFFD700).copy(alpha = 0.1f) else Color(0xFF151A35)

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color(0xFFFFD700) else Color(0xFF9A9A9A),
            )
        }
    }
}
