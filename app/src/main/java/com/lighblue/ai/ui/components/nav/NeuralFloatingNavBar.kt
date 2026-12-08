package com.lighblue.ai.ui.components.nav

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lighblue.ai.R
import com.lighblue.ai.ui.theme.NeuralMotion
import com.lighblue.ai.ui.theme.NeuralPalette
import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.BubbleChat
import me.rerere.hugeicons.stroke.ImageToVideo
import me.rerere.hugeicons.stroke.ServerStack01
import me.rerere.hugeicons.stroke.Setting07

/**
 * The four top-level Neural destinations. Deeper screens stay outside this bar,
 * which keeps the floating pill meaningful instead of showing it everywhere.
 */
enum class NeuralTab(
    val labelRes: Int,
    val icon: ImageVector,
) {
    Chat(R.string.neural_nav_chat, HugeIcons.BubbleChat),
    Imagine(R.string.neural_nav_imagine, HugeIcons.ImageToVideo),
    Provider(R.string.neural_nav_provider, HugeIcons.ServerStack01),
    Settings(R.string.neural_nav_settings, HugeIcons.Setting07),
}

/**
 * Floating neural navigation pill.
 *
 * Selection is driven by spring specs instead of tweens: the indicator blooms
 * with a soft overshoot and the icon lifts slightly, so a tap feels physical
 * rather than a flat Material cross-fade. The container stays a large organic
 * radius with a thin electric border, the opposite of hard-corner surfaces.
 */
@Composable
fun NeuralFloatingNavBar(
    selected: NeuralTab?,
    onSelect: (NeuralTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 16.dp,
        border = BorderStroke(1.dp, NeuralPalette.ElectricBlue.copy(alpha = 0.18f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NeuralTab.entries.forEach { tab ->
                NeuralNavItem(
                    tab = tab,
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NeuralNavItem(
    tab: NeuralTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val selection by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = NeuralMotion.settle(),
        label = "neural_nav_selection",
    )
    val lift by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = NeuralMotion.snappy(),
        label = "neural_nav_lift",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = NeuralMotion.press(),
        label = "neural_nav_press",
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) { this.selected = selected }
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Blooming selection pill: the shape grows from the icon outward.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = selection
                        scaleX = 0.72f + 0.28f * selection
                        scaleY = 0.72f + 0.28f * selection
                    }
                    .background(
                        color = NeuralPalette.ElectricBlue.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                    ),
            )
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = lerp(
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    NeuralPalette.ElectricBlue,
                    selection,
                ),
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = 1f + 0.08f * lift
                        scaleY = 1f + 0.08f * lift
                        translationY = -1.5.dp.toPx() * lift
                    },
            )
        }
        Text(
            text = stringResource(tab.labelRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = lerp(
                MaterialTheme.colorScheme.onSurfaceVariant,
                NeuralPalette.ElectricBlue,
                selection,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.graphicsLayer {
                alpha = 0.68f + 0.32f * selection
            },
        )
    }
}