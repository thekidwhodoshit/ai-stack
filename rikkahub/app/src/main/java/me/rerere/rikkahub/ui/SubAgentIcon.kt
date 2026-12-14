package me.rerere.rikkahub.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import me.rerere.hugeicons.HugeIcons

/**
 * AIStack's own Sub Agent glyph (apply-compat.sh edit 9): one parent node fanning
 * out to two child nodes - the dispatch shape. Defined as an extension property on
 * HugeIcons (the binding itself is nothing but these), so it drops into
 * CardGroupIcon(HugeIcons.SubAgent, ...) exactly like a library icon. Stroke style
 * matches the hugeicons stroke set: 1.5 round-cap strokes on a 24x24 viewport.
 * Verified before naming: no stroke/SubAgent.kt exists in rikkahub/hugeicons-compose.
 */
val HugeIcons.SubAgent: ImageVector
    get() {
        if (_subAgent != null) {
            return _subAgent!!
        }
        _subAgent = ImageVector.Builder(
            name = "SubAgent",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // parent node
            path(
                fill = null,
                stroke = SolidColor(Color(0xFF141B34)),
                fillAlpha = 1f,
                strokeAlpha = 1f,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(7f, 12f)
                arcTo(2f, 2f, 0f, true, false, 3f, 12f)
                arcTo(2f, 2f, 0f, true, false, 7f, 12f)
                close()
            }

            // connectors to the two children
            path(
                fill = null,
                stroke = SolidColor(Color(0xFF141B34)),
                fillAlpha = 1f,
                strokeAlpha = 1f,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(7f, 12f)
                lineTo(13f, 7f)
                moveTo(7f, 12f)
                lineTo(13f, 17f)
            }

            // child node 1
            path(
                fill = null,
                stroke = SolidColor(Color(0xFF141B34)),
                fillAlpha = 1f,
                strokeAlpha = 1f,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(15f, 4f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 6f)
                verticalLineTo(8f)
                arcTo(2f, 2f, 0f, false, true, 19f, 10f)
                horizontalLineTo(15f)
                arcTo(2f, 2f, 0f, false, true, 13f, 8f)
                verticalLineTo(6f)
                arcTo(2f, 2f, 0f, false, true, 15f, 4f)
                close()
            }

            // child node 2
            path(
                fill = null,
                stroke = SolidColor(Color(0xFF141B34)),
                fillAlpha = 1f,
                strokeAlpha = 1f,
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(15f, 14f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 16f)
                verticalLineTo(18f)
                arcTo(2f, 2f, 0f, false, true, 19f, 20f)
                horizontalLineTo(15f)
                arcTo(2f, 2f, 0f, false, true, 13f, 18f)
                verticalLineTo(16f)
                arcTo(2f, 2f, 0f, false, true, 15f, 14f)
                close()
            }
        }.build()

        return _subAgent!!
    }

private var _subAgent: ImageVector? = null
