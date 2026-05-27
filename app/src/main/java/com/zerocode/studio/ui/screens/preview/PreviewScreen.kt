package com.zerocode.studio.ui.screens.preview

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zerocode.studio.ui.components.CodeViewer
import com.zerocode.studio.ui.components.GradientButton
import com.zerocode.studio.ui.components.OutlineButton
import com.zerocode.studio.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    projectId: Long,
    onNavigateToBuilding: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: PreviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(projectId) {
        viewModel.loadProject(projectId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
    ) {
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CrimsonRed)
            }
            return@Box
        }

        val project = uiState.project
        if (project == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Project nahi mila", color = ErrorRed)
            }
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = TextSecondary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Generated Code",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 18.sp
                    )
                    Text(
                        project.prompt.take(40) + if (project.prompt.length > 40) "..." else "",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                // Lines count badge
                val lineCount = project.appTsx.lines().size
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CardSurface)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("$lineCount lines", color = CyberRed, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChip("✅", "Code Ready")
                StatChip("📦", "3 Files")
                StatChip("⚛️", "React Native")
            }

            Spacer(Modifier.height(16.dp))

            // Tab selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CodeTab.entries.forEach { tab ->
                    val selected = uiState.selectedTab == tab
                    val tabLabel = when (tab) {
                        CodeTab.APP_TSX -> "App.tsx"
                        CodeTab.PACKAGE_JSON -> "package.json"
                        CodeTab.APP_JSON -> "app.json"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) CrimsonRed.copy(alpha = 0.2f)
                                else Color.Transparent
                            )
                            .border(
                                width = if (selected) 1.dp else 0.dp,
                                color = if (selected) CrimsonRed else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { viewModel.selectTab(tab) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            tabLabel,
                            color = if (selected) CrimsonRed else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Code viewer
            val codeToShow = when (uiState.selectedTab) {
                CodeTab.APP_TSX -> project.appTsx
                CodeTab.PACKAGE_JSON -> project.packageJson
                CodeTab.APP_JSON -> project.appJson
            }

            CodeViewer(
                code = codeToShow,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
            )

            Spacer(Modifier.height(16.dp))

            // Action buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlineButton(
                    text = "← Back",
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(0.4f).height(52.dp)
                )
                GradientButton(
                    text = "🔨  Build APK",
                    onClick = { onNavigateToBuilding(projectId) },
                    modifier = Modifier.weight(0.6f).height(52.dp)
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StatChip(emoji: String, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CardSurface)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 12.sp)
        Spacer(Modifier.width(5.dp))
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}
