package com.zerocode.studio.ui.screens.done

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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zerocode.studio.ui.components.GradientButton
import com.zerocode.studio.ui.components.OutlineButton
import com.zerocode.studio.ui.theme.*

@Composable
fun DoneScreen(
    buildId: String,
    onBuildAnother: () -> Unit,
    viewModel: DoneViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(buildId) {
        viewModel.initialize(buildId, apkUrl = null) // APK URL comes from DB in real impl
    }

    // Celebration animation
    val infiniteTransition = rememberInfiniteTransition(label = "celebrate")
    val celebScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "celebScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0D0A1F),
                        Color(0xFF0A0E1A)
                    )
                )
            )
    ) {
        // Background confetti blobs
        repeat(6) { i ->
            val offsetX = listOf(-80, 120, 200, -120, 80, 240)[i].dp
            val offsetY = listOf(100, 50, 200, 300, 400, 150)[i].dp
            val size = listOf(80, 60, 100, 70, 90, 50)[i].dp
            val color = listOf(
                CrimsonRed, CyberRed, SuccessGreen,
                CrimsonRed, CyberRed, WarningAmber
            )[i]
            Box(
                modifier = Modifier
                    .size(size)
                    .offset(offsetX, offsetY)
                    .background(
                        Brush.radialGradient(listOf(color.copy(alpha = 0.08f), Color.Transparent)),
                        CircleShape
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))

            // Celebration emoji with pulsing animation
            Text(
                text = "🎉",
                fontSize = 80.sp,
                modifier = Modifier.scale(celebScale)
            )

            Spacer(Modifier.height(20.dp))

            Text(
                "App Ready Hai!",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Aapka app successfully build ho gaya.\nAb APK download karein!",
                fontSize = 15.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(36.dp))

            // APK info card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(listOf(CrimsonRed, CyberRed)),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .background(CardSurface)
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(CrimsonRed.copy(alpha = 0.3f), CyberRed.copy(alpha = 0.3f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📱", fontSize = 32.sp)
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Generated App",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 18.sp
                    )
                    Text(
                        "Build ID: ${buildId.take(8)}...",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    Divider(color = BorderColor)

                    Spacer(Modifier.height(16.dp))

                    // Build stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BuildStat("Platform", "Android APK")
                        BuildStat("Status", "✅ Ready")
                        BuildStat("Type", "Debug")
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Download progress
            if (uiState.isDownloading) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Download ho raha hai...", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { uiState.downloadProgress },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                        color = CyberRed,
                        trackColor = CardSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${(uiState.downloadProgress * 100).toInt()}%",
                        color = CyberRed,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            // Error display
            if (uiState.error != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ErrorRed.copy(alpha = 0.1f))
                        .padding(12.dp)
                ) {
                    Text(uiState.error!!, color = ErrorRed, fontSize = 13.sp)
                }
                Spacer(Modifier.height(16.dp))
            }

            // Action buttons
            if (uiState.downloadedFilePath != null) {
                // Already downloaded — show Install + Share
                GradientButton(
                    text = "📲  Install APK",
                    onClick = { viewModel.installApk() },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlineButton(
                    text = "📤 Share Link",
                    onClick = { viewModel.shareApkLink() },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                )
            } else {
                // Download button
                GradientButton(
                    text = if (uiState.isDownloading) "Downloading..." else "⬇️  Download APK",
                    onClick = { viewModel.downloadApk() },
                    isLoading = uiState.isDownloading,
                    enabled = !uiState.isDownloading,
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlineButton(
                    text = "📤 Share Build Link",
                    onClick = { viewModel.shareApkLink() },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = onBuildAnother,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "🔁  Build Another App",
                    color = TextSecondary,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun BuildStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(label, color = TextMuted, fontSize = 11.sp)
    }
}
