package com.aistudio.wzmoffline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.wzmoffline.R
import com.aistudio.wzmoffline.data.AppConstants
import com.aistudio.wzmoffline.data.GameSpecs
import com.aistudio.wzmoffline.data.L10n
import com.aistudio.wzmoffline.ui.components.CardGroup
import com.aistudio.wzmoffline.ui.components.OptionChipRow
import com.aistudio.wzmoffline.ui.components.SectionHeader
import com.aistudio.wzmoffline.ui.components.StepperSettingRow
import com.aistudio.wzmoffline.ui.components.SubtleDivider
import com.aistudio.wzmoffline.ui.components.ToggleSettingRow
import com.aistudio.wzmoffline.ui.state.AppUiState
import com.aistudio.wzmoffline.ui.theme.AmberAccent
import com.aistudio.wzmoffline.ui.theme.BgCharcoal
import com.aistudio.wzmoffline.ui.theme.OnAmber
import com.aistudio.wzmoffline.ui.theme.RuleSolid
import com.aistudio.wzmoffline.ui.theme.SurfaceRaised
import com.aistudio.wzmoffline.ui.theme.TextMuted
import com.aistudio.wzmoffline.ui.theme.TextPrimary
import com.aistudio.wzmoffline.ui.theme.TextSub

@Composable
fun ToolsScreen(
    state: AppUiState,
    onFpsOverlayChange: (Boolean) -> Unit,
    onHighRefreshChange: (Boolean) -> Unit,
    onBallModeChange: (Int) -> Unit,
    onBallAlphaChange: (Int) -> Unit,
    onPadKeepChange: (Boolean) -> Unit,
    onExportLogs: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenPackPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zh = state.isZh

    LazyColumn(
        modifier = modifier.fillMaxSize().background(BgCharcoal),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                SectionHeader(title = L10n.t(zh, "Display & controls", "显示与操作"))
                CardGroup {
                    ToggleSettingRow(
                        label = L10n.t(zh, "FPS counter", "帧率显示"),
                        description = L10n.t(zh, "Shows the live frame rate in the top corner.", "在屏幕角落显示实时帧率。"),
                        checked = state.fpsOverlay,
                        onCheckedChange = onFpsOverlayChange,
                        testTag = "tools_fps_toggle"
                    )
                    SubtleDivider()
                    ToggleSettingRow(
                        label = L10n.t(zh, "High refresh rate", "高刷新率"),
                        description = L10n.t(zh, "Requests the highest supported screen refresh rate.", "请求屏幕切换至最高刷新率。"),
                        checked = state.highRefresh,
                        onCheckedChange = onHighRefreshChange,
                        testTag = "tools_refresh_toggle"
                    )
                    SubtleDivider()
                    OptionChipRow(
                        label = L10n.t(zh, "Floating ball", "悬浮球"),
                        description = L10n.t(zh, "Quick access circle overlay inside the app.", "可拖动的快捷悬浮球。"),
                        options = GameSpecs.ballModeOptions.map { if (zh) it.second else it.first },
                        selectedIndex = state.ballMode,
                        onSelect = onBallModeChange,
                        testTagPrefix = "tools_ballmode"
                    )
                    SubtleDivider()
                    StepperSettingRow(
                        label = L10n.t(zh, "Ball opacity", "悬浮球透明度"),
                        description = L10n.t(zh, "Lower is more see-through. 20% at the lowest.", "越低越透明，最低 20%。"),
                        value = state.ballAlpha,
                        min = 2,
                        max = 10,
                        formatValue = { "${it * 10}%" },
                        onValueChange = onBallAlphaChange,
                        testTagPrefix = "tools_ballalpha"
                    )
                    SubtleDivider()
                    ToggleSettingRow(
                        label = L10n.t(zh, "Keep controller mode", "保持手柄模式"),
                        description = L10n.t(zh, "Prevents switching back to touch after respawn.", "避免复活后被切回触控模式。"),
                        checked = state.padKeep,
                        onCheckedChange = onPadKeepChange,
                        testTag = "tools_padkeep_toggle"
                    )
                }

                SectionHeader(title = L10n.t(zh, "Maintenance", "维护"))
                CardGroup {
                    ActionTile(
                        title = L10n.t(zh, "Diagnostic logs", "诊断日志"),
                        description = L10n.t(zh, "Export device info and saved settings via share sheet.", "导出设备信息与当前配置用于反馈排查。"),
                        buttonText = L10n.t(zh, "Export", "导出"),
                        icon = Icons.Outlined.Share,
                        onClick = onExportLogs,
                        testTag = "tools_export_logs_button"
                    )
                    SubtleDivider()
                    ActionTile(
                        title = L10n.t(zh, "Data pack", "数据包管理"),
                        description = L10n.t(
                            zh,
                            "Local pack: ${L10n.formatBytes(state.launcher.localPackBytes)} (${state.launcher.localPackFiles} files). Opens updater page.",
                            "本地数据包：${L10n.formatBytes(state.launcher.localPackBytes)}（${state.launcher.localPackFiles} 个文件）。"
                        ),
                        buttonText = L10n.t(zh, "Open", "打开"),
                        icon = Icons.Outlined.FolderZip,
                        onClick = onOpenPackPage,
                        testTag = "tools_open_pack_button"
                    )
                    SubtleDivider()
                    ActionTile(
                        title = L10n.t(zh, "Script update", "脚本更新"),
                        description = state.hotCheckStatus.ifEmpty {
                            "${AppConstants.APK_VERSION} ${AppConstants.VERSION_LABEL} · Build ${state.launcher.currentBuild}"
                        },
                        buttonText = L10n.t(zh, "Check", "检查更新"),
                        icon = Icons.Outlined.SystemUpdate,
                        onClick = onCheckUpdates,
                        testTag = "tools_check_update_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionTile(
    title: String,
    description: String,
    buttonText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber),
            modifier = Modifier.height(48.dp).testTag(testTag)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(buttonText, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun AboutScreen(
    isZh: Boolean,
    build: Int,
    onCopy: (String, String) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tips = if (isZh) {
        listOf(
            "在「对局」里选好地图、模式和人机数量，确认击杀目前仅限核弹小镇。",
            "在「画面」里自定义渲染分辨率、帧率上限、抗锯齿与高级 Dvar。",
            "社区共享的画质配置支持一键套用到本地设置。",
            "数据包支持通过系统文件选择器安全导入 .zip 文件。"
        )
    } else {
        listOf(
            "Pick a map, mode, and bot count in Match. Kill Confirmed automatically locks to Nuketown.",
            "Customize resolution, frame rate cap, AA, and advanced Dvars under Graphics.",
            "Shared graphics configs from the Community can be applied in one tap.",
            "Import local .zip data packs safely using the zero-permission document picker."
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(BgCharcoal),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceRaised,
                    border = BorderStroke(1.dp, RuleSolid)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_wzm_logo),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(60.dp).clip(CircleShape).border(1.5.dp, AmberAccent.copy(alpha = 0.6f), CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("WZM Offline", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text(
                                "${AppConstants.APK_VERSION} ${AppConstants.VERSION_LABEL} · Build $build",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                L10n.t(
                                    isZh,
                                    "Offline companion for local matches, custom graphics, and community sharing.",
                                    "离线版伴侣应用：本地对局配置、画质调节与社区分享。"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSub
                            )
                        }
                    }
                }

                SectionHeader(title = L10n.t(isZh, "Authors", "作者"))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AuthorCard(
                        avatarRes = R.drawable.img_author_pixelgamer,
                        name = "Pixel Gamer 4k",
                        role = L10n.t(isZh, "Original author", "原作者"),
                        bio = L10n.t(
                            isZh,
                            "Original author of the WZM offline build. Reverse engineering, offline launch, and local hosting come from his work.",
                            "WZM 离线版的原作者。本体逆向、离线启动、本地开房等都出自他的工作。"
                        ),
                        primaryAction = "@4k_isn",
                        onPrimary = { onOpenUrl(AppConstants.LINK_X) }
                    )
                    AuthorCard(
                        avatarRes = R.drawable.img_author_tomato,
                        name = "番茄酱诶",
                        role = L10n.t(isZh, "Chinese edition", "中文改版"),
                        bio = L10n.t(
                            isZh,
                            "Looks after hot updates, native panel, community hub, crash recovery, and translation.",
                            "维护热更新、原生面板、社区、崩溃恢复与汉化。"
                        ),
                        primaryAction = "Bilibili",
                        onPrimary = { onOpenUrl(AppConstants.LINK_BILIBILI) },
                        secondaryAction = "QQ 3758208070",
                        onSecondary = { onCopy("QQ", "3758208070") }
                    )
                }

                SectionHeader(title = L10n.t(isZh, "Community group", "交流群"))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceRaised,
                    border = BorderStroke(1.dp, RuleSolid)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "QQ ${AppConstants.QQ_GROUP}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = L10n.t(isZh, "Ask questions, report bugs, and follow updates.", "反馈问题、交流配置与获取更新动态。"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSub
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onCopy("QQ Group", AppConstants.QQ_GROUP) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(48.dp).testTag("about_copy_qq_button")
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(L10n.t(isZh, "Copy ID", "复制群号"), color = TextPrimary)
                            }
                            Button(
                                onClick = { onOpenUrl(AppConstants.LINK_QQ_GROUP) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = OnAmber),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(L10n.t(isZh, "Join group", "加入群聊"))
                            }
                        }
                    }
                }

                SectionHeader(title = L10n.t(isZh, "Tips", "使用提示"))
                CardGroup {
                    tips.forEachIndexed { idx, tip ->
                        if (idx > 0) SubtleDivider()
                        Row(modifier = Modifier.padding(vertical = 10.dp)) {
                            Text("${idx + 1}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AmberAccent, modifier = Modifier.width(24.dp))
                            Text(tip, style = MaterialTheme.typography.bodySmall, color = TextSub, modifier = Modifier.weight(1f))
                        }
                    }
                }

                SectionHeader(title = L10n.t(isZh, "Notice", "说明"))
                Text(
                    text = L10n.t(
                        isZh,
                        "Free to share, not for sale. Call of Duty belongs to Activision. This project has no affiliation with Activision and is shared for study and research only.",
                        "免费分享，禁止倒卖。《使命召唤》版权归 Activision 所有，本项目与官方无关，仅供学习研究使用。"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun AuthorCard(
    avatarRes: Int,
    name: String,
    role: String,
    bio: String,
    primaryAction: String,
    onPrimary: () -> Unit,
    secondaryAction: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceRaised,
        border = BorderStroke(1.dp, RuleSolid)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = stringResource(R.string.cd_author_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                )
                Column {
                    Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Text(role, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
            Text(bio, style = MaterialTheme.typography.bodySmall, color = TextSub)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onPrimary, shape = RoundedCornerShape(8.dp), modifier = Modifier.height(48.dp)) {
                    Text(primaryAction, color = AmberAccent)
                }
                if (secondaryAction != null && onSecondary != null) {
                    OutlinedButton(onClick = onSecondary, shape = RoundedCornerShape(8.dp), modifier = Modifier.height(48.dp)) {
                        Text(secondaryAction, color = TextSub)
                    }
                }
            }
        }
    }
}
