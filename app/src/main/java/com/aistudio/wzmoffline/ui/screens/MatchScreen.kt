package com.aistudio.wzmoffline.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.aistudio.wzmoffline.data.GameSpecs
import com.aistudio.wzmoffline.data.L10n
import com.aistudio.wzmoffline.data.SessionPhase
import com.aistudio.wzmoffline.ui.components.CardGroup
import com.aistudio.wzmoffline.ui.components.OptionChipRow
import com.aistudio.wzmoffline.ui.components.SectionHeader
import com.aistudio.wzmoffline.ui.components.StepperSettingRow
import com.aistudio.wzmoffline.ui.components.SubtleDivider
import com.aistudio.wzmoffline.ui.components.TagPill
import com.aistudio.wzmoffline.ui.components.ToggleSettingRow
import com.aistudio.wzmoffline.ui.state.AppUiState
import com.aistudio.wzmoffline.ui.theme.AmberAccent
import com.aistudio.wzmoffline.ui.theme.BgCharcoal
import com.aistudio.wzmoffline.ui.theme.DangerRed
import com.aistudio.wzmoffline.ui.theme.OnAmber
import com.aistudio.wzmoffline.ui.theme.RuleSolid
import com.aistudio.wzmoffline.ui.theme.StatusGreen
import com.aistudio.wzmoffline.ui.theme.SurfaceRaised
import com.aistudio.wzmoffline.ui.theme.TextPrimary
import com.aistudio.wzmoffline.ui.theme.TextSub

@Composable
fun MatchScreen(
    state: AppUiState,
    onSelectMap: (String) -> Unit,
    onSelectMode: (String) -> Unit,
    onSelectDifficulty: (Int) -> Unit,
    onSelectClass: (Int) -> Unit,
    onRandomLoadout: (Boolean) -> Unit,
    onThirdPerson: (Boolean) -> Unit,
    onEnemiesChange: (Int) -> Unit,
    onFriendsChange: (Int) -> Unit,
    onPlayAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zh = state.isZh
    val m = state.match
    val inMatch = state.sessionPhase == SessionPhase.IN_MATCH

    val mapIdx = GameSpecs.maps.indexOfFirst { it.key == m.mapKey }.coerceAtLeast(0)
    val modeIdx = GameSpecs.modes.indexOfFirst { it.key == m.modeKey }.coerceAtLeast(0)

    LazyColumn(
        modifier = modifier.fillMaxSize().background(BgCharcoal),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                // Tactical map preview hero card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceRaised,
                    border = BorderStroke(1.dp, RuleSolid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(168.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_map_radar),
                            contentDescription = stringResource(R.string.cd_map_preview),
                            contentScale = ContentScale.Crop,
                            alpha = 0.55f,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(BgCharcoal.copy(alpha = 0.25f), BgCharcoal.copy(alpha = 0.92f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.fillMaxSize().padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TagPill(
                                    text = if (inMatch) L10n.t(zh, "IN MATCH", "对局中") else L10n.t(zh, "LOBBY READY", "大厅就绪"),
                                    color = if (inMatch) StatusGreen else AmberAccent
                                )
                                Text(
                                    text = "${m.friends + 1}v${m.enemies}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = AmberAccent
                                )
                            }
                            Column {
                                Text(
                                    text = GameSpecs.mapLabel(m.mapKey, zh).uppercase(),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${GameSpecs.modeLabel(m.modeKey, zh)} · ${if (zh) GameSpecs.difficulties[m.difficulty].second else GameSpecs.difficulties[m.difficulty].first}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSub
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onPlayAction,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (inMatch) DangerRed else AmberAccent,
                        contentColor = if (inMatch) TextPrimary else OnAmber
                    ),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("match_play_button")
                ) {
                    Icon(
                        imageVector = if (inMatch) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (inMatch) {
                            L10n.t(zh, "Return to Lobby", "返回大厅")
                        } else {
                            L10n.t(zh, "Activate Match Profile", "启用对局配置")
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                SectionHeader(title = L10n.t(zh, "Map & mode", "地图与模式"))
                CardGroup {
                    OptionChipRow(
                        label = L10n.t(zh, "Map", "地图"),
                        description = L10n.t(zh, "Kill Confirmed is locked to Nuketown.", "确认击杀模式仅支持核弹小镇。"),
                        options = GameSpecs.maps.map { if (zh) it.labelZh else it.labelEn },
                        selectedIndex = mapIdx,
                        onSelect = { onSelectMap(GameSpecs.maps[it].key) },
                        testTagPrefix = "match_map"
                    )
                    SubtleDivider()
                    OptionChipRow(
                        label = L10n.t(zh, "Game mode", "模式"),
                        options = GameSpecs.modes.map { if (zh) it.labelZh else it.labelEn },
                        selectedIndex = modeIdx,
                        onSelect = { onSelectMode(GameSpecs.modes[it].key) },
                        testTagPrefix = "match_mode"
                    )
                }

                SectionHeader(title = L10n.t(zh, "Bots & teams", "人机与人数"))
                CardGroup {
                    OptionChipRow(
                        label = L10n.t(zh, "Bot difficulty", "人机难度"),
                        options = GameSpecs.difficulties.map { if (zh) it.second else it.first },
                        selectedIndex = m.difficulty,
                        onSelect = onSelectDifficulty,
                        testTagPrefix = "match_diff"
                    )
                    SubtleDivider()
                    StepperSettingRow(
                        label = L10n.t(zh, "Enemy bots", "敌方人机"),
                        value = m.enemies,
                        min = 0,
                        max = 11,
                        onValueChange = onEnemiesChange,
                        testTagPrefix = "match_enemies"
                    )
                    SubtleDivider()
                    StepperSettingRow(
                        label = L10n.t(zh, "Friendly bots", "友方人机"),
                        value = m.friends,
                        min = 0,
                        max = 11,
                        onValueChange = onFriendsChange,
                        testTagPrefix = "match_friends"
                    )
                }

                SectionHeader(title = L10n.t(zh, "Loadout & camera", "配装与视角"))
                CardGroup {
                    OptionChipRow(
                        label = L10n.t(zh, "Starting loadout", "初始背包"),
                        options = GameSpecs.classes.map { if (zh) it.second else it.first },
                        selectedIndex = m.classIndex,
                        onSelect = onSelectClass,
                        testTagPrefix = "match_class"
                    )
                    SubtleDivider()
                    ToggleSettingRow(
                        label = L10n.t(zh, "Random loadout", "随机配装"),
                        description = L10n.t(zh, "Assigns a random weapon kit each match.", "每局随机分配武器组合。"),
                        checked = m.randomLoadout,
                        onCheckedChange = onRandomLoadout,
                        testTag = "match_random_toggle"
                    )
                    SubtleDivider()
                    ToggleSettingRow(
                        label = L10n.t(zh, "Third-person view", "第三人称视角"),
                        description = L10n.t(zh, "Experimental shoulder camera profile.", "第三人称越肩视角预设。"),
                        checked = m.thirdPerson,
                        onCheckedChange = onThirdPerson,
                        testTag = "match_3p_toggle"
                    )
                }
            }
        }
    }
}
