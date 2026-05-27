package com.zerocode.studio.ui.screens.building

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zerocode.studio.data.model.BuildProgress
import com.zerocode.studio.data.model.BuildStatus
import com.zerocode.studio.ui.theme.*

@Composable
fun BuildingScreen(
    projectId: Long,
    onBuildComplete: (String) -> Unit,
    viewModel: BuildingViewModel = hiltViewModel()
) {
    val progress by viewModel.buildProgress.collectAsStateWithLifecycle()

    LaunchedEffect(projectId) {
        viewModel.startBuild(projectId)
    }

    // Navigate on completion
    LaunchedEffect(progress.status) {
        if (progress.status == BuildStatus.FINISHED && progress.buildId != null) {
            onBuildComplete(progress.buildId!!)
        }
    }

    // Spinning animation for loading indicator
    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "spinRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0E1A), Color(0xFF111320))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            // Animated build icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                CrimsonRed.copy(alpha = 0.2f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Outer spinning ring
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(90.dp)
                        .rotate(rotation),
                    color = CrimsonRed,
                    strokeWidth = 3.dp,
                    trackColor = CrimsonRed.copy(alpha = 0.1f)
                )
                // Inner icon
                Text(
                    text = when (progress.status) {
                        BuildStatus.FINISHED -> "✅"
                        BuildStatus.FAILED -> "❌"
                        BuildStatus.ZIPPING -> "🗜️"
                        BuildStatus.UPLOADING -> "⬆️"
                        else -> "🔨"
                    },
                    fontSize = 36.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = when (progress.status) {
                    BuildStatus.FINISHED -> "App Ready! 🎉"
                    BuildStatus.FAILED -> "Build Failed"
                    else -> "App Build Ho Raha Hai..."
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = progress.message,
                color = TextSecondary,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(32.dp))

            // Progress bar
            val animatedProgress by animateFloatAsState(
                targetValue = progress.progress,
                animationSpec = tween(800, easing = EaseOutCubic),
                label = "buildProgress"
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Progress", color = TextSecondary, fontSize = 13.sp)
                    Text(
                        "${(animatedProgress * 100).toInt()}%",
                        color = CrimsonRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(CardSurface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(CrimsonRed, CyberRed)
                                )
                            )
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // Build steps
            BuildStepsList(progress)

            if (progress.status == BuildStatus.FAILED) {
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ErrorRed.copy(alpha = 0.1f))
                        .border(1.dp, ErrorRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("Build fail ho gaya", color = ErrorRed, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            progress.errorMessage ?: "Unknown error",
                            color = ErrorRed.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Log terminal
            if (progress.logs.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("📋 Build Logs", color = TextSecondary, fontSize = 13.sp,
                    fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start))
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CodeBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                        .heightIn(max = 200.dp)
                ) {
                    Column {
                        progress.logs.forEach { log ->
                            if (log.isNotBlank()) {
                                Text(
                                    "> $log",
                                    color = SuccessGreen,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuildStepsList(progress: BuildProgress) {
    val steps = listOf(
        Triple("Code generate hua", BuildStatus.ZIPPING, "✅"),
        Triple("ZIP bana", BuildStatus.UPLOADING, "🗜️"),
        Triple("EAS pe upload", BuildStatus.QUEUED, "⬆️"),
        Triple("Build queue", BuildStatus.IN_PROGRESS, "⏳"),
        Triple("APK compile", BuildStatus.FINISHED, "🔨"),
        Triple("APK ready!", BuildStatus.FINISHED, "📦"),
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        steps.forEachIndexed { index, (label, requiredStatus, emoji) ->
            val isDone = when {
                progress.status == BuildStatus.FINISHED -> true
                progress.status == BuildStatus.FAILED && index < 3 -> true
                progress.status.ordinal > requiredStatus.ordinal -> true
                else -> false
            }
            val isCurrent = progress.status == requiredStatus

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Status dot
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isDone -> SuccessGreen.copy(alpha = 0.2f)
                                isCurrent -> CrimsonRed.copy(alpha = 0.2f)
                                else -> CardSurface
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                isDone -> SuccessGreen
                                isCurrent -> CrimsonRed
                                else -> BorderColor
                            },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            isDone -> "✓"
                            isCurrent -> "●"
                            else -> "○"
                        },
                        color = when {
                            isDone -> SuccessGreen
                            isCurrent -> CrimsonRed
                            else -> TextMuted
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text = "$emoji $label",
                    color = when {
                        isDone -> TextPrimary
                        isCurrent -> CrimsonRed
                        else -> TextMuted
                    },
                    fontSize = 14.sp,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}
