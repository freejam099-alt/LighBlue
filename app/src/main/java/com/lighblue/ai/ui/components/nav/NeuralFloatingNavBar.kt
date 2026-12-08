package com.lighblue.ai.ui.components.nav

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
 * Floating neural navigation pill, icons only.
 *
 * The bar is a full capsule (50% radius) so it never reads as a boxy toolbar,
 * and each destination is a round bloom that grows from the icon outward. With
 * no text underneath the pill stays short and lets the conversation breathe.
 * Labels survive as accessibility descriptions only.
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
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, NeuralPalette.ElectricBlue.copy(alpha = 0.14f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = NeuralMotion.press(),
        label = "neural_nav_press",
    )

    Box(
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(percent = 50))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) { this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        // Blooming selection pill: the shape grows from the icon outward.
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 36.dp)
                .graphicsLayer {
                    alpha = selection
                    scaleX = 0.72f + 0.28f * selection
                    scaleY = 0.72f + 0.28f * selection
                }
                .background(
                    color = NeuralPalette.ElectricBlue.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(percent = 50),
                ),
        )
        Icon(
            imageVector = tab.icon,
            contentDescription = stringResource(tab.labelRes),
            tint = lerp(
                MaterialTheme.colorScheme.onSurfaceVariant,
                NeuralPalette.ElectricBlue,
                selection,
            ),
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = 1f + 0.07f * lift
                    scaleY = 1f + 0.07f * lift
                    translationY = -1.5.dp.toPx() * lift
                },
        )
    }
}