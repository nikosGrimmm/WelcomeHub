package com.example.welcomehub.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickLanguage(
    available: List<String>, // List of languages the user can choose from
    current: String, // Currently selected language
    onPick: (String) -> Unit, // Function called when a new language is selected
    modifier: Modifier = Modifier,
    topFR: FocusRequester? = null, // Focus coming from the above element (TV mode)
    languageFR: FocusRequester? = null // Focus for this element (TV mode)
) {
    var expanded by remember { mutableStateOf(false) } // If the drop menu is open or not

    // Colours so that elements of dropdown menu are visible
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textColor  = MaterialTheme.colorScheme.onSurface
    val menuColor     = MaterialTheme.colorScheme.surface

    // Container of dropdown menu with label and trailing icon
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ){
        // Read only text field which works as the dropdown button
        OutlinedTextField(
            value = current, // Shows active language
            onValueChange = {}, // Read only
            readOnly = true,
            label = { Text("Language") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth().then(
                if(languageFR != null){ // Connect focus requester to the field
                    Modifier.focusRequester(languageFR).focusProperties{
                        if(topFR != null){ // If topFR exists by pressing up focus moves to the element above
                            up = topFR
                        }
                    }
                }else{
                    Modifier
                }
            ),
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                focusedLabelColor = labelColor,
                unfocusedLabelColor = labelColor,
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                focusedTrailingIconColor = textColor,
                unfocusedTrailingIconColor = textColor
            )

        )

        // The dropdown list which appears when expanded
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {expanded = false},
            containerColor = menuColor
        ){
            available.forEach {
                language ->
                DropdownMenuItem(
                    text = {Text(language, color = textColor)},
                    onClick ={
                        onPick(language) // Callback to parent when item is selected
                        expanded = false
                    }
                )

            }
        }

    }
}