package com.vf5dev.apptinhoadondien.presentation.screens.chatbot

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.vf5dev.apptinhoadondien.presentation.theme.DarkCard
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import apptinhthutiendien.composeapp.generated.resources.Res
import apptinhthutiendien.composeapp.generated.resources.icon_ai
import com.vf5dev.apptinhoadondien.data.repository.MeterTrackingRepository
import com.vf5dev.apptinhoadondien.domain.ai.ElectricityChatEngine
import com.vf5dev.apptinhoadondien.domain.model.ChatMessage
import com.vf5dev.apptinhoadondien.presentation.components.AppTopBar
import com.vf5dev.apptinhoadondien.presentation.theme.ElectricIndigo
import com.vf5dev.apptinhoadondien.presentation.util.smartphoneSwipeScroll
import androidx.compose.foundation.gestures.Orientation
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun ChatbotScreen(
    initialPrompt: String = "",
    onNavigateBack: () -> Unit
) {
    val meterRepository = remember { MeterTrackingRepository() }
    val messages = remember {
        mutableStateListOf(
            ElectricityChatEngine.processQuery("", meterRepository = meterRepository)
        )
    }

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(
            id = "user_${messages.size}",
            text = text.trim(),
            isFromBot = false
        )
        messages.add(userMsg)
        inputText = ""

        val botReply = ElectricityChatEngine.processQuery(text, meterRepository = meterRepository)
        messages.add(botReply)

        scope.launch {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(initialPrompt) {
        if (initialPrompt.isNotBlank()) {
            sendMessage(initialPrompt)
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Trợ Lý AI Tiết Kiệm Điện",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Danh sách tin nhắn
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .smartphoneSwipeScroll(listState),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(messages) { message ->
                    ChatBubble(
                        message = message,
                        onSuggestionClick = { suggestion ->
                            sendMessage(suggestion)
                        }
                    )
                }
            }

            // Thanh gợi ý câu hỏi nhanh (Suggestions của tin nhắn cuối)
            val latestBotMsg = messages.lastOrNull { it.isFromBot }
            if (latestBotMsg != null && latestBotMsg.suggestions.isNotEmpty()) {
                val suggestionsRowState = rememberLazyListState()
                LazyRow(
                    state = suggestionsRowState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .smartphoneSwipeScroll(suggestionsRowState, orientation = Orientation.Horizontal)
                ) {
                    items(latestBotMsg.suggestions) { suggestion ->
                        val isDark = MaterialTheme.colorScheme.surface == DarkCard
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                .clickable { sendMessage(suggestion) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = suggestion,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) Color.White else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Input Bar dưới cùng
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            "Nhập câu hỏi tại đây...",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { sendMessage(inputText) },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(ElectricIndigo)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Gửi",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    onSuggestionClick: (String) -> Unit
) {
    val isBot = message.isFromBot
    val alignment = if (isBot) Alignment.Start else Alignment.End

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = if (isBot) Arrangement.Start else Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isBot) {
                Image(
                    painter = painterResource(Res.drawable.icon_ai),
                    contentDescription = "AI",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isBot) 4.dp else 16.dp,
                    bottomEnd = if (isBot) 16.dp else 4.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isBot) MaterialTheme.colorScheme.surface else ElectricIndigo
                ),
                border = if (isBot) {
                    androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )
                } else null,
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.widthIn(max = 330.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = message.text,
                        color = if (isBot) MaterialTheme.colorScheme.onSurface else Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
