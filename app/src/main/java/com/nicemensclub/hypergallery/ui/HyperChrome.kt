package com.nicemensclub.hypergallery.ui

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nicemensclub.hypergallery.R
import com.nicemensclub.hypergallery.data.MediaImage
import com.nicemensclub.hypergallery.data.isGif
import com.nicemensclub.hypergallery.data.isRaw
import com.nicemensclub.hypergallery.data.isScreenshot

/**
 * Centralized motion tokens for HyperGallery.
 * All durations and curves are defined here to keep every transition cohesive and interruptible.
 */
object HyperMotion {
    val EmphasizedEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val StandardEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    // Micro interactions: icon crossfade, selection checkbox/border, chip states (120-200 ms)
    const val DurationMicro = 160

    // Surface & component transitions: bars, sheets, tabs, filter bar (200-300 ms)
    const val DurationSurface = 240
    const val DurationSurfaceExit = 180

    // Container transform: thumbnail <-> fullscreen photo/video (280-380 ms, no overshoot)
    const val DurationContainerOpen = 320
    const val DurationContainerClose = 290
    const val DurationContainerFallbackClose = 220

    // High-damping / critically damped spring for interruptible physics without bounce
    fun <T> settledSpring() = spring<T>(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessMediumLow,
    )

    fun <T> microSpring() = spring<T>(
        dampingRatio = 0.90f,
        stiffness = Spring.StiffnessMedium,
    )

    fun isSystemAnimationDisabled(context: Context): Boolean = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }.getOrDefault(false)

    fun drillTransition(isForward: Boolean): ContentTransform {
        val enterOffset: (Int) -> Int = { width -> if (isForward) width / 8 else -width / 12 }
        val exitOffset: (Int) -> Int = { width -> if (isForward) -width / 12 else width / 8 }
        return (
            fadeIn(tween(DurationSurface, easing = EmphasizedEasing)) +
                slideInHorizontally(
                    animationSpec = tween(DurationSurface, easing = EmphasizedEasing),
                    initialOffsetX = enterOffset,
                ) +
                scaleIn(
                    animationSpec = tween(DurationSurface, easing = EmphasizedEasing),
                    initialScale = if (isForward) 0.98f else 0.99f,
                )
            ) togetherWith (
            fadeOut(tween(DurationSurfaceExit, easing = EmphasizedEasing)) +
                slideOutHorizontally(
                    animationSpec = tween(DurationSurfaceExit, easing = EmphasizedEasing),
                    targetOffsetX = exitOffset,
                ) +
                scaleOut(
                    animationSpec = tween(DurationSurfaceExit, easing = EmphasizedEasing),
                    targetScale = if (isForward) 0.99f else 0.98f,
                )
            )
    }

    fun gentleCrossfade(): ContentTransform = (
        fadeIn(tween(DurationMicro + 20, easing = EmphasizedEasing)) +
            scaleIn(tween(DurationSurface, easing = EmphasizedEasing), initialScale = 0.99f)
        ) togetherWith (
        fadeOut(tween(DurationMicro - 20, easing = EmphasizedEasing))
        )
}

/**
 * Tracks on-screen window bounds of currently visible media thumbnails so PhotoViewer
 * can expand from and shrink back to the exact grid item coordinates.
 */
@Stable
class ThumbnailBoundsRegistry {
    private val boundsMap = HashMap<Long, Rect>()

    fun update(mediaId: Long, rect: Rect) {
        if (rect.width > 1f && rect.height > 1f) {
            boundsMap[mediaId] = rect
        }
    }

    fun remove(mediaId: Long) {
        boundsMap.remove(mediaId)
    }

    fun get(mediaId: Long): Rect? = boundsMap[mediaId]
}

enum class TimelineQuickFilter {
    ALL,
    PHOTOS,
    VIDEOS,
    SCREENSHOTS,
    LARGE,
    RAW,
    GIF;

    fun matches(item: MediaImage): Boolean = when (this) {
        ALL -> true
        PHOTOS -> !item.isVideo
        VIDEOS -> item.isVideo
        SCREENSHOTS -> item.isScreenshot
        LARGE -> item.sizeBytes >= 10L * 1024L * 1024L
        RAW -> item.isRaw
        GIF -> item.isGif
    }

    fun labelRes(): Int = when (this) {
        ALL -> R.string.filter_all
        PHOTOS -> R.string.filter_photos
        VIDEOS -> R.string.filter_videos
        SCREENSHOTS -> R.string.filter_screenshots
        LARGE -> R.string.filter_large
        RAW -> R.string.filter_raw
        GIF -> R.string.filter_gif
    }
}

