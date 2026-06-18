package com.grademasterafrica.tutor.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SubjectItem(
    val name: String,
    val icon: ImageVector,
    val color: Color,
)

@Composable
fun DashboardScreen(
    userName: String = "Learner",
    subscriptionTier: String = "free",
    dailyStreak: Int = 0,
    onSubjectClick: (String) -> Unit = {},
    onStartChat: () -> Unit = {},
) {
    val subjects = listOf(
        SubjectItem("Maths", Icons.Default.Calculate, Color(0xFFFFD700)),
        SubjectItem("Science", Icons.Default.Science, Color(0xFF00FF88)),
        SubjectItem("English", Icons.Default.MenuBook, Color(0xFF00BFFF)),
        SubjectItem("History", Icons.Default.HistoryEdu, Color(0xFFFF6B00)),
        SubjectItem("Geography", Icons.Default.Public, Color(0xFF9C27B0)),
        SubjectItem("Accounting", Icons.Default.AccountBalance, Color(0xFFCD7F32)),
        SubjectItem("Physics", Icons.Default.Bolt, Color(0xFFFFD700)),
        SubjectItem("Biology", Icons.Default.Biotech, Color(0xFF00FF88)),
        SubjectItem("Computer Science", Icons.Default.Computer, Color(0xFF00BFFF)),
        SubjectItem("IsiZulu", Icons.Default.Translate, Color(0xFFFF6B00)),
        SubjectItem("Afrikaans", Icons.Default.Translate, Color(0xFF9C27B0)),
        SubjectItem("Life Sciences", Icons.Default.Favorite, Color(0xFFE91E63)),
        SubjectItem("Business Studies", Icons.Default.Business, Color(0xFFCD7F32)),
        SubjectItem("Economics", Icons.Default.TrendingUp, Color(0xFFFFD700)),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E27))
            .padding(16.dp),
    ) {
        // Greeting header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Hey $userName! \uD83D\uDC4B",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "Let's crush your studies today!",
                    fontSize = 14.sp,
                    color = Color(0xFF9A9A9A),
                )
            }

            // Tier badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when (subscriptionTier) {
                    "bronze" -> Color(0xFFCD7F32).copy(alpha = 0.2f)
                    "gold" -> Color(0xFFFFD700).copy(alpha = 0.2f)
                    "diamond" -> Color(0xFF00BFFF).copy(alpha = 0.2f)
                    else -> Color(0xFF3A4070)
                },
            ) {
                Text(
                    text = subscriptionTier.replaceFirstChar { it.uppercase() },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (subscriptionTier) {
                        "bronze" -> Color(0xFFCD7F32)
                        "gold" -> Color(0xFFFFD700)
                        "diamond" -> Color(0xFF00BFFF)
                        else -> Color(0xFF9A9A9A)
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily streak card
        if (dailyStreak > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151A35)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "\uD83D\uDD25", fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "$dailyStreak Day Streak!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF6B00),
                        )
                        Text(
                            text = "Keep it up! You're on fire!",
                            fontSize = 12.sp,
                            color = Color(0xFF9A9A9A),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Quick start button
        Button(
            onClick = onStartChat,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD700),
                contentColor = Color(0xFF0A0E27),
            ),
        ) {
            Icon(Icons.Default.Chat, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Ask Your AI Tutor",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Subjects grid
        Text(
            text = "Choose a Subject",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(subjects) { subject ->
                SubjectCard(
                    subject = subject,
                    onClick = { onSubjectClick(subject.name) },
                )
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectItem,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF151A35)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(subject.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = subject.icon,
                    contentDescription = subject.name,
                    modifier = Modifier.size(24.dp),
                    tint = subject.color,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subject.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                maxLines = 2,
            )
        }
    }
}
