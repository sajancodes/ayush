package com.ayush.birthdaysurprise.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ayush.birthdaysurprise.model.SurpriseConfig
import com.ayush.birthdaysurprise.ui.theme.RosePalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalizeSheet(
    config: SurpriseConfig,
    onDismiss: () -> Unit,
    onSave: (recipientName: String, passcode: String, hint: String, letter: String, signoff: String) -> Unit,
    onReset: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var recipient by remember(config) { mutableStateOf(config.recipientName) }
    var passcode by remember(config) { mutableStateOf(config.passcode) }
    var hint by remember(config) { mutableStateOf(config.passcodeHint) }
    var letter by remember(config) { mutableStateOf(config.letterParagraphs.joinToString("\n\n")) }
    var signoff by remember(config) { mutableStateOf(config.senderSignoff) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RosePalette.CreamPaper
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Personalize Surprise",
                style = MaterialTheme.typography.headlineMedium,
                color = RosePalette.InkPrimary
            )
            Text(
                text = "Adjust your partner's name, 4-digit passcode, or love letter anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = RosePalette.InkMuted
            )

            OutlinedTextField(
                value = recipient,
                onValueChange = { recipient = it },
                label = { Text("Partner's Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = passcode,
                onValueChange = { input ->
                    passcode = input.filter(Char::isDigit).take(4)
                },
                label = { Text("4-Digit Passcode") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = hint,
                onValueChange = { hint = it },
                label = { Text("Passcode Hint") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = letter,
                onValueChange = { letter = it },
                label = { Text("Love Letter (blank line between paragraphs)") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = signoff,
                onValueChange = { signoff = it },
                label = { Text("Sign-off") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Reset Defaults")
                }
                Button(
                    onClick = { onSave(recipient, passcode, hint, letter, signoff) },
                    enabled = passcode.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                ) {
                    Text("Save Changes")
                }
            }
        }
    }
}
