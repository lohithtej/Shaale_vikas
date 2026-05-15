package com.example.shaalevikas.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ✅ 1. THE MISSING DATA CLASS (This fixes all the errors!)
data class ChatMessage(val text: String, val isUser: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(onBackClick: () -> Unit) {
    // Now the compiler will know exactly what 'ChatMessage' is
    val messages = remember { mutableStateListOf(ChatMessage("Hello! I'm your Shaale Vikas assistant. How can I help you today?", false)) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var isTyping by remember { mutableStateOf(false) }

    val TealMain = Color(0xFF0D9488)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(TealMain.copy(0.1f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.SmartToy, null, tint = TealMain, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Support Bot", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Always Online", fontSize = 11.sp, color = TealMain, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8FAFC))) {

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(Modifier.height(16.dp)) }
                items(messages) { msg -> ChatBubble(msg, TealMain) }

                if (isTyping) {
                    item { Text("Bot is typing...", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(start = 8.dp)) }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }

            // Quick Actions Area
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 16.dp,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("FREQUENT QUESTIONS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.Gray)
                    Spacer(Modifier.height(12.dp))

                    val faqs = listOf(
                        "How to pledge?" to "Go to any school card and enter an amount. You must be a verified member first!",
                        "Is it secure?" to "Absolutely. We use industry-standard encryption for all data.",
                        "Contact Admin" to "You can reach Prajwal at +91 9873453338 or prajwalbhat@shaalevikas.com"
                    )

                    faqs.forEach { (q, a) ->
                        OutlinedButton(
                            onClick = {
                                if (!isTyping) {
                                    messages.add(ChatMessage(q, true))
                                    scope.launch {
                                        isTyping = true
                                        delay(800)
                                        messages.add(ChatMessage(a, false))
                                        isTyping = false
                                        listState.animateScrollToItem(messages.size - 1)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(q, color = Color(0xFF475569), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, teal: Color) {
    val alignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    val bgColor = if (message.isUser) teal else Color.White
    val txtColor = if (message.isUser) Color.White else Color(0xFF1E293B)

    val shape = if (message.isUser)
        RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
    else
        RoundedCornerShape(topStart = 4.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp)

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        Surface(
            color = bgColor,
            shape = shape,
            shadowElevation = if (message.isUser) 4.dp else 2.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(16.dp),
                color = txtColor,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
