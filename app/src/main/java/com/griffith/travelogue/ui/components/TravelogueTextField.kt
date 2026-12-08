package com.griffith.travelogue.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.griffith.travelogue.ui.theme.TravelogueBorder
import com.griffith.travelogue.ui.theme.TraveloguePlaceholder
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText

@Composable
fun TravelogueTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.Words
    ),
    isError: Boolean = false,
    supportingText: String? = null
) {
    val colors = MaterialTheme.colorScheme

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        isError = isError,
        supportingText = supportingText?.let { message ->
            {
                Text(
                    text = message,
                    color = if (isError) {
                        colors.error
                    } else {
                        TravelogueSecondaryText
                    }
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = TravelogueBorder,
            focusedLabelColor = colors.primary,
            unfocusedLabelColor = TravelogueSecondaryText,
            focusedPlaceholderColor = TraveloguePlaceholder,
            unfocusedPlaceholderColor = TraveloguePlaceholder,
            cursorColor = colors.primary,
            errorTextColor = colors.onSurface,
            errorBorderColor = colors.error,
            errorCursorColor = colors.error,
            errorLabelColor = colors.error,
            errorSupportingTextColor = colors.error
        ),
        modifier = modifier.fillMaxWidth()
    )
}