package com.example.ui.screens

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.UpdateCheckState
import com.example.ui.components.PrismActionButton
import com.example.ui.components.PrismSurfaceCard
import com.example.ui.components.PrismText
import com.example.ui.theme.LocalPrismTheme

@Composable
fun UpdatesSectionCard(
    savedRepo: String,
    state: UpdateCheckState,
    onSaveRepo: (String) -> Unit,
    onCheckUpdates: (String) -> Unit,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val theme = LocalPrismTheme.current
    val context = LocalContext.current
    var repoInput by remember { mutableStateOf(savedRepo) }
    var showAdvancedRepo by remember { mutableStateOf(false) }

    LaunchedEffect(savedRepo) {
        if (repoInput.isBlank() && savedRepo.isNotBlank()) {
            repoInput = savedRepo
        }
    }

    val openExternalUrl: (String) -> Unit = { url ->
        val launched = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!launched) {
            onShowMessage("Could not open link. Please check your browser app.")
        }
    }

    val startApkDownload: (String, String) -> Unit = { url, versionTag ->
        val started = runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val cleanTag = versionTag.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val fileName = "MrPlayer2_$cleanTag.apk"
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle("Mr Player 2.0 $versionTag Update")
                .setDescription("Downloading update APK — tap notification when complete to install")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            dm.enqueue(request)
        }.isSuccess
        if (started) {
            onShowMessage("Downloading $versionTag APK! Check notification bar & tap to install.")
        } else {
            openExternalUrl(url)
        }
    }

    val openDownloads: () -> Unit = {
        val launched = runCatching {
            context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }.isSuccess
        if (!launched) {
            onShowMessage("Open your Downloads app to install the downloaded APK.")
        }
    }

    PrismSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        PrismText("App Updates", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (savedRepo.isBlank()) {
                                "Built-in update check • Tap below to check"
                            } else {
                                "Checking APK releases from $savedRepo"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(theme.primary.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = theme.primary
                    )
                }
            }

            PrismActionButton(
                label = if (state is UpdateCheckState.Checking) "Checking..." else "Check Updates",
                icon = Icons.Rounded.SystemUpdate,
                onClick = {
                    if (repoInput.isNotBlank()) onSaveRepo(repoInput)
                    onCheckUpdates(repoInput)
                },
                filled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("check_updates_btn")
            )

            AnimatedVisibility(visible = state !is UpdateCheckState.Idle) {
                when (state) {
                    is UpdateCheckState.Checking -> CheckingBanner()
                    is UpdateCheckState.LiveAppReady -> LiveAppReadyBanner(state, openExternalUrl, onDismiss)
                    is UpdateCheckState.UpToDate -> UpToDateBanner(state, openExternalUrl, onDismiss)
                    is UpdateCheckState.UpdateAvailable -> UpdateAvailableBanner(
                        state = state,
                        onDownloadApk = startApkDownload,
                        onOpenDownloads = openDownloads,
                        openExternalUrl = openExternalUrl,
                        onDismiss = onDismiss
                    )
                    is UpdateCheckState.Error -> UpdateErrorBanner(state.message, onDismiss)
                    is UpdateCheckState.Idle -> Unit
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { showAdvancedRepo = !showAdvancedRepo },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("toggle_github_repo_btn")
                ) {
                    Icon(
                        imageVector = if (showAdvancedRepo) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = theme.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (showAdvancedRepo) "Hide GitHub source" else "Custom GitHub repo (optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.textSecondary
                    )
                }
            }

            AnimatedVisibility(visible = showAdvancedRepo) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        label = { Text("GitHub Repo (owner/repo)") },
                        placeholder = { Text("Leave blank to use built-in live link") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("update_repo_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = theme.primary,
                            unfocusedBorderColor = theme.borderColor,
                            focusedLabelColor = theme.primary,
                            unfocusedLabelColor = theme.textSecondary,
                            focusedTextColor = theme.textPrimary,
                            unfocusedTextColor = theme.textPrimary,
                            cursorColor = theme.primary
                        )
                    )
                    if (repoInput.isNotBlank()) {
                        TextButton(
                            onClick = {
                                repoInput = ""
                                onSaveRepo("")
                                onDismiss()
                            },
                            modifier = Modifier.testTag("clear_github_repo_btn")
                        ) {
                            Text("Reset to built-in live link", color = theme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveAppReadyBanner(
    state: UpdateCheckState.LiveAppReady,
    openExternalUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.primary.copy(alpha = 0.16f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Latest build ready",
                tint = theme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                PrismText(
                    "Latest Build Ready (v${state.currentVersion})",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    state.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textSecondary
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_update_state_btn")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = theme.textSecondary)
            }
        }

        PrismActionButton(
            label = "Open Latest Preview",
            icon = Icons.Rounded.OpenInNew,
            onClick = { openExternalUrl(state.appUrl) },
            filled = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("install_update_btn")
        )
        Text(
            text = "To download an APK update directly inside the phone, publish a GitHub Release with an .apk file and link it below.",
            style = MaterialTheme.typography.labelSmall,
            color = theme.textSecondary
        )
    }
}

@Composable
private fun CheckingBanner() {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(theme.surface.copy(alpha = 0.65f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
            color = theme.primary
        )
        Text(
            "Checking GitHub Releases for latest version...",
            style = MaterialTheme.typography.bodySmall,
            color = theme.textPrimary
        )
    }
}

@Composable
private fun UpToDateBanner(
    state: UpdateCheckState.UpToDate,
    openExternalUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(theme.primary.copy(alpha = 0.14f))
            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Up to date",
            tint = theme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "You're on the latest version (v${state.currentVersion})",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = theme.textPrimary
            )
            if (state.releasePageUrl != null) {
                TextButton(
                    onClick = { openExternalUrl(state.releasePageUrl) },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("view_current_release_btn")
                ) {
                    Text(
                        "View release ${state.latestTag ?: ""}".trim(),
                        color = theme.primary
                    )
                }
            }
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("dismiss_update_state_btn")
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = theme.textSecondary)
        }
    }
}

