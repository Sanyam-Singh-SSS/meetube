package com.newtube.mobile.compose.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Pure Material 3 Expressive design tokens for MeeTube.
 *
 * Designed for low-end smoothness: zero real-time blurs, crisp tonal surface hierarchy,
 * expressive rounded geometry, and spring-based motion specs.
 */
object MeeTubeTokens {
    // Spacing scale
    val SpaceXxs = 4.dp
    val SpaceXs = 8.dp
    val SpaceSm = 12.dp
    val SpaceMd = 16.dp
    val SpaceLg = 20.dp
    val SpaceXl = 24.dp
    val SpaceXxl = 32.dp

    // Expressive corner radii
    val RadiusXs = 8.dp
    val RadiusSm = 12.dp
    val RadiusMd = 18.dp
    val RadiusLg = 24.dp
    val RadiusXl = 28.dp
    val RadiusPill = 999.dp

    // Component dimensions
    val TopBarHeight = 64.dp
    val BottomBarHeight = 72.dp
    val MiniPlayerHeight = 64.dp
    val ThumbnailCorner = 16.dp
    val CompactThumbnailWidth = 148.dp
    val CompactThumbnailHeight = 84.dp
    val AvatarSm = 28.dp
    val AvatarMd = 38.dp
    val AvatarLg = 72.dp
    val SegmentedCardOuter = 24.dp
    val SegmentedCardInner = 6.dp
    val SegmentedCardGap = 2.dp

    // Expressive spring specs (snappy yet organic, lightweight on CPU/GPU)
    val FastSpatial: SpringSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = 650f,
    )
    val DefaultSpatial: SpringSpec<Float> = spring(
        dampingRatio = 0.78f,
        stiffness = 380f,
    )
    val SlowSpatial: SpringSpec<Float> = spring(
        dampingRatio = 0.82f,
        stiffness = 220f,
    )
    val FastEffects: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 1400f,
    )
    val DefaultEffects: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 700f,
    )
    val SpatialIntOffset: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.8f,
        stiffness = 380f,
    )

    // Material 3 Expressive Shapes
    val ExpressiveShapes = Shapes(
        extraSmall = RoundedCornerShape(RadiusXs),
        small = RoundedCornerShape(RadiusSm),
        medium = RoundedCornerShape(RadiusMd),
        large = RoundedCornerShape(RadiusLg),
        extraLarge = RoundedCornerShape(RadiusXl),
    )

    /** Returns the corner shape for a row inside a segmented M3E settings/list group. */
    fun segmentedShape(index: Int, count: Int): RoundedCornerShape {
        if (count <= 1) return RoundedCornerShape(SegmentedCardOuter)
        return when (index) {
            0 -> RoundedCornerShape(
                topStart = SegmentedCardOuter,
                topEnd = SegmentedCardOuter,
                bottomStart = SegmentedCardInner,
                bottomEnd = SegmentedCardInner,
            )
            count - 1 -> RoundedCornerShape(
                topStart = SegmentedCardInner,
                topEnd = SegmentedCardInner,
                bottomStart = SegmentedCardOuter,
                bottomEnd = SegmentedCardOuter,
            )
            else -> RoundedCornerShape(SegmentedCardInner)
        }
    }
}
