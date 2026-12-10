package com.techvehicle.app.ui.components.vision

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.VisionFollowUpTurn
import com.techvehicle.app.ui.theme.LocalTvaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisionFollowUpChatCard(
    report: AiVisionStructuredReport,
    turns: List<VisionFollowUpTurn>,
    isLoading: Boolean,
    errorMessage: String?,
    selectedLanguageCode: String,
    onSelectLanguageCode: (String) -> Unit,
    onAskQuestion: (String) -> Unit,
    onRetryLast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    var draftQuestion by rememberSaveable(report.identification) { mutableStateOf("") }

    val quickSuggestions = if (selectedLanguageCode.equals("hi", ignoreCase = true)) {
        listOf(
            "क्या अभी गाड़ी चलाना सुरक्षित है?",
            "मरम्मत में कितना खर्च आ सकता है?",
            "जांच के लिए कौन-से टूल्स चाहिए?",
            "इसे आसान हिंदी में समझाएं"
        )
    } else {
        listOf(
            "Can I drive safely right now?",
            "What repair cost range is typical?",
            "What tools are needed to test this?",
            "Explain in simple Hindi"
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vision_followup_chat_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = tvaColors.accentAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Ask Gemini More About This",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Context includes photo + ${report.identification}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Language toggle for follow-up & explanations
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Translate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                FilterChip(
                    selected = selectedLanguageCode == "en",
                    onClick = { onSelectLanguageCode("en") },
                    label = { Text("English") },
                    modifier = Modifier.testTag("vision_followup_lang_en")
                )
                FilterChip(
                    selected = selectedLanguageCode == "hi",
                    onClick = { onSelectLanguageCode("hi") },
                    label = { Text("हिन्दी (Hindi)") },
                    modifier = Modifier.testTag("vision_followup_lang_hi")
                )
            }

            // Suggested prompt chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                quickSuggestions.forEachIndexed { idx, prompt ->
                    AssistChip(
                        onClick = { if (!isLoading) onAskQuestion(prompt) },
                        label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("vision_followup_chip_$idx")
                    )
                }
            }

            // Conversation turns
            turns.forEach { turn ->
                Surface(
                    color = if (turn.isUser) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (turn.isUser) "You" else "TVA Gemini Vision",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (turn.isUser) MaterialTheme.colorScheme.onPrimaryContainer else tvaColors.infoBlue
                        )
                        Text(
                            text = turn.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (turn.isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Gemini is reviewing the image & report...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = tvaColors.dangerSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = tvaColors.danger,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onRetryLast,
                            modifier = Modifier.testTag("vision_followup_retry_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Retry")
                        }
                    }
                }
            }

            // Input bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draftQuestion,
                    onValueChange = { draftQuestion = it },
                    placeholder = { Text("Ask a follow-up question...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (draftQuestion.isNotBlank() && !isLoading) {
                                onAskQuestion(draftQuestion)
                                draftQuestion = ""
                            }
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vision_followup_input")
                )
                FilledIconButton(
                    onClick = {
                        if (draftQuestion.isNotBlank() && !isLoading) {
                            onAskQuestion(draftQuestion)
                            draftQuestion = ""
                        }
                    },
                    enabled = draftQuestion.isNotBlank() && !isLoading,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = tvaColors.accentAmber,
                        contentColor = tvaColors.onAccentAmber
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("vision_followup_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send follow-up question")
                }
            }
        }
    }
}