@Composable
private fun UpdateAvailableBanner(
    state: UpdateCheckState.UpdateAvailable,
    onDownloadApk: (String, String) -> Unit,
    onOpenDownloads: () -> Unit,
    openExternalUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    var downloadTriggered by remember(state.latestTag) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.primary.copy(alpha = 0.16f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = "Update available",
                tint = theme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                PrismText("${state.latestTag} Available", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = buildString {
                        append(state.title)
                        if (state.publishedAt.isNotBlank()) append(" • ${state.publishedAt}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = theme.textSecondary
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_update_state_btn")
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = theme.textSecondary)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 120.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(theme.surface.copy(alpha = 0.6f))
                .verticalScroll(rememberScrollState())
                .padding(10.dp)
        ) {
            Text(
                text = state.changelog,
                style = MaterialTheme.typography.bodySmall,
                color = theme.textPrimary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.isDirectApk) {
                PrismActionButton(
                    label = if (downloadTriggered) "Open Downloads" else "Download & Install",
                    icon = Icons.Rounded.Download,
                    onClick = {
                        if (downloadTriggered) {
                            onOpenDownloads()
                        } else {
                            downloadTriggered = true
                            onDownloadApk(state.downloadUrl, state.latestTag)
                        }
                    },
                    filled = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("install_update_btn")
                )
            } else {
                PrismActionButton(
                    label = "Open Release Page",
                    icon = Icons.Rounded.OpenInNew,
                    onClick = { openExternalUrl(state.releasePageUrl) },
                    filled = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("install_update_btn")
                )
            }
            if (state.isDirectApk && state.releasePageUrl != state.downloadUrl) {
                TextButton(
                    onClick = { openExternalUrl(state.releasePageUrl) },
                    modifier = Modifier.testTag("release_notes_btn")
                ) {
                    Text("Notes", color = theme.primary)
                }
            }
        }
        Text(
            text = when {
                state.isDirectApk && downloadTriggered ->
                    "Downloading to your Downloads folder. Tap the finished notification (or Open Downloads) to install."
                state.isDirectApk ->
                    "Downloads the release APK directly to your phone without leaving the app."
                else ->
                    "This release has no attached .apk file yet — attach an APK to the GitHub Release for 1-tap download."
            },
            style = MaterialTheme.typography.labelSmall,
            color = theme.textSecondary
        )
    }
}

@Composable
private fun UpdateErrorBanner(
    message: String,
    onDismiss: () -> Unit
) {
    val theme = LocalPrismTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFF5252).copy(alpha = 0.14f))
            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = "Update check error",
            tint = Color(0xFFFF6E6E),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = theme.textPrimary,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("dismiss_update_state_btn")
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = theme.textSecondary)
        }
    }
}
