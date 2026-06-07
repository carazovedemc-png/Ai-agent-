package com.example

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.components.AbstractBackground
import com.example.ui.components.ScallopedCircleBackground
import com.example.ui.components.GradientSphere
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: AgentViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let { viewModel.updateBackgroundUri(it.toString()) }
        }
    )

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let { viewModel.updateModelPath(it.toString()) }
        }
    )

    var hfModelUrl by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agent Settings", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        bottomBar = { AgentBottomNavigation(navController, "settings") },
        containerColor = DarkBackground
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AbstractBackground(customBackgroundUri = uiState.customBackgroundUri)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Group 1: AI Agent Settings
                SettingsGroup(title = "AI Agent Settings") {
                    OutlinedTextField(
                        value = uiState.systemPrompt,
                        onValueChange = viewModel::updateSystemPrompt,
                        label = { Text("System Prompt") },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        colors = outlinedTextFieldColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Model Selection", color = Color.White, fontSize = 14.sp)
                    SegmentedControl(listOf("Llama-3-8B.gguf", "Mistral-7B.gguf", "Phi-3-Mini.gguf"))
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Load Custom Model", color = Color.White, fontSize = 14.sp)
                    Text("Current: ${uiState.selectedModelPath ?: "Not selected"}", color = Color.Gray, fontSize = 12.sp)
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { filePickerLauncher.launch("*/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = AgentPrimaryBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("From Device", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = hfModelUrl,
                        onValueChange = { hfModelUrl = it },
                        label = { Text("HuggingFace GGUF URL") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedTextFieldColors(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            IconButton(onClick = {
                                if (hfModelUrl.isNotBlank()) {
                                    try {
                                        val request = DownloadManager.Request(Uri.parse(hfModelUrl))
                                            .setTitle("Downloading LLM Model")
                                            .setDescription("Downloading custom model from HuggingFace")
                                            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "custom_model.gguf")
                                        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                        manager.enqueue(request)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            }) {
                                Icon(Icons.Default.Download, contentDescription = "Download")
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    CustomSliderSetting("Temperature", uiState.temperature, 0f, 2f, viewModel::updateTemperature)
                    CustomSliderSetting("Top-K", uiState.topK, 1f, 100f, viewModel::updateTopK)
                    CustomSliderSetting("Top-P", uiState.topP, 0f, 1f, viewModel::updateTopP)
                    CustomSliderSetting("Max Tokens", uiState.maxTokens, 128f, 4096f, viewModel::updateMaxTokens)
                }

                // Group 2: Telegram Bot Config
                SettingsGroup(title = "Telegram Bot Config") {
                    OutlinedTextField(
                        value = uiState.botToken,
                        onValueChange = viewModel::updateBotToken,
                        label = { Text("API Token") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedTextFieldColors(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SwitchSettingRow(
                        title = "Enable Bot Foreground Service", 
                        checked = uiState.botEnabled,
                        onCheckedChange = viewModel::toggleBot
                    )
                }

                // Group 3: Termux & System
                SettingsGroup(title = "Termux & System") {
                    SwitchSettingRow(
                        title = "Termux Exec Permissions",
                        checked = uiState.termuxEnabled,
                        onCheckedChange = viewModel::updateTermux
                    )
                    OutlinedTextField(
                        value = "/Data/data/com.termux/files/usr/bin/bash",
                        onValueChange = {},
                        label = { Text("Default Shell") },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = outlinedTextFieldColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Group 4: Design & Theme
                SettingsGroup(title = "Design & Theme") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThemeSwatch(Modifier.weight(1f), "Dark", isDark = true, selected = true)
                        ThemeSwatch(Modifier.weight(1f), "Light", isDark = false, selected = false)
                        ThemeSwatch(Modifier.weight(1f), "Auto", isDark = true, selected = false)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { 
                            imagePickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) 
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AgentPrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Select Custom Background Photo")
                    }
                    if (uiState.customBackgroundUri != null) {
                        TextButton(onClick = { viewModel.updateBackgroundUri(null) }) {
                            Text("Clear Background", color = Color.Red)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title, color = AgentLightBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBackground.copy(alpha = 0.8f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomSliderSetting(label: String, value: Float, min: Float, max: Float, onValueChange: (Float) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White, fontSize = 14.sp)
            Text(String.format("%.2f", value), color = AgentAccentLime, fontSize = 14.sp)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = min..max,
            colors = SliderDefaults.colors(
                thumbColor = AgentLightBlue,
                activeTrackColor = AgentPrimaryBlue,
                inactiveTrackColor = DarkBackground
            ),
            thumb = {
                Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(50))) {
                    ScallopedCircleBackground()
                }
            }
        )
    }
}

@Composable
fun SwitchSettingRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, fontSize = 16.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AgentLightBlue,
                checkedTrackColor = AgentPrimaryBlue,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = DarkBackground
            ),
            thumbContent = {
                if (checked) {
                    Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(50))) {
                        GradientSphere()
                    }
                }
            }
        )
    }
}

@Composable
fun SegmentedControl(options: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkBackground.copy(alpha = 0.5f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        options.forEachIndexed { index, option ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (index == 0) AgentPrimaryBlue.copy(alpha = 0.5f) else Color.Transparent)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.substringBefore(".gguf").take(10) + "...",
                    color = if (index == 0) Color.White else Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ThemeSwatch(modifier: Modifier, title: String, isDark: Boolean, selected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isDark) DarkBackground else Color.White)
                .padding(2.dp)
                .background(if (selected) AgentAccentLime else Color.Transparent)
                .padding(2.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDark) CardBackground else Color(0xFFF0F0F0))
        ) {
            GradientSphere(Modifier.fillMaxSize(0.6f).align(Alignment.Center))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, color = if (selected) AgentAccentLime else Color.Gray, fontSize = 14.sp)
    }
}

@Composable
fun outlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AgentAccentLime,
    unfocusedBorderColor = AgentPrimaryBlue,
    focusedLabelColor = AgentAccentLime,
    unfocusedLabelColor = Color.Gray,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = DarkBackground.copy(alpha = 0.3f),
    unfocusedContainerColor = DarkBackground.copy(alpha = 0.3f)
)