@Composable
fun TimelineFilterBar(
    selected: TimelineQuickFilter,
    availableFilters: List<TimelineQuickFilter>,
    activeCount: Int,
    onSelect: (TimelineQuickFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(availableFilters, key = { it.name }) { filter ->
            val isSelected = filter == selected
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                animationSpec = tween(HyperMotion.DurationMicro, easing = HyperMotion.EmphasizedEasing),
                label = "filter_bg",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(HyperMotion.DurationMicro, easing = HyperMotion.EmphasizedEasing),
                label = "filter_fg",
            )
            Surface(
                onClick = { onSelect(filter) },
                shape = RoundedCornerShape(10.dp),
                color = containerColor,
                border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier
                    .animateContentSize(animationSpec = HyperMotion.microSpring()),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(filter.labelRes()),
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                    )
                    AnimatedVisibility(
                        visible = isSelected && filter != TimelineQuickFilter.ALL,
                        enter = fadeIn(tween(HyperMotion.DurationMicro)) +
                            expandHorizontally(tween(HyperMotion.DurationMicro + 20, easing = HyperMotion.EmphasizedEasing)),
                        exit = fadeOut(tween(120)) +
                            shrinkHorizontally(tween(HyperMotion.DurationMicro, easing = HyperMotion.EmphasizedEasing)),
                    ) {
                        Text(
                            text = activeCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HyperFloatingBottomBar(
    labels: List<String>,
    outlinedIcons: List<ImageVector>,
    filledIcons: List<ImageVector>,
    selectedIndex: Int,
    isAmoled: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barColor = if (isAmoled) {
        Color.Black.copy(alpha = 0.92f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = barColor,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 6.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.45f else 0.7f),
            ),
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        ) {
            HyperBottomBarItemsRow(
                labels = labels,
                outlinedIcons = outlinedIcons,
                filledIcons = filledIcons,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(horizontal = 6.dp),
            )
        }
    }
}

@Composable
fun HyperDockedBottomBar(
    labels: List<String>,
    outlinedIcons: List<ImageVector>,
    filledIcons: List<ImageVector>,
    selectedIndex: Int,
    isAmoled: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.surfaceContainerLow
    Surface(
        color = barColor,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.35f else 0.65f),
            )
            HyperBottomBarItemsRow(
                labels = labels,
                outlinedIcons = outlinedIcons,
                filledIcons = filledIcons,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun HyperBottomBarItemsRow(
    labels: List<String>,
    outlinedIcons: List<ImageVector>,
    filledIcons: List<ImageVector>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val pillColor by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                animationSpec = tween(HyperMotion.DurationMicro, easing = HyperMotion.EmphasizedEasing),
                label = "nav_pill",
            )
            val iconTint by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(HyperMotion.DurationMicro, easing = HyperMotion.EmphasizedEasing),
                label = "nav_icon",
            )
            val labelColor by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(HyperMotion.DurationMicro, easing = HyperMotion.EmphasizedEasing),
                label = "nav_label",
            )
            val pillHorizontalPadding by animateDpAsState(
                targetValue = if (selected) 16.dp else 10.dp,
                animationSpec = tween(HyperMotion.DurationMicro + 20, easing = HyperMotion.EmphasizedEasing),
                label = "nav_pill_pad",
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelect(index) },
                    )
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(pillColor)
                        .padding(horizontal = pillHorizontalPadding, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Crossfade(
                        targetState = selected,
                        animationSpec = tween(HyperMotion.DurationMicro, easing = HyperMotion.EmphasizedEasing),
                        label = "nav_icon_fill_transition",
                    ) { isSelected ->
                        Icon(
                            imageVector = if (isSelected) filledIcons[index] else outlinedIcons[index],
                            contentDescription = label,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun HyperScrollToTopButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(HyperMotion.DurationMicro, easing = HyperMotion.EmphasizedEasing)) +
            scaleIn(tween(HyperMotion.DurationSurface, easing = HyperMotion.EmphasizedEasing), initialScale = 0.85f),
        exit = fadeOut(tween(HyperMotion.DurationMicro - 20)) +
            scaleOut(tween(HyperMotion.DurationMicro), targetScale = 0.85f),
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
            shadowElevation = 4.dp,
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.action_scroll_to_top),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
fun HyperViewerMetaBadge(media: MediaImage, modifier: Modifier = Modifier) {
    val ext = remember(media.name, media.mimeType) {
        val fromName = media.name.substringAfterLast('.', "").uppercase()
        when {
            fromName.isNotBlank() && fromName.length <= 5 -> fromName
            media.isVideo -> "VIDEO"
            else -> "IMG"
        }
    }
    val metric = remember(media.width, media.height, media.isVideo) {
        if (media.width > 0 && media.height > 0) {
            if (media.isVideo) {
                "${minOf(media.width, media.height)}p"
            } else {
                val mp = (media.width.toLong() * media.height.toLong()) / 1_000_000.0
                if (mp >= 1.0) "%.1f MP".format(mp) else "${media.width}×${media.height}"
            }
        } else {
            ""
        }
    }
    val text = if (metric.isNotBlank()) "$ext · $metric" else ext
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
        modifier = modifier.animateContentSize(animationSpec = tween(HyperMotion.DurationMicro)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1,
        )
    }
}
