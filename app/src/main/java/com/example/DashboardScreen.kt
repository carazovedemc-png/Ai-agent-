package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.components.AbstractBackground
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: AgentViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = { AgentBottomNavigation(navController, "dashboard") },
        containerColor = DarkBackground
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            AbstractBackground(customBackgroundUri = uiState.customBackgroundUri)
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                
                // Agent Status Card
                StatusCard(uiState)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Quick Actions
                Text("Quick Actions", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(Modifier.weight(1f), "New Session", Icons.Default.Add) {
                        navController.navigate("chat")
                    }
                    QuickActionCard(Modifier.weight(1f), "Config Agent", Icons.Default.Settings) {
                        navController.navigate("settings")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(Modifier.weight(1f), "Open Termux", Icons.Default.Terminal)
                    QuickActionCard(Modifier.weight(1f), "View Logs", Icons.Default.List)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Active Chats List
                Text("ACTIVE CHATS", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                
                val chatItems = listOf(
                    Triple("AI Agents", "Local LLM Running", Icons.Default.SmartToy),
                    Triple("Integrations", "Telegram connected", Icons.Default.Webhook),
                    Triple("Termux Console", "Idle", Icons.Default.Terminal),
                    Triple("System Settings", "Configure parameters", Icons.Default.Settings),
                    Triple("Statistics", "Token usage & performance", Icons.Default.Assessment)
                )
                
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chatItems) { item ->
                        ChatItemRow(item.first, item.second, item.third) {
                            if (item.first == "System Settings") {
                                navController.navigate("settings")
                            } else {
                                navController.navigate("chat")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusCard(uiState: AppState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Agent Status",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(
                        if (uiState.agentState == AgentState.RUNNING) AgentAccentLime else Color.Gray
                    ))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Llama.cpp - " + uiState.agentState.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(
                        if (uiState.botState == BotState.ONLINE) AgentAccentLime else Color.Gray
                    ))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Telegram Bot - " + uiState.botState.name,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(modifier: Modifier, title: String, icon: ImageVector, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier
            .height(80.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = title, tint = AgentLightBlue)
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ChatItemRow(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(DarkBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = AgentLightBlue)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color.Gray, fontSize = 14.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = "Open", tint = Color.Gray)
    }
}

@Composable
fun AgentBottomNavigation(navController: NavController, currentRoute: String) {
    NavigationBar(
        containerColor = DarkBackground,
        contentColor = Color.White
    ) {
        NavigationBarItem(
            selected = currentRoute == "dashboard",
            onClick = { if (currentRoute != "dashboard") navController.navigate("dashboard") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AgentAccentLime,
                selectedTextColor = AgentLightBlue,
                indicatorColor = AgentPrimaryBlue.copy(alpha = 0.3f),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
        NavigationBarItem(
            selected = currentRoute == "chat",
            onClick = { if (currentRoute != "chat") navController.navigate("chat") },
            icon = { Icon(Icons.Default.ChatBubble, contentDescription = "Chat") },
            label = { Text("Chat") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AgentAccentLime,
                indicatorColor = AgentPrimaryBlue.copy(alpha = 0.3f),
                unselectedIconColor = Color.Gray
            )
        )
        NavigationBarItem(
            selected = currentRoute == "settings",
            onClick = { if (currentRoute != "settings") navController.navigate("settings") },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AgentAccentLime,
                indicatorColor = AgentPrimaryBlue.copy(alpha = 0.3f),
                unselectedIconColor = Color.Gray
            )
        )
    }
}
