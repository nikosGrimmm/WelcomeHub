package com.example.welcomehub.ui.components
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.remember
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.Button
import com.example.welcomehub.domain.models.ContentRoot
import androidx.core.net.toUri
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set

// Build contact form url with room, category, telephone, email parameters
fun receptionUriForm(
    baseUrl: String,
    room: String,
    category: String,
    telephone: String,
    email: String
): String{
    val uri = Uri.parse(baseUrl).buildUpon()
        .appendQueryParameter("room", room)
        .appendQueryParameter("category", category)
        .appendQueryParameter("telephone", telephone)
        .appendQueryParameter("email", email).build()
    return uri.toString()
}

// To generate a QR code bitmap from given string (The form url in this case)
fun makeQr(content: String): Bitmap{
    val size = 512
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
    val bitmap = createBitmap(size, size, Bitmap.Config.RGB_565).also {
        bmp ->
        for(x in 0 until size){
            for(y in 0 until size){
                bmp[x, y] = if (matrix[x, y]) {
                    Color.BLACK
                } else {
                    Color.WHITE
                }
            }
        }
    }

    return bitmap

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendReceptionButton(
    content: ContentRoot,
    room: String,
    category: String,
    valid: Boolean // Form is valid meaning that room number exists
){
    val language = LocalAppLanguage.current
    val context = LocalContext.current
    var showQr by remember {mutableStateOf(false)}
    val isTv = (LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
    val baseUrl = content.hotel.contact.formUrl
    val telephone = content.hotel.contact.phone
    val email = content.hotel.contact.email
    // Return is base form url is not provided in the JSON
    if(baseUrl.isNullOrBlank()){
        return
    }
    // Build the ful URL
    val fullUrl = remember(baseUrl, room, category, language){
        receptionUriForm(
            baseUrl = baseUrl,
            room = room,
            category = category,
            telephone = telephone,
            email = email
        )
    }
    Button(
        onClick = {

            if(isTv){ // Show QR code is the device is TV
                showQr = true
            }else{
                // If on mobile device open directly in browser
                val intent = Intent(Intent.ACTION_VIEW, fullUrl.toUri())
                try {
                    context.startActivity(intent)
                }catch(e: Exception) {
                    Toast.makeText(
                        context,
                        content.tabContent.noBrowser.localize(language, "Browser app not found."),
                        Toast.LENGTH_SHORT
                    ).show()
                }

            }
        },
        enabled = valid // Disable the button if the form is invalid
    ){
        Text(content.tabContent.send.localize(language, "Send to Reception"))
    }

    if(showQr) { // On TV mode to show QR
        val link = remember(fullUrl){fullUrl}
        val qr = remember(link){makeQr(link)}
        val container = MaterialTheme.colorScheme.surfaceVariant
        val contentColor = MaterialTheme.colorScheme.contentColorFor(container)

        AlertDialog(
            onDismissRequest = {showQr = false},
            confirmButton = {TextButton(onClick = {showQr = false}) {Text(content.tabContent.close.localize(language, "Close"))} }, // To close the QR window
            title = {Text(content.tabContent.scanQr.localize(language, "Scan QR to open contact form on your phone"))}, // Advice text
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                    ){
                    Box(
                        modifier = Modifier.size(260.dp).
                        background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)).
                        padding(12.dp),
                        contentAlignment = Alignment.Center
                    ){
                        Image( // The QR code image
                            bitmap = qr.asImageBitmap(),
                            contentDescription = "Reception Contact QR",
                            modifier = Modifier.size(260.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
            },
            containerColor = container,
            titleContentColor = contentColor,
            textContentColor = contentColor,
            tonalElevation = 6.dp,
            shape = RoundedCornerShape(16.dp)
        )
    }
}



@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class
)
@Composable
fun ReceptionContact(content: ContentRoot){
    val language = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    var room = content.hotel.roomNumber ?: "" // Fill room number from the JSON if available
    val categories = listOf( // Possible message categories
        content.tabContent.general.localize(language, "General"),
        content.tabContent.roomService.localize(language, "Room service"),
        content.tabContent.order.localize(language, "Order"),
        content.tabContent.booking.localize(language, "Booking"),
        content.tabContent.complaint.localize(language, "Complaint")
    )
    // Currently selected category with default on general
    var category by rememberSaveable (language) { mutableStateOf(content.tabContent.general.localize(language, "General")) }
    val valid = room.isNotBlank() // Validity when non empty number
    var expanded by remember {mutableStateOf(false)}

    // Focus requester to bring category dropdown into view
    val categoryRequester = remember { BringIntoViewRequester() }
    val baseUrl = content.hotel.contact.formUrl
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textColor  = MaterialTheme.colorScheme.onSurface
    val menuColor  = MaterialTheme.colorScheme.surface


    // Card like container
    Surface (
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
        contentColor = MaterialTheme.colorScheme.onSurface
    ){
        Column(Modifier.padding(20.dp),
            verticalArrangement = spacedBy(12.dp)
        ){
            // Title
            Text(
                text = content.tabContent.receptionContact.localize(language, "Contact Reception"),
                style =  MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            // Phone contact number if the user prefers it
            Text(
                text = "${content.tabContent.phone.localize(language, "telephone")}: ${content.hotel.contact.phone}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            // Category selection if base URL is defined in JSON
            if(baseUrl != null){
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = {
                        expanded = !expanded
                        // Filed is visible when dropdown opens
                        scope.launch { categoryRequester.bringIntoView() }
                    },
                    modifier = Modifier.fillMaxWidth().bringIntoViewRequester(categoryRequester)
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = {Text(content.tabContent.messageCategory.localize(language, "Message Category"))},
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded)},
                        modifier = Modifier.menuAnchor().fillMaxWidth().onFocusChanged{
                            if(it.isFocused){ // Scroll to field when it is focused
                                scope.launch { categoryRequester.bringIntoView() }
                            }
                        },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                            focusedLabelColor = labelColor,
                            unfocusedLabelColor = labelColor,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedTrailingIconColor = textColor,
                            unfocusedTrailingIconColor = textColor
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {expanded = false},
                        containerColor = menuColor
                    ) {
                        categories.forEach {
                                option ->
                            DropdownMenuItem(
                                text = {Text(option, color = textColor)},
                                onClick = {
                                    category = option // Category option is chosen
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Call of the button which either opens the QR code window on TV or it directly opens the browser on mobile devices
            SendReceptionButton(
                content = content,
                room = room,
                category = category,
                valid = valid
            )

        }

    }

}