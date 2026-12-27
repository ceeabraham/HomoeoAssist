package com.homeoassist.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.homeoassist.viewmodel.DrEahmaViewModel

@Composable
fun DrEahmaScreen(viewModel: DrEahmaViewModel, onBack: () -> Unit) {
    val messages by viewModel.messages.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    AppScaffold(title = "Dr. Eahma", onBack = onBack) { modifier ->
        Column(modifier.padding(16.dp)) {
            Text(
                text = "Offline reference only; verify sources and the full case with a qualified practitioner. The doctor makes the final clinical decision.",
                style = MaterialTheme.typography.bodySmall
            )
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
                state = listState
            ) {
                items(messages, key = { it.id }) { message ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column {
                            Text(
                                text = if (message.isUser) "You: ${message.text}" else "Dr. Eahma: ${message.text}",
                                modifier = Modifier.padding(12.dp)
                            )
                            message.diagnostics?.let { diagnostics ->
                                Column(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                                    Text(
                                        text = "Technical details (debug only; chat text is redacted):",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    SelectionContainer {
                                        Text(
                                            text = diagnostics,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                    Button(
                                        onClick = { clipboardManager.setText(AnnotatedString(diagnostics)) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Copy diagnostic")
                                    }
                                }
                            }
                        }
                    }
                }
                if (messages.isEmpty()) {
                    item {
                        Text(
                            text = "Ask about remedies, symptoms and repertory options, follow-up, safety alerts or previous similar cases.",
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                LabeledField(
                    label = "Message",
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(
                    onClick = {
                        viewModel.sendMessage(input)
                        input = ""
                    },
                    enabled = input.isNotBlank(),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("Send")
                }
            }
        }
    }
}
