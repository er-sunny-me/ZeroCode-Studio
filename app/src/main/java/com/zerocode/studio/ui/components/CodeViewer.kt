package com.zerocode.studio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerocode.studio.ui.theme.*

/**
 * A basic syntax-highlighted code viewer with line numbers.
 * Highlights keywords for TypeScript/JSON/JSX.
 */
@Composable
fun CodeViewer(
    code: String,
    modifier: Modifier = Modifier,
    language: CodeLanguage = CodeLanguage.TYPESCRIPT
) {
    val scrollState = rememberScrollState()
    val hScrollState = rememberScrollState()

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CodeBackground)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .horizontalScroll(hScrollState)
                .padding(16.dp)
        ) {
            val lines = code.lines()
            lines.forEachIndexed { index, line ->
                Row {
                    // Line number
                    Text(
                        text = "${index + 1}".padStart(4),
                        color = TextMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    // Highlighted line
                    Text(
                        text = buildHighlightedLine(line, language),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

enum class CodeLanguage { TYPESCRIPT, JSON }

private fun buildHighlightedLine(
    line: String,
    language: CodeLanguage
) = buildAnnotatedString {
    val tsKeywords = setOf(
        "import", "export", "default", "from", "const", "let", "var",
        "function", "return", "if", "else", "for", "while", "class",
        "interface", "type", "extends", "implements", "async", "await",
        "try", "catch", "finally", "new", "this", "null", "undefined",
        "true", "false", "void", "string", "number", "boolean"
    )
    val rnComponents = setOf(
        "View", "Text", "TouchableOpacity", "StyleSheet", "ScrollView",
        "Image", "TextInput", "FlatList", "SafeAreaView", "Modal",
        "React", "useState", "useEffect", "useCallback", "useMemo",
        "NavigationContainer", "createStackNavigator", "Stack"
    )

    val tokens = tokenize(line)
    tokens.forEach { token ->
        when {
            token.startsWith("//") || token.startsWith("*") && !token.startsWith("*/") -> {
                withStyle(SpanStyle(color = TextMuted)) { append(token) }
            }
            token.startsWith("\"") || token.startsWith("'") || token.startsWith("`") -> {
                withStyle(SpanStyle(color = SuccessGreen)) { append(token) }
            }
            token.toIntOrNull() != null -> {
                withStyle(SpanStyle(color = WarningAmber)) { append(token) }
            }
            token in tsKeywords -> {
                withStyle(SpanStyle(color = CrimsonRed, fontWeight = FontWeight.Bold)) { append(token) }
            }
            token in rnComponents -> {
                withStyle(SpanStyle(color = CyberRed)) { append(token) }
            }
            token.startsWith("<") || token.startsWith("/>") || token == ">" -> {
                withStyle(SpanStyle(color = CyberRed)) { append(token) }
            }
            else -> {
                withStyle(SpanStyle(color = TextCode)) { append(token) }
            }
        }
    }
}

private fun tokenize(line: String): List<String> {
    // Simple space-based tokenization preserving structure
    return listOf(line) // Simplified: return whole line as one token for now
    // A production app would use a proper lexer
}
