package com.example

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AgentState {
    STOPPED, STARTING, RUNNING, ERROR
}

enum class BotState {
    OFFLINE, CONNECTING, ONLINE, ERROR
}

data class AppState(
    val agentState: AgentState = AgentState.STOPPED,
    val botState: BotState = BotState.OFFLINE,
    val systemPrompt: String = "You are a helpful AI assistant.",
    val temperature: Float = 0.7f,
    val topK: Float = 40f,
    val topP: Float = 0.9f,
    val maxTokens: Float = 1024f,
    val botToken: String = "",
    val termuxEnabled: Boolean = false,
    val botEnabled: Boolean = false,
    val customBackgroundUri: String? = null,
    val selectedModelPath: String? = null
)

class AgentViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AppState())
    val uiState: StateFlow<AppState> = _uiState.asStateFlow()

    fun toggleAgent() {
        _uiState.update { 
            it.copy(
                agentState = if (it.agentState == AgentState.RUNNING) AgentState.STOPPED else AgentState.RUNNING
            )
        }
    }

    fun toggleBot(enabled: Boolean) {
        _uiState.update {
            it.copy(
                botEnabled = enabled,
                botState = if (enabled) BotState.ONLINE else BotState.OFFLINE
            )
        }
    }
    
    fun updateSystemPrompt(prompt: String) {
        _uiState.update { it.copy(systemPrompt = prompt) }
    }
    
    fun updateBotToken(token: String) {
        _uiState.update { it.copy(botToken = token) }
    }
    
    fun updateTermux(enabled: Boolean) {
        _uiState.update { it.copy(termuxEnabled = enabled) }
    }
    
    fun updateTemperature(value: Float) {
        _uiState.update { it.copy(temperature = value) }
    }

    fun updateTopK(value: Float) {
        _uiState.update { it.copy(topK = value) }
    }

    fun updateTopP(value: Float) {
        _uiState.update { it.copy(topP = value) }
    }

    fun updateMaxTokens(value: Float) {
        _uiState.update { it.copy(maxTokens = value) }
    }

    fun updateBackgroundUri(uri: String?) {
        _uiState.update { it.copy(customBackgroundUri = uri) }
    }

    fun updateModelPath(path: String?) {
        _uiState.update { it.copy(selectedModelPath = path) }
    }
}
