package com.aistudio.wzmoffline.ui.components

import android.view.Choreographer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aistudio.wzmoffline.R
import com.aistudio.wzmoffline.ui.theme.AmberAccent
import com.aistudio.wzmoffline.ui.theme.AmberTint
import com.aistudio.wzmoffline.ui.theme.ChipTrack
import com.aistudio.wzmoffline.ui.theme.OnAmber
import com.aistudio.wzmoffline.ui.theme.RuleSolid
import com.aistudio.wzmoffline.ui.theme.SurfaceRaised
import com.aistudio.wzmoffline.ui.theme.TextMuted
import com.aistudio.wzmoffline.ui.theme.TextPrimary
import com.aistudio.wzmoffline.ui.theme.TextSub
import kotlin.math.roundToInt

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = AmberAccent,
        modifier = modifier.padding(top = 18.dp, bottom = 8.dp, start = 2.dp)
    )
}

@Composable
fun CardGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceRaised,
        border = BorderStroke(1.dp, RuleSolid),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), content = content)
    }
}

@Composable
fun SubtleDivider() {
    HorizontalDivider(thickness = 1.dp, color = RuleSolid)
}

@Composable
fun ToggleSettingRow(
    label: String,
    description: String = "",
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    badge: String? = null,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 12.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                if (!badge.isNullOrEmpty()) TagPill(badge, AmberAccent)
            }
            if (description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnAmber,
                checkedTrackColor = AmberAccent,
                uncheckedThumbColor = TextSub,
                uncheckedTrackColor = ChipTrack,
                uncheckedBorderColor = RuleSolid
            )
        )
    }
}

@Composable
fun OptionChipRow(
    label: String,
    description: String = "",
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    badge: String? = null,
    testTagPrefix: String = ""
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            if (!badge.isNullOrEmpty()) TagPill(badge, AmberAccent)
        }
        if (description.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEachIndexed { idx, opt ->
                WzmChip(
                    label = opt,
                    selected = idx == selectedIndex,
                    onClick = { onSelect(idx) },
                    testTag = if (testTagPrefix.isNotEmpty()) "${testTagPrefix}_$idx" else ""
                )
            }
        }
    }
}

@Composable
fun StepperSettingRow(
    label: String,
    description: String = "",
    value: Int,
    min: Int,
    max: Int,
    step: Int = 1,
    formatValue: (Int) -> String = { it.toString() },
    onValueChange: (Int) -> Unit,
    badge: String? = null,
    testTagPrefix: String = ""
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                if (!badge.isNullOrEmpty()) TagPill(badge, AmberAccent)
            }
            if (description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ChipTrack,
            border = BorderStroke(1.dp, RuleSolid)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { if (value - step >= min) onValueChange(value - step) },
                    enabled = value > min,
                    modifier = if (testTagPrefix.isNotEmpty()) Modifier.testTag("${testTagPrefix}_dec") else Modifier
                ) {
                    Icon(
                        Icons.Filled.Remove,
                        contentDescription = "Decrease",
                        tint = if (value > min) TextPrimary else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = formatValue(value),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = AmberAccent,
                    modifier = Modifier.widthIn(min = 38.dp).padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = { if (value + step <= max) onValueChange(value + step) },
                    enabled = value < max,
                    modifier = if (testTagPrefix.isNotEmpty()) Modifier.testTag("${testTagPrefix}_inc") else Modifier
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "Increase",
                        tint = if (value < max) TextPrimary else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WzmChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) AmberTint else ChipTrack,
        border = BorderStroke(1.dp, if (selected) AmberAccent else RuleSolid),
        modifier = modifier
            .height(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) AmberAccent else TextSub,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LevelBadge(lv: Int) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = AmberTint,
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f))
    ) {
        Text(
            text = "LV.$lv",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = AmberAccent,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

@Composable
fun TagPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun FpsOverlayChip(modifier: Modifier = Modifier) {
    var fps by remember { mutableIntStateOf(60) }

    DisposableEffect(Unit) {
        val choreographer = Choreographer.getInstance()
        var frames = 0
        var lastNs = 0L
        val cb = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (lastNs == 0L) lastNs = frameTimeNanos
                frames++
                val elapsed = frameTimeNanos - lastNs
                if (elapsed >= 500_000_000L) {
                    fps = ((frames * 1_000_000_000L) / elapsed).toInt().coerceIn(1, 240)
                    frames = 0
                    lastNs = frameTimeNanos
                }
                choreographer.postFrameCallback(this)
            }
        }
        choreographer.postFrameCallback(cb)
        onDispose { choreographer.removeFrameCallback(cb) }
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SurfaceRaised.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Text(
            text = "$fps FPS",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = AmberAccent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun FloatingBallOverlay(
    alphaFraction: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = SurfaceRaised.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, AmberAccent),
        shadowElevation = 6.dp,
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .alpha(alphaFraction.coerceIn(0.2f, 1f))
            .size(52.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .testTag("floating_quick_ball")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.SportsEsports,
                contentDescription = stringResource(R.string.cd_quick_ball),
                tint = AmberAccent,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
