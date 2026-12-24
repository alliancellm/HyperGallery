package com.nicemensclub.hypergallery.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nicemensclub.hypergallery.BuildConfig
import com.nicemensclub.hypergallery.R
import com.nicemensclub.hypergallery.data.AppUpdateInfo
import com.nicemensclub.hypergallery.data.AppUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File

private enum class UpdateStep {
    AVAILABLE,
    NEEDS_PERMISSION,
    DOWNLOADING,
    READY_TO_INSTALL,
    ERROR,
}

@Composable
fun UpdateDialog(
    update: AppUpdateInfo,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var step by remember(update.tagName) { mutableStateOf(UpdateStep.AVAILABLE) }
    var progress by remember(update.tagName) { mutableFloatStateOf(0f) }
    var downloadedApk by remember(update.tagName) { mutableStateOf<File?>(null) }
    var errorMessage by remember(update.tagName) { mutableStateOf<String?>(null) }
    var downloadJob by remember(update.tagName) { mutableStateOf<Job?>(null) }

    fun startDownloadAndInstall() {
        if (!AppUpdater.canInstallPackages(context)) {
            step = UpdateStep.NEEDS_PERMISSION
            return
        }
        errorMessage = null
        progress = 0f
        step = UpdateStep.DOWNLOADING
        downloadJob?.cancel()
        downloadJob = scope.launch {
            try {
                val apkFile = AppUpdater.downloadApk(context, update) { p ->
                    progress = p
                }
                downloadedApk = apkFile
                step = UpdateStep.READY_TO_INSTALL
                AppUpdater.launchApkInstaller(context, apkFile)
            } catch (_: CancellationException) {
                step = UpdateStep.AVAILABLE
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Download failed"
                step = UpdateStep.ERROR
            }
        }
    }

    val installPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        if (AppUpdater.canInstallPackages(context)) {
            val ready = downloadedApk
            if (ready != null && ready.exists()) {
                step = UpdateStep.READY_TO_INSTALL
                AppUpdater.launchApkInstaller(context, ready)
            } else {
                startDownloadAndInstall()
            }
        }
    }

    val sizeLabel = remember(update.apkSizeBytes) {
        if (update.apkSizeBytes > 0L) "%.1f MB".format(update.apkSizeBytes / 1_048_576.0) else ""
    }

    AlertDialog(
        onDismissRequest = {
            if (step != UpdateStep.DOWNLOADING) onDismiss()
        },
        icon = {
            Icon(
                imageVector = Icons.Outlined.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = stringResource(R.string.update_available_title, update.versionName),
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} → v${update.versionName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (sizeLabel.isNotEmpty()) {
                        Text(
                            text = sizeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                when (step) {
                    UpdateStep.AVAILABLE -> {
                        if (update.releaseNotes.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
                            ) {
                                Text(
                                    text = update.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .verticalScroll(rememberScrollState())
                                        .padding(12.dp),
                                )
                            }
                        }
                    }
                    UpdateStep.NEEDS_PERMISSION -> {
                        Text(
                            text = stringResource(R.string.update_permission_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    UpdateStep.DOWNLOADING -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.update_downloading, (progress * 100).toInt()),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    UpdateStep.READY_TO_INSTALL -> {
                        Text(
                            text = stringResource(R.string.update_ready_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    UpdateStep.ERROR -> {
                        Text(
                            text = errorMessage ?: stringResource(R.string.update_download_failed),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (step) {
                UpdateStep.AVAILABLE, UpdateStep.ERROR -> {
                    Button(onClick = { startDownloadAndInstall() }) {
                        Text(
                            stringResource(
                                if (step == UpdateStep.ERROR) R.string.update_action_retry
                                else R.string.update_action_now
                            )
                        )
                    }
                }
                UpdateStep.NEEDS_PERMISSION -> {
                    Button(onClick = {
                        installPermissionLauncher.launch(AppUpdater.createInstallPermissionIntent(context))
                    }) {
                        Text(stringResource(R.string.update_action_allow_install))
                    }
                }
                UpdateStep.DOWNLOADING -> Unit
                UpdateStep.READY_TO_INSTALL -> {
                    Button(onClick = {
                        downloadedApk?.let { apk ->
                            if (AppUpdater.canInstallPackages(context)) {
                                AppUpdater.launchApkInstaller(context, apk)
                            } else {
                                step = UpdateStep.NEEDS_PERMISSION
                            }
                        }
                    }) {
                        Text(stringResource(R.string.update_action_install))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                downloadJob?.cancel()
                onDismiss()
            }) {
                Text(
                    stringResource(
                        if (step == UpdateStep.DOWNLOADING) R.string.action_cancel
                        else R.string.update_action_later
                    )
                )
            }
        },
    )
}
