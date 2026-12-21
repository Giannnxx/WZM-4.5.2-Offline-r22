package com.aistudio.wzmoffline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.aistudio.wzmoffline.data.GameSpecs
import com.aistudio.wzmoffline.data.L10n
import com.aistudio.wzmoffline.data.SessionPhase
import com.aistudio.wzmoffline.ui.components.CardGroup
import com.aistudio.wzmoffline.ui.components.OptionChipRow
import com.aistudio.wzmoffline.ui.components.SectionHeader
import com.aistudio.wzmoffline.ui.components.StepperSettingRow
import com.aistudio.wzmoffline.ui.components.SubtleDivider
import com.aistudio.wzmoffline.ui.components.ToggleSettingRow
import com.aistudio.wzmoffline.ui.components.WzmChip
import com.aistudio.wzmoffline.ui.state.AppUiState
import com.aistudio.wzmoffline.ui.theme.AmberAccent
import com.aistudio.wzmoffline.ui.theme.AmberTint
import com.aistudio.wzmoffline.ui.theme.BgCharcoal
import com.aistudio.wzmoffline.ui.theme.RuleSolid
import com.aistudio.wzmoffline.ui.theme.TextPrimary
import com.aistudio.wzmoffline.ui.theme.TextSub

@Composable
fun GraphicsScreen(
    state: AppUiState,
    onSelectSubTab: (String) -> Unit,
    onGfxOnChange: (Boolean) -> Unit,
    onCellDlChange: (Boolean) -> Unit,
    onSetGfx: (String, Int) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zh = state.isZh
    val specs = GameSpecs.gfxSpecs.filter { it.tab == state.gfxSubTab }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(BgCharcoal),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                if (state.pendingLobbyKeys.isNotEmpty() && state.sessionPhase == SessionPhase.IN_MATCH) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberTint,
                        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(20.dp))
                            Text(
                                text = L10n.t(
                                    zh,
                                    "Changes to ${state.pendingLobbyKeys.joinToString(", ")} take effect after returning to the lobby.",
                                    "修改的 ${state.pendingLobbyKeys.joinToString("、")} 将在返回大厅后生效。"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }

                CardGroup {
                    ToggleSettingRow(
                        label = L10n.t(zh, "Custom graphics overrides", "启用自定义画质"),
                        description = L10n.t(zh, "Applies resolution, preset, and Dvar overrides.", "应用分辨率、预设与高级 Dvar 参数。"),
                        checked = state.gfx.enabled,
                        onCheckedChange = onGfxOnChange,
                        badge = if (state.sessionPhase == SessionPhase.IN_MATCH && "on" in state.pendingLobbyKeys) L10n.t(zh, "Lobby", "待生效") else null,
                        testTag = "gfx_master_toggle"
                    )
                    SubtleDivider()
                    ToggleSettingRow(
                        label = L10n.t(zh, "Allow mobile data downloads", "允许流量下载资源"),
                        description = L10n.t(zh, "Download optional assets without Wi-Fi.", "允许在非 Wi-Fi 网络下下载资源。"),
                        checked = state.gfx.cellDl,
                        onCheckedChange = onCellDlChange,
                        testTag = "gfx_celldl_toggle"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameSpecs.gfxSubTabs.forEach { (id, en, cn) ->
                        WzmChip(
                            label = if (zh) cn else en,
                            selected = state.gfxSubTab == id,
                            onClick = { onSelectSubTab(id) },
                            testTag = "gfx_tab_$id"
                        )
                    }
                }

                SectionHeader(
                    title = GameSpecs.gfxSubTabs.firstOrNull { it.first == state.gfxSubTab }
                        ?.let { if (zh) it.third else it.second } ?: ""
                )

                CardGroup {
                    specs.forEachIndexed { idx, spec ->
                        if (idx > 0) SubtleDivider()
                        val cur = state.gfx.values[spec.key] ?: spec.defaultValue
                        val badge = if (state.sessionPhase == SessionPhase.IN_MATCH && spec.key in state.pendingLobbyKeys) {
                            L10n.t(zh, "Lobby", "返回大厅生效")
                        } else null

                        when (spec.type) {
                            "toggle" -> ToggleSettingRow(
                                label = if (zh) spec.labelZh else spec.labelEn,
                                description = if (zh) spec.descZh else spec.descEn,
                                checked = cur != 0,
                                onCheckedChange = { onSetGfx(spec.key, if (it) 1 else 0) },
                                badge = badge,
                                testTag = "gfx_${spec.key}"
                            )
                            "chip" -> OptionChipRow(
                                label = if (zh) spec.labelZh else spec.labelEn,
                                description = if (zh) spec.descZh else spec.descEn,
                                options = spec.options.map { if (zh) it.second else it.first },
                                selectedIndex = cur.coerceIn(0, spec.options.lastIndex),
                                onSelect = { onSetGfx(spec.key, it) },
                                badge = badge,
                                testTagPrefix = "gfx_${spec.key}"
                            )
                            else -> StepperSettingRow(
                                label = if (zh) spec.labelZh else spec.labelEn,
                                description = if (zh) spec.descZh else spec.descEn,
                                value = cur,
                                min = spec.min,
                                max = spec.max,
                                step = spec.step,
                                formatValue = { "$it${spec.formatSuffix}" },
                                onValueChange = { onSetGfx(spec.key, it) },
                                badge = badge,
                                testTagPrefix = "gfx_${spec.key}"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onResetDefaults,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RuleSolid),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("gfx_reset_button")
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null, tint = TextSub, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(L10n.t(zh, "Reset all graphics to default", "恢复全部默认画质"), color = TextSub)
                }
            }
        }
    }
}
