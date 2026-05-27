package com.zerocode.studio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerocode.studio.ui.theme.CodeBackground
import com.zerocode.studio.ui.theme.CrimsonRed
import com.zerocode.studio.ui.theme.TextCode
import com.zerocode.studio.ui.theme.TextMuted

@Composable
fun CodeEditor(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollStateV = rememberScrollState()
    val scrollStateH = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(CodeBackground)
            .padding(top = 16.dp, bottom = 16.dp)
    ) {
        // Line numbers
        val linesCount = code.count { it == '\n' } + 1
        Column(
            modifier = Modifier
                .width(48.dp)
                .verticalScroll(scrollStateV)
                .padding(end = 8.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.End
        ) {
            for (i in 1..linesCount) {
                Text(
                    text = i.toString(),
                    color = TextMuted,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(vertical = 1.dp)
                )
            }
        }

        // Editor
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollStateV)
                .horizontalScroll(scrollStateH)
        ) {
            BasicTextField(
                value = code,
                onValueChange = onCodeChange,
                textStyle = TextStyle(
                    color = TextCode,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 18.sp
                ),
                cursorBrush = SolidColor(CrimsonRed),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 16.dp, bottom = 16.dp)
            )
        }
    }
}
