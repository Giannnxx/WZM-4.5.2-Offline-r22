package com.aistudio.wzmoffline.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.wzmoffline.R
import com.aistudio.wzmoffline.data.AppConstants
import com.aistudio.wzmoffline.data.L10n
import com.aistudio.wzmoffline.data.LauncherState
import com.aistudio.wzmoffline.data.StepStatus
import com.aistudio.wzmoffline.ui.theme.AmberAccent
import com.aistudio.wzmoffline.ui.theme.BgCharcoal
import com.aistudio.wzmoffline.ui.theme.ChipTrack
import com.aistudio.wzmoffline.ui.theme.OnAmber
import com.aistudio.wzmoffline.ui.theme.RuleSolid
import com.aistudio.wzmoffline.ui.theme.StatusGreen
import com.aistudio.wzmoffline.ui.theme.SurfaceRaised
import com.aistudio.wzmoffline.ui.theme.TextMuted
import com.aistudio.wzmoffline.ui.theme.TextPrimary
import com.aistudio.wzmoffline.ui.theme.TextSub

@Composable
fun LauncherScreen(
    isZh: Boolean,
    state: LauncherState,
    onEnterLobby: () -> Unit,
    onImportZip: (Uri) -> Unit,
    onOpenMirror: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onRecheck: () -> Unit,
    onToggleLang: () -> Unit
) {
    val zipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportZip(uri)
    }

    Box(modifier = Modifier.fillMaxSize().background(BgCharcoal)) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_tactical),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier.fillMaxWidth().height(260.dp).align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(BgCharcoal.copy(alpha = 0.35f), BgCharcoal)
                    )
                )
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wide = maxWidth >= 700.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WZM",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${AppConstants.APK_VERSION} ${AppConstants.VERSION_LABEL}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberAccent
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = onRecheck,
                        modifier = Modifier.testTag("launcher_recheck_button")
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, tint = TextSub, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(L10n.t(isZh, "Recheck", "重检"), color = TextSub)
                    }
                    TextButton(
                        onClick = onToggleLang,
                        modifier = Modifier.testTag("launcher_lang_button")
                    ) {
                        Text(if (isZh) "EN" else "中", color = AmberAccent, style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(if (wide) 56.dp else 44.dp))

                if (wide) {
                    Row(
                        modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        LauncherMainPane(isZh, state, onEnterLobby, { zipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) }, Modifier.weight(1.2f))
                        LauncherStepsPane(isZh, state, Modifier.weight(0.9f))
                    }
                } else {
                    Column(
                        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        LauncherMainPane(isZh, state, onEnterLobby, { zipPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) })
                        LauncherStepsPane(isZh, state)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                LauncherPackDownloadCard(
                    isZh = isZh,
                    state = state,
                    onOpenMirror = onOpenMirror,
                    onCopyLink = { onCopyText(L10n.t(isZh, "Mirror link", "网盘链接"), state.packMirrorUrl) },
                    onCopyPath = { onCopyText(L10n.t(isZh, "Folder path", "目录路径"), state.targetDirPath) },
                    modifier = Modifier.widthIn(max = if (wide) 880.dp else 520.dp).fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun LauncherMainPane(
    isZh: Boolean,
    state: LauncherState,
    onEnterLobby: () -> Unit,
    onPickZip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = if (isZh) state.titleZh else state.titleEn,
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(18.dp))

        LauncherProgressTrack(progress = state.progress, indeterminate = state.indeterminate)

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = L10n.formatTimer(state.elapsedSec),
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
            Text(
                text = state.rateText,
                style = MaterialTheme.typography.labelMedium,
                color = AmberAccent
            )
        }

        if (state.statusText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = state.statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSub
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onEnterLobby,
                enabled = state.canEnterLobby,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberAccent,
                    contentColor = OnAmber,
                    disabledContainerColor = ChipTrack,
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier.height(48.dp).testTag("launcher_enter_lobby_button")
            ) {
                Text(
                    text = L10n.t(isZh, "Enter Lobby", "进入大厅"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
            if (state.showImportButton) {
                OutlinedButton(
                    onClick = onPickZip,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RuleSolid),
                    modifier = Modifier.height(48.dp).testTag("launcher_import_zip_button")
                ) {
                    Icon(Icons.Outlined.FolderZip, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = L10n.t(isZh, "Import .zip", "导入数据包"),
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun LauncherProgressTrack(progress: Float, indeterminate: Boolean) {
    val inf = rememberInfiniteTransition(label = "bar_sweep")
    val sweep by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep_x"
    )
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(ChipTrack)
    ) {
        if (indeterminate) {
            val segW = maxWidth * 0.34f
            val travel = maxWidth - segW
            Box(
                modifier = Modifier
                    .padding(start = (travel * sweep).coerceAtLeast(0.dp))
                    .width(segW)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(AmberAccent)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(AmberAccent)
            )
        }
    }
}

@Composable
private fun LauncherStepsPane(
    isZh: Boolean,
    state: LauncherState,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceRaised,
        border = BorderStroke(1.dp, RuleSolid),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            state.steps.forEach { step ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                when (step.status) {
                                    StepStatus.DONE -> StatusGreen.copy(alpha = 0.18f)
                                    StepStatus.ACTIVE -> AmberAccent.copy(alpha = 0.2f)
                                    StepStatus.WARN -> AmberAccent.copy(alpha = 0.16f)
                                    StepStatus.PENDING -> ChipTrack
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when (step.status) {
                            StepStatus.DONE -> Icon(Icons.Filled.Check, contentDescription = null, tint = StatusGreen, modifier = Modifier.size(14.dp))
                            StepStatus.ACTIVE -> CircularProgressIndicator(color = AmberAccent, strokeWidth = 2.dp, modifier = Modifier.size(13.dp))
                            StepStatus.WARN -> Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(14.dp))
                            StepStatus.PENDING -> Box(Modifier.size(6.dp).clip(CircleShape).background(TextMuted))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isZh) step.labelZh else step.labelEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (step.status == StepStatus.PENDING) TextMuted else TextPrimary
                        )
                        if (step.detail.isNotEmpty()) {
                            Text(
                                text = step.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSub
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LauncherPackDownloadCard(
    isZh: Boolean,
    state: LauncherState,
    onOpenMirror: () -> Unit,
    onCopyLink: () -> Unit,
    onCopyPath: () -> Unit,
    modifier: Modifier = Modifier
) {
    val freeText = if (state.freeBytes > 0L) L10n.formatBytes(state.freeBytes) else L10n.t(isZh, "Unknown", "未知")
    val enoughSpace = state.freeBytes == 0L || state.freeBytes >= state.unpackedGb.toLong() * 1024L * 1024L * 1024L

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceRaised,
        border = BorderStroke(1.dp, RuleSolid),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.Storage, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                Text(
                    text = L10n.t(isZh, "Download data pack separately", "单独下载数据包"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }

            Text(
                text = L10n.t(
                    isZh,
                    "1. Open the 123pan mirror link below and save the .zip archive to your phone.\n2. Tap \"Import .zip\" above to extract it safely into the app folder.\n3. Or extract manually into the destination path shown below.",
                    "1. 点击下方打开 123 网盘镜像并将 .zip 数据包下载到手机。\n2. 返回本页点击上方「导入数据包」安全解压。\n3. 也可以手动解压到下方显示的目标目录。"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSub
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ChipTrack,
                border = BorderStroke(1.dp, RuleSolid),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = L10n.t(isZh, "MIRROR URL (123PAN)", "网盘镜像地址（123pan）"),
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberAccent
                    )
                    Text(
                        text = state.packMirrorUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenMirror,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber),
                    modifier = Modifier.height(48.dp).testTag("launcher_open_mirror_button")
                ) {
                    Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(L10n.t(isZh, "Open Mirror", "打开网盘"))
                }
                OutlinedButton(
                    onClick = onCopyLink,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RuleSolid),
                    modifier = Modifier.height(48.dp).testTag("launcher_copy_mirror_button")
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = TextSub, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(L10n.t(isZh, "Copy Link", "复制链接"), color = TextPrimary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = L10n.t(
                        isZh,
                        "Pack: ${state.minPackGb} GB+ zip · ~${state.unpackedGb} GB unpacked · Android ${state.minAndroid}+ · ${state.minRamGb} GB RAM",
                        "压缩包：${state.minPackGb} GB+ · 解压后约 ${state.unpackedGb} GB · Android ${state.minAndroid}+ · ${state.minRamGb} GB 内存"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = L10n.t(
                    isZh,
                    "Free storage on device: $freeText${if (!enoughSpace) " (low space for ${state.unpackedGb} GB unpack)" else ""}",
                    "设备可用空间：$freeText${if (!enoughSpace) "（不足以解压 ${state.unpackedGb} GB 数据包）" else ""}"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = if (enoughSpace) StatusGreen else AmberAccent
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ChipTrack,
                border = BorderStroke(1.dp, RuleSolid),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = L10n.t(isZh, "TARGET FOLDER", "目标目录"),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = state.targetDirPath,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSub
                        )
                    }
                    TextButton(
                        onClick = onCopyPath,
                        modifier = Modifier.testTag("launcher_copy_path_button")
                    ) {
                        Text(L10n.t(isZh, "Copy", "复制"), color = AmberAccent)
                    }
                }
            }
        }
    }
}

