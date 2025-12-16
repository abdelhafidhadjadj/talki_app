package com.example.chat.presentation.rooms

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.chat.domain.model.EncryptionMethod

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoomDialog(
    roomName: String,
    roomDescription: String,
    selectedEncryption: EncryptionMethod?,
    caesarShift: Int,
    vigenereKey: String,
    transpositionRails: Int,
    error: String?,
    isLoading: Boolean,
    onRoomNameChange: (String) -> Unit,
    onRoomDescriptionChange: (String) -> Unit,
    onEncryptionChange: (EncryptionMethod?) -> Unit,
    onCaesarShiftChange: (Int) -> Unit,
    onVigenereKeyChange: (String) -> Unit,
    onTranspositionRailsChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onCreate: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("Create Chat Room") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Room Name
                OutlinedTextField(
                    value = roomName,
                    onValueChange = onRoomNameChange,
                    label = { Text("Room Name *") },
                    placeholder = { Text("Enter room name") },
                    enabled = !isLoading,
                    isError = error != null && roomName.isBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Room Description
                OutlinedTextField(
                    value = roomDescription,
                    onValueChange = onRoomDescriptionChange,
                    label = { Text("Description (optional)") },
                    placeholder = { Text("Enter room description") },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )

                // Encryption Method
                Text(
                    text = "Encryption Method",
                    style = MaterialTheme.typography.labelMedium
                )

                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { if (!isLoading) expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedEncryption?.displayName ?: "None",
                        onValueChange = {},
                        readOnly = true,
                        enabled = !isLoading,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None") },
                            onClick = {
                                onEncryptionChange(null)
                                expanded = false
                            }
                        )

                        EncryptionMethod.entries.forEach { method ->
                            if (method != EncryptionMethod.NONE) {
                                DropdownMenuItem(
                                    text = { Text(method.displayName) },
                                    onClick = {
                                        onEncryptionChange(method)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Encryption Parameters based on selected method
                when (selectedEncryption) {
                    EncryptionMethod.CAESAR -> {
                        // Use local state for text field to avoid recomposition issues
                        var textValue by remember(caesarShift) {
                            mutableStateOf(caesarShift.toString())
                        }

                        OutlinedTextField(
                            value = textValue,
                            onValueChange = { newValue ->
                                // Filter to allow only digits
                                val filtered = newValue.filter { it.isDigit() }

                                if (filtered.isEmpty()) {
                                    textValue = ""
                                    onCaesarShiftChange(3) // Reset to default
                                } else if (filtered.length <= 2) { // Max 2 digits (25)
                                    textValue = filtered
                                    filtered.toIntOrNull()?.let { shift ->
                                        // Clamp between 1 and 25
                                        val clamped = shift.coerceIn(1, 25)
                                        onCaesarShiftChange(clamped)
                                    }
                                }
                            },
                            label = { Text("Caesar Shift (1-25)") },
                            placeholder = { Text("3") },
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            supportingText = { Text("Number of positions to shift letters (current: $caesarShift)") }
                        )
                    }

                    EncryptionMethod.VIGENERE -> {
                        OutlinedTextField(
                            value = vigenereKey,
                            onValueChange = { newValue ->
                                // Filter to allow only letters and convert to uppercase
                                val filtered = newValue.filter { it.isLetter() }.uppercase()
                                if (filtered.length <= 20) { // Max 20 characters
                                    onVigenereKeyChange(filtered)
                                }
                            },
                            label = { Text("Vigenère Key") },
                            placeholder = { Text("SECRET") },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            supportingText = { Text("Key word for encryption (letters only, max 20 chars)") }
                        )
                    }

                    EncryptionMethod.TRANSPOSITION -> {
                        // Use local state for text field to avoid recomposition issues
                        var textValue by remember(transpositionRails) {
                            mutableStateOf(transpositionRails.toString())
                        }

                        OutlinedTextField(
                            value = textValue,
                            onValueChange = { newValue ->
                                // Filter to allow only digits
                                val filtered = newValue.filter { it.isDigit() }

                                if (filtered.isEmpty()) {
                                    textValue = ""
                                    onTranspositionRailsChange(3) // Reset to default
                                } else if (filtered.length <= 2) { // Max 2 digits (10)
                                    textValue = filtered
                                    filtered.toIntOrNull()?.let { rails ->
                                        // Clamp between 2 and 10
                                        val clamped = rails.coerceIn(2, 10)
                                        onTranspositionRailsChange(clamped)
                                    }
                                }
                            },
                            label = { Text("Number of Rails (2-10)") },
                            placeholder = { Text("3") },
                            enabled = !isLoading,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            supportingText = { Text("Number of rails for rail fence cipher (current: $transpositionRails)") }
                        )
                    }

                    EncryptionMethod.RSA -> {
                        Text(
                            text = "RSA encryption will use your generated public/private key pair",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    EncryptionMethod.HYBRID -> {
                        Text(
                            text = "Hybrid encryption combines multiple methods for enhanced security",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    null, EncryptionMethod.NONE -> {
                        // No additional parameters needed
                    }
                }

                // Error message
                if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCreate,
                enabled = !isLoading && roomName.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Create")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("Cancel")
            }
        }
    )
}