package com.resb.agencyonline.presentation.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.resb.agencyonline.data.models.TblLedgerDetails

@Composable
fun AccountLedgerSelector(
    ledgers: List<TblLedgerDetails>,
    selectedLedgerId: String,
    onLedgerSelected: (TblLedgerDetails) -> Unit,
    onSelectionCleared: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Account Name",
    showLabel: Boolean = true,
    referenceStyle: Boolean = false,
    singleLine: Boolean = true,
    focusBorderColor: Color? = null,
    requestInitialFocus: Boolean = false,
) {
    val selectedLedger = ledgers.firstOrNull { it.ledger_id == selectedLedgerId }
    val selectedName = selectedLedger?.ledger_name?.ifBlank { selectedLedger.ledger_fullname }.orEmpty()
    var fieldValue by remember { mutableStateOf(TextFieldValue(selectedName)) }
    val query = fieldValue.text
    var queryEdited by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(requestInitialFocus) {
        if (requestInitialFocus) {
            fieldValue = accountLedgerTextWithAllSelected(fieldValue)
            focusRequester.requestFocus()
        }
    }
    val visibleLedgers = remember(ledgers, query, queryEdited) {
        if (!queryEdited || query.isBlank()) {
            ledgers
        } else {
            ledgers.filter { ledger ->
                ledger.ledger_name.contains(query, ignoreCase = true) ||
                    ledger.ledger_fullname.contains(query, ignoreCase = true)
            }
        }
    }
    val fieldBackground = if (referenceStyle) Color(0xFF080808) else MaterialTheme.colorScheme.surface
    val fieldText = if (referenceStyle) Color.White else MaterialTheme.colorScheme.onSurface
    val fieldBorder = if (referenceStyle) Color(0xFF080808) else MaterialTheme.colorScheme.outline

    Column(modifier) {
        if (showLabel) {
            Text(label, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        }
        Box {
            OutlinedTextField(
                value = fieldValue,
                onValueChange = { value ->
                    fieldValue = value
                    queryEdited = true
                    expanded = true
                    if (value.text != selectedName && selectedLedgerId.isNotBlank()) onSelectionCleared()
                },
                enabled = ledgers.isNotEmpty(),
                singleLine = singleLine,
                placeholder = {
                    Text(
                        "Select $label",
                        fontSize = 12.sp,
                        color = if (referenceStyle) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            if (query.isNotBlank()) {
                                fieldValue = TextFieldValue("")
                                queryEdited = true
                                onSelectionCleared()
                            } else {
                                queryEdited = false
                            }
                            expanded = true
                        },
                    ) {
                        Text(if (query.isBlank()) "⌄" else "⌫", color = fieldText, fontSize = 17.sp)
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp).focusRequester(focusRequester),
                shape = RoundedCornerShape(0.dp),
                textStyle = MaterialTheme.typography.bodySmall.copy(color = fieldText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = fieldText,
                    unfocusedTextColor = fieldText,
                    focusedContainerColor = fieldBackground,
                    unfocusedContainerColor = fieldBackground,
                    focusedBorderColor = focusBorderColor ?: fieldBorder,
                    unfocusedBorderColor = fieldBorder,
                    cursorColor = fieldText,
                    focusedTrailingIconColor = fieldText,
                    unfocusedTrailingIconColor = fieldText,
                ),
            )
            DropdownMenu(
                expanded = expanded && visibleLedgers.isNotEmpty(),
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 320.dp),
            ) {
                visibleLedgers.forEach { ledger ->
                    val name = ledger.ledger_name.ifBlank { ledger.ledger_fullname }
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (ledger.ledger_fullname.isNotBlank() && ledger.ledger_fullname != name) {
                                    Text(ledger.ledger_fullname, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        },
                        onClick = {
                            fieldValue = TextFieldValue(name)
                            queryEdited = false
                            expanded = false
                            onLedgerSelected(ledger)
                        },
                    )
                }
            }
        }
    }
}

internal fun accountLedgerTextWithAllSelected(value: TextFieldValue): TextFieldValue =
    value.copy(selection = TextRange(0, value.text.length))