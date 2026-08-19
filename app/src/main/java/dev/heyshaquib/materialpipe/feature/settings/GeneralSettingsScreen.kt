package dev.heyshaquib.materialpipe.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsState()
    val context = LocalContext.current
    
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCountryDialog by remember { mutableStateOf(false) }
    var showDownloaderDialog by remember { mutableStateOf(false) }
    var showCustomDownloaderDialog by remember { mutableStateOf(false) }
    var customPackageInput by remember { mutableStateOf("") }
    var customTitleInput by remember { mutableStateOf("") }
    var showManageDownloaderDialog by remember { mutableStateOf(false) }

    val defaultDownloaders = listOf(
        "" to "System Default",
        "com.junkfood.seal" to "Seal",
        "com.deniscerri.ytdl" to "YTDLnis",
        "org.schabi.newpipe" to "NewPipe",
        "ussr.dev.powertube" to "PowerTube"
    )
    val customDownloadersList = prefs.customDownloaders.map { 
        val parts = it.split("|")
        parts[0] to (if(parts.size > 1) parts[1] else parts[0])
    }
    val allDownloaders = defaultDownloaders + customDownloadersList.sortedBy { it.second.lowercase() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        TopAppBar(
            title = {
                Text("General", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            }
        )

        
        SettingSectionHeader("Content")

        ListItem(
            headlineContent = { Text("Content Language") },
            supportingContent = { Text(java.util.Locale(prefs.contentLanguage).displayLanguage.replaceFirstChar { it.uppercase() }) },
            leadingContent = { Icon(Icons.Default.Language, null) },
            modifier = Modifier.clickable { showLanguageDialog = true },
        )

        ListItem(
            headlineContent = { Text("Content Country") },
            supportingContent = { Text(java.util.Locale("", prefs.contentCountry).displayCountry) },
            leadingContent = { Icon(Icons.Outlined.Flag, null) },
            modifier = Modifier.clickable { showCountryDialog = true },
        )

        SettingSectionHeader("External Downloader")

        ListItem(
            headlineContent = { Text("External Downloader") },
            supportingContent = { 
                Text(
                    allDownloaders.find { it.first == prefs.externalDownloaderPackage }?.second ?: "System Default"
                )
            },
            leadingContent = { Icon(Icons.Default.Download, null) },
            modifier = Modifier.clickable { showDownloaderDialog = true },
        )

        ListItem(
            headlineContent = { Text("Custom Downloader") },
            supportingContent = { 
                Text("Add Custom Package") 
            },
            leadingContent = { Icon(Icons.Default.Edit, null) },
            modifier = Modifier.clickable { 
                customPackageInput = ""
                customTitleInput = ""
                showCustomDownloaderDialog = true 
            },
        )

        ListItem(
            headlineContent = { Text("Manage Downloader") },
            supportingContent = { Text("Manage External Downloader") },
            leadingContent = { Icon(Icons.Default.Settings, null) },
            modifier = Modifier.clickable { showManageDownloaderDialog = true },
        )

    }

    if (showLanguageDialog) {
        val languages = listOf("en", "es", "fr", "de", "pt", "ja", "ko", "hi", "ar", "ru").sortedBy { java.util.Locale(it).displayLanguage }
        Dialog(onDismissRequest = { showLanguageDialog = false }) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 24.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Content Language",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                    )
                    languages.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setContentLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = prefs.contentLanguage == lang, onClick = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(java.util.Locale(lang).displayLanguage.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }

    if (showCountryDialog) {
        val countries = listOf("US", "GB", "CA", "AU", "IN", "DE", "FR", "JP", "BR", "MX").sortedBy { java.util.Locale("", it).displayCountry }
        Dialog(onDismissRequest = { showCountryDialog = false }) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 24.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Content Country",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                    )
                    countries.forEach { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setContentCountry(country)
                                    showCountryDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = prefs.contentCountry == country, onClick = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(java.util.Locale("", country).displayCountry, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }

    if (showDownloaderDialog) {
        val activeDownloaders = allDownloaders.filterNot { prefs.disabledDownloaders.contains(it.first) }
        Dialog(onDismissRequest = { showDownloaderDialog = false }) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 24.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = "External Downloader",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                    )
                    
                    activeDownloaders.forEach { (pkg, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setExternalDownloader(pkg)
                                    showDownloaderDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = prefs.externalDownloaderPackage == pkg, onClick = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(name, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }

    if (showCustomDownloaderDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDownloaderDialog = false },
            title = { Text("Custom Downloader") },
            text = {
                Column {
                    OutlinedTextField(
                        value = customTitleInput,
                        onValueChange = { customTitleInput = it },
                        label = { Text("App Title") },
                        placeholder = { Text("e.g., My Downloader") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = customPackageInput,
                        onValueChange = { customPackageInput = it },
                        label = { Text("Package Name") },
                        placeholder = { Text("e.g., com.example.downloader") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pkg = customPackageInput.trim()
                        val title = if (customTitleInput.isNotBlank()) customTitleInput.trim() else "Custom"
                        if (pkg.isNotBlank()) {
                            viewModel.addCustomDownloader(pkg, title)
                        }
                        showCustomDownloaderDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDownloaderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showManageDownloaderDialog) {
        Dialog(onDismissRequest = { showManageDownloaderDialog = false }) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 24.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Manage Downloaders",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                    )
                    
                    allDownloaders.filter { it.first != "" }.forEach { (pkg, name) ->
                        val isDefault = defaultDownloaders.any { it.first == pkg }
                        val isEnabled = !prefs.disabledDownloaders.contains(pkg)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .padding(horizontal = 24.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            
                            // Edit Button (Only for Custom)
                            if (!isDefault) {
                                IconButton(onClick = {
                                    customPackageInput = pkg
                                    customTitleInput = name
                                    showCustomDownloaderDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                                }
                            }
                            
                            // Delete Button (Only for Custom)
                            if (!isDefault) {
                                IconButton(onClick = {
                                    viewModel.removeCustomDownloader(pkg)
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                                }
                            }

                            // Disable/Enable Button (For all default/custom downloaders)
                            IconButton(onClick = {
                                viewModel.toggleDownloaderEnabled(pkg)
                            }) {
                                Icon(
                                    if (isEnabled) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (isEnabled) "Disable" else "Enable"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
