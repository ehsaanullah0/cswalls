package me.jaival.telewalls.ui.screens.settings

import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import me.jaival.telewalls.BuildConfig
import me.jaival.telewalls.data.repository.WallpaperTypeFilter
import me.jaival.telewalls.ui.theme.LocalReduceAnimations
import me.jaival.telewalls.viewmodel.AppUpdateViewModel
import me.jaival.telewalls.viewmodel.AuthViewModel
import me.jaival.telewalls.viewmodel.SettingsViewModel

data class OpenSourceLibrary(
    val name: String,
    val author: String,
    val license: String,
    val description: String,
    val url: String
)

val OPEN_SOURCE_LIBRARIES = listOf(
    OpenSourceLibrary(
        name = "AndroidX Core KTX & Jetpack Compose",
        author = "Google / Android Open Source Project",
        license = "Apache License 2.0",
        description = "Modern toolkit for building native Android UI with Kotlin.",
        url = "https://developer.android.com/jetpack/compose"
    ),
    OpenSourceLibrary(
        name = "Hilt",
        author = "Google Inc.",
        license = "Apache License 2.0",
        description = "Dependency injection library for Android built on top of Dagger.",
        url = "https://dagger.dev/hilt/"
    ),
    OpenSourceLibrary(
        name = "Room Database",
        author = "Google Inc.",
        license = "Apache License 2.0",
        description = "Persistence library providing an abstraction layer over SQLite.",
        url = "https://developer.android.com/training/data-storage/room"
    ),
    OpenSourceLibrary(
        name = "DataStore Preferences",
        author = "Google Inc.",
        license = "Apache License 2.0",
        description = "Data storage solution allowing key-value storage asynchronously.",
        url = "https://developer.android.com/topic/libraries/architecture/datastore"
    ),
    OpenSourceLibrary(
        name = "Coil Compose",
        author = "Coil Contributors",
        license = "Apache License 2.0",
        description = "Image loading library for Android backed by Kotlin Coroutines.",
        url = "https://github.com/coil-kt/coil"
    ),
    OpenSourceLibrary(
        name = "Gson",
        author = "Google Inc.",
        license = "Apache License 2.0",
        description = "Java serialization/deserialization library to convert Objects into JSON.",
        url = "https://github.com/google/gson"
    ),
    OpenSourceLibrary(
        name = "AndroidX Palette",
        author = "Google Inc.",
        license = "Apache License 2.0",
        description = "Color extraction library for picking vibrant colors from bitmaps.",
        url = "https://developer.android.com/training/material/palette"
    ),
    OpenSourceLibrary(
        name = "Lottie Compose",
        author = "Airbnb Inc.",
        license = "Apache License 2.0",
        description = "Vector animation library for rendering After Effects animations natively.",
        url = "https://github.com/airbnb/lottie-android"
    ),
    OpenSourceLibrary(
        name = "TDLib (Telegram Database Library)",
        author = "Telegram Messenger Inc.",
        license = "BSL 1.0 (Boost Software License)",
        description = "Cross-platform library for building custom Telegram clients.",
        url = "https://core.telegram.org/tdlib"
    )
)

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    updateViewModel: AppUpdateViewModel = hiltViewModel(),
    onAccountClick: () -> Unit = {},
    onLicensesClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val wallpaperType by settingsViewModel.wallpaperType.collectAsState()
    val reduceAnimations by settingsViewModel.reduceAnimations.collectAsState()
    val hideCardDetails by settingsViewModel.hideCardDetails.collectAsState()
    val themeMode by settingsViewModel.themeMode.collectAsState()
    val dynamicColor by settingsViewModel.dynamicColor.collectAsState()
    val autoUpdateCheck by settingsViewModel.autoUpdateCheck.collectAsState()
    val hiddenCategories by settingsViewModel.hiddenCategories.collectAsState()
    val syncFavorites by settingsViewModel.syncFavorites.collectAsState()
    val allCategories by settingsViewModel.allCategories.collectAsState()
    val cacheSizeBytes by settingsViewModel.cacheSizeBytes.collectAsState()
    val isClearingCache by settingsViewModel.isClearingCache.collectAsState()

    val phoneNumber by authViewModel.phoneNumber.collectAsState()
    val userName by authViewModel.userName.collectAsState()
    val profilePhotoPath by authViewModel.profilePhotoPath.collectAsState()

    var activeSection by remember { mutableStateOf<String?>(null) }
    var showTypeDialog by remember { mutableStateOf(false) }
    var showHideCategoriesDialog by remember { mutableStateOf(false) }
    var showAppLicenseDialog by remember { mutableStateOf(false) }
    var showUpToDateFullScreen by remember { mutableStateOf(false) }
    var showAppConnectionsDialog by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportPassword by remember { mutableStateOf("") }
    var pendingExportPassword by remember { mutableStateOf("") }
    val exportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null && pendingExportPassword.length >= 4) {
            authViewModel.exportSessionBackup(context, uri, pendingExportPassword) { _, msg ->
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
            pendingExportPassword = ""
        }
    }
    var showFullLicenseDialog by remember { mutableStateOf(false) }
    var showOpenSourceDialog by remember { mutableStateOf(false) }

    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isVisible = true
        settingsViewModel.refreshCacheSize()
    }

    val primaryColor = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Header Title
            AnimatedVisibility(
                visible = isVisible,
                enter = if (reduceAnimations) fadeIn(animationSpec = snap()) else (fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 })
            ) {
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp
                        )
                    )
                    Text(
                        text = "CSWalls Configuration",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = primaryColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TOP: Account Details Card (Profile picture, Name, Phone number)
            AnimatedVisibility(
                visible = isVisible,
                enter = if (reduceAnimations) fadeIn(animationSpec = snap()) else (fadeIn(tween(450)) + slideInVertically(tween(450)) { 40 })
            ) {
                AccountDetailsCard(
                    name = userName?.ifBlank { null } ?: "EHSAAN ULLAH",
                    phone = formatPhoneNumber(phoneNumber),
                    photoPath = profilePhotoPath,
                    onClick = onAccountClick
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main Settings Section Card
            AnimatedVisibility(
                visible = isVisible,
                enter = if (reduceAnimations) fadeIn(animationSpec = snap()) else (fadeIn(tween(500)) + slideInVertically(tween(500)) { 40 })
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = if (reduceAnimations) snap() else spring())
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        if (activeSection == null) {
                            SettingItemRow(
                                icon = Icons.Outlined.Wallpaper,
                                title = "Appearance",
                                subtitle = "Type, theme, dynamic color & animations",
                                onClick = { activeSection = "appearance" }
                            )
                            SettingsDivider()
                            SettingItemRow(
                                icon = Icons.Outlined.Animation,
                                title = "Tweaks",
                                subtitle = "Hide card details, categories & sync favorites",
                                onClick = { activeSection = "tweaks" }
                            )
                            SettingsDivider()
                            SettingItemRow(
                                icon = Icons.Outlined.DeleteSweep,
                                title = "Data & Backup",
                                subtitle = "Clear cache & export .cswalls backup",
                                onClick = { activeSection = "data" }
                            )
                            SettingsDivider()
                            SettingItemRow(
                                icon = Icons.Outlined.Code,
                                title = "Developer & Apps",
                                subtitle = "Profile, connections, changelog & legal",
                                onClick = { activeSection = "developer" }
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeSection = null }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Back",
                                    tint = primaryColor
                                )
                                Text(
                                    text = when (activeSection) {
                                        "appearance" -> "Appearance"
                                        "tweaks" -> "Tweaks"
                                        "data" -> "Data & Backup"
                                        else -> "Developer & Apps"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = primaryColor
                                )
                            }
                            SettingsDivider()

                            if (activeSection == "developer") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp, horizontal = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    androidx.compose.foundation.Image(
                                        painter = androidx.compose.ui.res.painterResource(id = me.jaival.telewalls.R.drawable.dev_profile),
                                        contentDescription = "EHSAAN ULLAH",
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(CircleShape)
                                    )
                                    Text(
                                        text = "EHSAAN ULLAH",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "made with love by EHSAAN ULLAH",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = primaryColor
                                    )
                                    Text(
                                        text = "CSWalls v${BuildConfig.VERSION_NAME} • Open-source Material 3 Expressive Telegram wallpaper app",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                                SettingsDivider()
                                // Update Checking Card (inspired by Screenshot 2)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(100.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ) {
                                            Text(
                                                text = "v${BuildConfig.VERSION_NAME}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "Update checking",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (autoUpdateCheck) "Automatic on launch" else "Manual only",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Button(
                                            onClick = { settingsViewModel.setAutoUpdateCheck(true) },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            shape = RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (autoUpdateCheck) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = if (autoUpdateCheck) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        ) { Text("Auto-Check", fontWeight = FontWeight.SemiBold) }
                                        Button(
                                            onClick = { settingsViewModel.setAutoUpdateCheck(false) },
                                            modifier = Modifier.weight(1f).height(44.dp),
                                            shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 22.dp, bottomEnd = 22.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (!autoUpdateCheck) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = if (!autoUpdateCheck) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        ) { Text("Manual", fontWeight = FontWeight.SemiBold) }
                                    }

                                    Button(
                                        onClick = {
                                            updateViewModel.checkManual { msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                            showUpToDateFullScreen = true
                                        },
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                        shape = RoundedCornerShape(25.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Text("Check for updates", fontWeight = FontWeight.SemiBold)
                                    }

                                    OutlinedButton(
                                        onClick = { showChangelogDialog = true },
                                        modifier = Modifier.fillMaxWidth().height(46.dp),
                                        shape = RoundedCornerShape(23.dp)
                                    ) {
                                        Text("What's New (Changelog)", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                SettingsDivider()
                            }
                        }

                        if (activeSection == "appearance") {
                        // Option 1: Type
                        SettingItemRow(
                            icon = Icons.Outlined.Wallpaper,
                            title = "Type",
                            subtitle = when (wallpaperType) {
                                WallpaperTypeFilter.BOTH -> "Phone, Desktop & Tablet Wallpapers"
                                WallpaperTypeFilter.PHONE -> "Phone Wallpapers Only"
                                WallpaperTypeFilter.DESKTOP -> "Desktop & Tablet Wallpapers only"
                            },
                            onClick = { showTypeDialog = true }
                        )

                        // Option 2: Reduce animations toggle (default off)
                        SettingItemRow(
                            icon = Icons.Outlined.Animation,
                            title = "Theme",
                            subtitle = when (themeMode) {
                                "light" -> "Light"
                                "dark" -> "Dark"
                                else -> "System Default"
                            },
                            onClick = {
                                val next = when (themeMode) {
                                    "system" -> "light"
                                    "light" -> "dark"
                                    else -> "system"
                                }
                                settingsViewModel.setThemeMode(next)
                            }
                        )
                        SettingSwitchRow(
                            icon = Icons.Outlined.Animation,
                            title = "Dynamic Color",
                            subtitle = "Use Material You wallpaper colors",
                            checked = dynamicColor,
                            onCheckedChange = { settingsViewModel.setDynamicColor(it) }
                        )
                        SettingSwitchRow(
                            icon = Icons.Outlined.Animation,
                            title = "Reduce animations",
                            subtitle = "Minimize motion effects",
                            checked = reduceAnimations,
                            onCheckedChange = { settingsViewModel.setReduceAnimations(it) }
                        )
                        }
                        if (activeSection == "tweaks") {
                        SettingSwitchRow(
                            icon = Icons.Outlined.Animation,
                            title = "Hide Card Details",
                            subtitle = "Hide wallpaper name & resolution on cards",
                            checked = hideCardDetails,
                            onCheckedChange = { settingsViewModel.setHideCardDetails(it) }
                        )

                        // Option 3: Hide Categories
                        SettingItemRow(
                            icon = Icons.Outlined.Category,
                            title = "Hide Categories",
                            subtitle = if (hiddenCategories.isEmpty()) "No categories hidden" else "${hiddenCategories.size} hidden (${hiddenCategories.joinToString(", ")})",
                            onClick = { showHideCategoriesDialog = true }
                        )

                        // Option 4: Sync favourites toggle (default on)
                        SettingSwitchRow(
                            icon = Icons.Outlined.Sync,
                            title = "Sync favourites",
                            subtitle = "Keep your saved wallpapers synced",
                            checked = syncFavorites,
                            onCheckedChange = { settingsViewModel.setSyncFavorites(it) }
                        )

                        // Option 5: Clear Cache
                        SettingItemRow(
                            icon = Icons.Outlined.CleaningServices,
                            title = "Clear Cache",
                            subtitle = if (isClearingCache) "Clearing cache..." else settingsViewModel.formatCacheSize(cacheSizeBytes),
                            onClick = {
                                if (!isClearingCache) {
                                    settingsViewModel.clearCache { success ->
                                        if (success) {
                                            Toast.makeText(context, "Cache cleared!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Failed to clear image cache", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        )

                        // Option 5: Check for Updates
                        val currentAppVer = try { BuildConfig.VERSION_NAME } catch (e: Exception) { "v1.1.0" }
                        SettingItemRow(
                            icon = Icons.Outlined.SystemUpdate,
                            title = "Check for Updates",
                            subtitle = "Current version $currentAppVer",
                            onClick = {
                                updateViewModel.checkManual { toastMsg ->
                                    Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        )

                        // -- DIVIDER --
                        SettingsDivider()

                        }
                        if (activeSection == "developer") {
                        // Combined App Connections Tab
                        SettingItemRow(
                            icon = Icons.Outlined.Code,
                            title = "App Connections",
                            subtitle = "Report bug, request feature, app page & Telegram",
                            onClick = { showAppConnectionsDialog = true }
                        )

                        // Changelog
                        SettingItemRow(
                            icon = Icons.Outlined.AutoAwesome,
                            title = "Changelog",
                            subtitle = "View release notes from GitHub",
                            onClick = { showChangelogDialog = true }
                        )

                        }
                        if (activeSection == "data") {
                        // Export Login Credentials (.cswalls)
                        SettingItemRow(
                            icon = Icons.Outlined.PrivacyTip,
                            title = "Export Login Credentials (.cswalls)",
                            subtitle = "Password-encrypted session backup (keep private!)",
                            onClick = {
                                exportPassword = ""
                                showExportDialog = true
                            }
                        )

                        // Option 9: Contact Developer
                        SettingItemRow(
                            icon = Icons.Outlined.Email,
                            title = "Contact Developer",
                            subtitle = "worsmon@proton.me",
                            onClick = {
                                val appVersion = try { BuildConfig.VERSION_NAME } catch (e: Exception) { "1.0.0" }
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:worsmon@proton.me?subject=" + Uri.encode("CSWalls - v$appVersion"))
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "No email client found", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )

                        // -- DIVIDER --
                        SettingsDivider()

                        // Option 10: Privacy Policy
                        SettingItemRow(
                            icon = Icons.Outlined.PrivacyTip,
                            title = "Privacy Policy",
                            subtitle = "Click to read full Privacy Policy (human readable)",
                            onClick = {
                                openUrl(context, "https://github.com/ehsaanullah0/cswalls/blob/main/PRIVACY.md")
                            }
                        )

                        // Option 11: App License
                        SettingItemRow(
                            icon = Icons.Outlined.Gavel,
                            title = "App License",
                            subtitle = "GNU General Public License v3.0",
                            onClick = { showAppLicenseDialog = true }
                        )

                        // Option 12: Open source licenses (EXPLICITLY NO ICON)
                        SettingItemRow(
                            icon = null,
                            title = "Open source licenses",
                            subtitle = "View third-party software licenses",
                            onClick = onLicensesClick
                        )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // FOOTER: Made with ❤️ by Jaival
            AnimatedVisibility(
                visible = isVisible,
                enter = if (reduceAnimations) fadeIn(animationSpec = snap()) else (fadeIn(tween(600)) + slideInVertically(tween(600)) { 30 })
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = me.jaival.telewalls.R.drawable.dev_profile),
                            contentDescription = "EHSAAN ULLAH",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "made with love by",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = "EHSAAN ULLAH",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = primaryColor,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    openUrl(context, "https://github.com/ehsaanullah0")
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showUpToDateFullScreen) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showUpToDateFullScreen = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                IconButton(
                    onClick = { showUpToDateFullScreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val badgeColor = MaterialTheme.colorScheme.tertiaryContainer
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                            val path = androidx.compose.ui.graphics.Path()
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val baseR = size.minDimension * 0.42f
                            val amp = size.minDimension * 0.045f
                            val lobes = 10
                            val steps = 90
                            for (i in 0..steps) {
                                val theta = (i.toDouble() / steps) * 2.0 * Math.PI
                                val r = baseR + amp * kotlin.math.cos(lobes * theta).toFloat()
                                val x = cx + r * kotlin.math.cos(theta).toFloat()
                                val y = cy + r * kotlin.math.sin(theta).toFloat()
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            path.close()
                            drawPath(path = path, color = badgeColor)
                        }
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Text(
                        text = "You're up to date!",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "CSWalls v${BuildConfig.VERSION_NAME} is the latest version.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = {
                            showUpToDateFullScreen = false
                            openUrl(context, "https://github.com/ehsaanullah0/cswalls/releases")
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(
                            topStart = 28.dp,
                            bottomStart = 28.dp,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Text("Releases", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { showUpToDateFullScreen = false },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(
                            topStart = 6.dp,
                            bottomStart = 6.dp,
                            topEnd = 28.dp,
                            bottomEnd = 28.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Close", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showAppConnectionsDialog) {
        AlertDialog(
            onDismissRequest = { showAppConnectionsDialog = false },
            title = { Text("App Connections", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingItemRow(
                        icon = Icons.Outlined.BugReport,
                        title = "Report a Bug",
                        subtitle = "Open an issue on GitHub",
                        onClick = {
                            showAppConnectionsDialog = false
                            openUrl(context, "https://github.com/ehsaanullah0/cswalls/issues")
                        }
                    )
                    SettingItemRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Request a Feature",
                        subtitle = "Suggest improvements on GitHub",
                        onClick = {
                            showAppConnectionsDialog = false
                            openUrl(context, "https://github.com/ehsaanullah0/cswalls/issues")
                        }
                    )
                    SettingItemRow(
                        icon = Icons.Outlined.Code,
                        title = "App Page",
                        subtitle = "github.com/ehsaanullah0/cswalls",
                        onClick = {
                            showAppConnectionsDialog = false
                            openUrl(context, "https://github.com/ehsaanullah0/cswalls")
                        }
                    )
                    SettingItemRow(
                        icon = TelegramIcon,
                        title = "Join me on Telegram",
                        subtitle = "@csehsaantalk",
                        onClick = {
                            showAppConnectionsDialog = false
                            openUrl(context, "https://t.me/csehsaantalk")
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppConnectionsDialog = false }) { Text("Close") }
            }
        )
    }

    if (showChangelogDialog) {
        var releasesText by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
        var isLoadingLog by remember { mutableStateOf(true) }
        LaunchedEffect(Unit) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val conn = java.net.URL("https://api.github.com/repos/ehsaanullah0/cswalls/releases")
                        .openConnection() as java.net.HttpURLConnection
                    conn.setRequestProperty("Accept", "application/vnd.github.v3+json")
                    conn.setRequestProperty("User-Agent", "CSWalls-Android-App")
                    val text = conn.inputStream.bufferedReader().readText()
                    val arr = org.json.JSONArray(text)
                    val list = mutableListOf<Pair<String, String>>()
                    for (i in 0 until minOf(arr.length(), 15)) {
                        val obj = arr.getJSONObject(i)
                        val tag = obj.optString("tag_name", "release")
                        val body = obj.optString("body", "No notes provided.").trim()
                        list.add(tag to body)
                    }
                    releasesText = list
                } catch (_: Exception) {
                    releasesText = listOf("Error" to "Could not fetch changelog from GitHub.")
                } finally {
                    isLoadingLog = false
                }
            }
        }
        AlertDialog(
            onDismissRequest = { showChangelogDialog = false },
            title = { Text("Changelog", fontWeight = FontWeight.Bold) },
            text = {
                if (isLoadingLog) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        releasesText.forEach { (tag, body) ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(tag, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = primaryColor)
                                me.jaival.telewalls.ui.components.MarkdownText(
                                    markdown = body,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            SettingsDivider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChangelogDialog = false }) { Text("Close") }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Login Backup (.cswalls)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Security Notice: Anyone with this file and password can access your Telegram account. Store it securely and never share it publicly. Telegram may also revoke a cloned session if used on two devices at once.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    OutlinedTextField(
                        value = exportPassword,
                        onValueChange = { exportPassword = it },
                        label = { Text("Encryption Password (min 4 chars)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingExportPassword = exportPassword
                        showExportDialog = false
                        exportLauncher.launch("cswalls-backup.cswalls")
                    },
                    enabled = exportPassword.length >= 4
                ) {
                    Text("Export")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Type Selection Dialog
    if (showTypeDialog) {
        AlertDialog(
            onDismissRequest = { showTypeDialog = false },
            title = {
                Text(
                    text = "Select Wallpaper Type",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column {
                    WallpaperTypeFilter.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    settingsViewModel.setWallpaperType(option)
                                    showTypeDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (wallpaperType == option),
                                onClick = {
                                    settingsViewModel.setWallpaperType(option)
                                    showTypeDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = primaryColor)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = option.label,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = option.description,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTypeDialog = false }) {
                    Text("Done", color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Hide Categories Multi-Select Dialog
    if (showHideCategoriesDialog) {
        AlertDialog(
            onDismissRequest = { showHideCategoriesDialog = false },
            title = {
                Text(
                    text = "Hide Categories",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                if (allCategories.isEmpty()) {
                    Text("No categories available.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Select categories you want to hide:",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        allCategories.forEach { category ->
                            val isHidden = hiddenCategories.contains(category)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        settingsViewModel.toggleCategoryHidden(category)
                                    }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isHidden,
                                    onCheckedChange = {
                                        settingsViewModel.toggleCategoryHidden(category)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = primaryColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = category,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isHidden) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHideCategoriesDialog = false }) {
                    Text("Done", color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // App License Dialog
    if (showAppLicenseDialog) {
        AlertDialog(
            onDismissRequest = { showAppLicenseDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Outlined.Gavel, contentDescription = null, tint = primaryColor)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "CSWalls App License", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "GNU GENERAL PUBLIC LICENSE\n" +
                                "Version 3, 29 June 2007\n\n" +
                                "CSWalls Copyright © 2026 EHSAAN ULLAH (ehsaanullah0)\n\n" +
                                "This program is free software: you can redistribute it and/or modify " +
                                "it under the terms of the GNU General Public License as published by " +
                                "the Free Software Foundation, either version 3 of the License, or " +
                                "(at your option) any later version.\n\n" +
                                "This program is distributed in the hope that it will be useful, " +
                                "but WITHOUT ANY WARRANTY; without even the implied warranty of " +
                                "MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the " +
                                "GNU General Public License for more details.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppLicenseDialog = false }) {
                    Text("Close", color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAppLicenseDialog = false
                    showFullLicenseDialog = true
                }) {
                    Text("Open Full License", color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Full GNU License Dialog (Offline Plain Text)
    if (showFullLicenseDialog) {
        val fullLicenseText = remember(context) {
            try {
                context.assets.open("LICENSE").bufferedReader().use { it.readText() }
            } catch (e: Exception) {
                "GNU GENERAL PUBLIC LICENSE\nVersion 3, 29 June 2007"
            }
        }

        AlertDialog(
            onDismissRequest = { showFullLicenseDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Outlined.Gavel, contentDescription = null, tint = primaryColor)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "Full GNU License", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = fullLicenseText,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFullLicenseDialog = false }) {
                    Text("Close", color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Open Source Licenses Dialog
    if (showOpenSourceDialog) {
        AlertDialog(
            onDismissRequest = { showOpenSourceDialog = false },
            title = {
                Text(
                    text = "Open Source Licenses",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "CSWalls is built using the following open source software libraries:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OPEN_SOURCE_LIBRARIES.forEach { lib ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    openUrl(context, lib.url)
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = lib.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = primaryColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = lib.license,
                                            color = primaryColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lib.author,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lib.description,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showOpenSourceDialog = false }) {
                    Text("Close", color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

private fun formatPhoneNumber(phone: String?): String {
    if (phone.isNullOrBlank()) return "Not Available"
    val trimmed = phone.trim()
    return if (trimmed.startsWith("+")) trimmed else "+$trimmed"
}

// Account Details Card Component
@Composable
private fun AccountDetailsCard(
    name: String = "EHSAAN ULLAH",
    phone: String = "Not Available",
    photoPath: String? = null,
    onClick: () -> Unit = {}
) {
    val reduceAnimations = LocalReduceAnimations.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceAnimations) 0.98f else 1.0f,
        animationSpec = if (reduceAnimations) snap() else tween(150, easing = FastOutSlowInEasing),
        label = "accountCardScale"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = if (reduceAnimations) null else ripple(),
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Picture
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (!photoPath.isNullOrBlank()) {
                    AsyncImage(
                        model = photoPath,
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    val initials = name.split(" ")
                        .mapNotNull { it.firstOrNull()?.uppercase() }
                        .take(2)
                        .joinToString("")
                        .ifBlank { "J" }
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // User Info Column (Name & Phone Number)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 19.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = phone,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                contentDescription = "View Account Details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// Official Telegram paper plane logo icon
private val TelegramIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Telegram",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(9.78f, 18.65f)
            lineTo(10.06f, 14.42f)
            lineTo(17.74f, 7.5f)
            curveTo(18.08f, 7.19f, 17.67f, 7.04f, 17.22f, 7.31f)
            lineTo(7.74f, 13.3f)
            lineTo(3.64f, 12.0f)
            curveTo(2.76f, 11.75f, 2.75f, 11.14f, 3.84f, 10.7f)
            lineTo(19.79f, 4.5f)
            curveTo(20.52f, 4.22f, 21.2f, 4.7f, 20.94f, 5.95f)
            lineTo(18.24f, 18.65f)
            curveTo(18.04f, 19.65f, 17.44f, 19.85f, 16.64f, 19.35f)
            lineTo(12.14f, 16.05f)
            lineTo(9.97f, 18.15f)
            curveTo(9.73f, 18.38f, 9.53f, 18.6f, 9.08f, 18.6f)
            close()
        }
    }.build()
}

// Interactive Setting Item Row Component
@Composable
private fun SettingItemRow(
    icon: ImageVector?,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val reduceAnimations = LocalReduceAnimations.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceAnimations) 0.98f else 1.0f,
        animationSpec = if (reduceAnimations) snap() else tween(150, easing = FastOutSlowInEasing),
        label = "clickScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = if (reduceAnimations) null else ripple(),
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(primaryColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
        } else {
            // Indent subtitle/text for items without icon (e.g. Open source licenses)
            Spacer(modifier = Modifier.width(4.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Setting Item Row with Switch Component
@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val reduceAnimations = LocalReduceAnimations.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = if (reduceAnimations) null else ripple()
            ) { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(primaryColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = primaryColor,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        )
    }
}

// Divider Line
@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    )
}

// Helper to open URLs
private fun openUrl(context: android.content.Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
    }
}
