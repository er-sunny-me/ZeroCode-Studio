package com.zerocode.studio.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zerocode.studio.data.model.CustomHeader
import com.zerocode.studio.data.model.CustomModel
import com.zerocode.studio.data.model.CustomProvider
import com.zerocode.studio.ui.components.GradientButton
import com.zerocode.studio.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomProviderDialog(
    initialProvider: CustomProvider? = null,
    onDismiss: () -> Unit,
    onSave: (CustomProvider) -> Unit
) {
    var providerId by remember { mutableStateOf(initialProvider?.id ?: "") }
    var displayName by remember { mutableStateOf(initialProvider?.displayName ?: "") }
    var baseUrl by remember { mutableStateOf(initialProvider?.baseUrl ?: "") }
    var apiKey by remember { mutableStateOf(initialProvider?.apiKey ?: "") }

    var models by remember { mutableStateOf(initialProvider?.models ?: listOf(CustomModel("", "", false))) }
    var headers by remember { mutableStateOf(initialProvider?.headers ?: emptyList()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack)
                .padding(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                }
                Text(
                    "Custom provider",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }
            
            Text(
                "Configure an OpenAI-compatible provider. See the provider config docs.",
                color = TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                item {
                    Text("Provider ID", color = TextPrimary, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = providerId,
                        onValueChange = { providerId = it },
                        placeholder = { Text("myprovider", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = CrimsonRed,
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = BorderColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Text("Lowercase letters, numbers, hyphens, or underscores", color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

                    Text("Display name", color = TextPrimary, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        placeholder = { Text("My AI Provider", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = CrimsonRed,
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = BorderColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(Modifier.height(16.dp))

                    Text("Base URL", color = TextPrimary, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        placeholder = { Text("https://api.myprovider.com/v1", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = CrimsonRed,
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = BorderColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(Modifier.height(16.dp))

                    Text("API key", color = TextPrimary, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        placeholder = { Text("API key", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = CrimsonRed,
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = BorderColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Text("Optional. Leave empty if you manage auth via headers.", color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))
                }

                item {
                    Text("Models", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
                }

                itemsIndexed(models) { index, model ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ID", color = TextMuted, fontSize = 12.sp)
                                    OutlinedTextField(
                                        value = model.id,
                                        onValueChange = { 
                                            val newList = models.toMutableList()
                                            newList[index] = model.copy(id = it)
                                            models = newList
                                        },
                                        placeholder = { Text("model-id", color = TextMuted) },
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Name", color = TextMuted, fontSize = 12.sp)
                                    OutlinedTextField(
                                        value = model.name,
                                        onValueChange = { 
                                            val newList = models.toMutableList()
                                            newList[index] = model.copy(name = it)
                                            models = newList
                                        },
                                        placeholder = { Text("Display Name", color = TextMuted) },
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                                    )
                                }
                                IconButton(onClick = { 
                                    val newList = models.toMutableList()
                                    newList.removeAt(index)
                                    models = newList 
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextSecondary)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = model.isReasoning,
                                    onCheckedChange = { 
                                        val newList = models.toMutableList()
                                        newList[index] = model.copy(isReasoning = it)
                                        models = newList 
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = CrimsonRed, uncheckedColor = TextSecondary)
                                )
                                Text("Reasoning", color = TextPrimary, fontSize = 14.sp)
                            }
                        }
                    }
                }

                item {
                    TextButton(onClick = { models = models + CustomModel("", "", false) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = TextSecondary)
                        Spacer(Modifier.width(4.dp))
                        Text("Add model", color = TextSecondary)
                    }
                    Spacer(Modifier.height(24.dp))
                }

                item {
                    Text("Headers (optional)", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
                }

                itemsIndexed(headers) { index, header ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = header.name,
                            onValueChange = { 
                                val newList = headers.toMutableList()
                                newList[index] = header.copy(name = it)
                                headers = newList
                            },
                            placeholder = { Text("Header-Name", color = TextMuted) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            value = header.value,
                            onValueChange = { 
                                val newList = headers.toMutableList()
                                newList[index] = header.copy(value = it)
                                headers = newList
                            },
                            placeholder = { Text("value", color = TextMuted) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary)
                        )
                        IconButton(onClick = { 
                            val newList = headers.toMutableList()
                            newList.removeAt(index)
                            headers = newList 
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextSecondary)
                        }
                    }
                }

                item {
                    TextButton(onClick = { headers = headers + CustomHeader("", "") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = TextSecondary)
                        Spacer(Modifier.width(4.dp))
                        Text("Add header", color = TextSecondary)
                    }
                    Spacer(Modifier.height(24.dp))
                }
                
                item {
                    Button(
                        onClick = {
                            if (providerId.isNotBlank() && displayName.isNotBlank() && baseUrl.isNotBlank()) {
                                onSave(CustomProvider(providerId, displayName, baseUrl, apiKey, models, headers))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Submit", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
