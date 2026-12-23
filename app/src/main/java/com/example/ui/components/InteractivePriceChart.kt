package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.analytics.EnrichedPricePoint
import com.example.domain.analytics.MovingAverageWindow
import com.example.domain.analytics.PriceAnalyticsEngine
import com.example.domain.jalali.PersianDigits
import com.example.domain.jalali.SolarHijri
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.BlueGlow
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.GridLineColor
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Interactive historical price line chart rendered in strict LTR time order (oldest -> newest)
 * with smooth blue price curve, emerald dashed moving average overlay, Solar Hijri X-axis labels,
 * auto-scaled Y-axis ticks, and touch tap/drag scrubbing callout tooltip.
 */
@Composable
fun InteractivePriceChart(
    series: List<EnrichedPricePoint>,
    unit: String,
    maWindow: MovingAverageWindow,
    selectedIndex: Int?,
    usePersianDigits: Boolean,
    onPointSelected: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isEnglish = strings.language == AppLanguage.ENGLISH
    if (series.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NavyDeepest.copy(alpha = 0.45f))
                .border(1.dp, GridLineColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ShowChart,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = strings.chartEmptyTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = strings.chartEmptySubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary
                )
            }
        }
        return
    }

    val allValues = buildList {
        series.forEach { pt ->
            add(pt.record.value)
            if (maWindow != MovingAverageWindow.OFF && pt.movingAverage != null) {
                add(pt.movingAverage)
            }
        }
    }
    val rawMin = allValues.minOrNull() ?: 0.0
    val rawMax = allValues.maxOrNull() ?: 1.0
    val span = (rawMax - rawMin).let { if (it <= 1e-9) maxOf(abs(rawMax) * 0.2, 1.0) else it }
    val yMin = (rawMin - span * 0.18).let { if (rawMin >= 0 && it < 0) 0.0 else it }
    val yMax = rawMax + span * 0.18
    val ySpan = (yMax - yMin).coerceAtLeast(1e-6)

    val yTicks = List(5) { idx -> yMax - (ySpan * idx / 4.0) }
    val activeIdx = (selectedIndex ?: series.lastIndex).coerceIn(0, series.lastIndex)
    val activePoint = series[activeIdx]

    // Strict LTR time axis inside chart so history progresses naturally left-to-right
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier = modifier.fillMaxWidth()) {
            // Legend row matching reference mockup
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Blue solid price legend
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Canvas(modifier = Modifier.width(24.dp).height(10.dp)) {
                        drawLine(
                            color = BlueBright,
                            start = Offset(0f, size.height / 2f),
                            end = Offset(size.width, size.height / 2f),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = BlueBright,
                            radius = 4.dp.toPx(),
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                    }
                    Text(
                        text = strings.legendPrice,
                        color = TextPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (maWindow != MovingAverageWindow.OFF) {
                    Spacer(Modifier.width(18.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Canvas(modifier = Modifier.width(24.dp).height(10.dp)) {
                            drawLine(
                                color = EmeraldPositive,
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        }
                        Text(
                            text = strings.movingAverageLabel(strings.maWindowLabel(maWindow)),
                            color = EmeraldPositive,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Main Chart Plot Area (rotated unit label + Y ticks + Canvas)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rotated unit label with swapped measurement constraints so text never clips or wraps
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.chartPriceUnit(unit),
                        color = TextSecondary,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(
                                    constraints.copy(
                                        minWidth = 0,
                                        maxWidth = constraints.maxHeight,
                                        minHeight = 0,
                                        maxHeight = constraints.maxWidth
                                    )
                                )
                                layout(placeable.height, placeable.width) {
                                    placeable.place(
                                        x = (placeable.height - placeable.width) / 2,
                                        y = (placeable.width - placeable.height) / 2
                                    )
                                }
                            }
                            .graphicsLayer {
                                rotationZ = -90f
                            }
                    )
                }

                // Y-axis tick values
                Column(
                    modifier = Modifier
                        .width(42.dp)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yTicks.forEach { tick ->
                        Text(
                            text = PersianDigits.formatAxisValue(tick, usePersianDigits),
                            color = TextSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(Modifier.width(6.dp))

                // Interactive Plot Canvas + floating tooltip
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    val density = LocalDensity.current
                    val widthPx = with(density) { maxWidth.toPx() }
                    val heightPx = with(density) { maxHeight.toPx() }
                    val padTopPx = with(density) { 12.dp.toPx() }
                    val padBottomPx = with(density) { 12.dp.toPx() }
                    val padHPx = with(density) { 10.dp.toPx() }
                    val usableW = (widthPx - padHPx * 2).coerceAtLeast(1f)
                    val usableH = (heightPx - padTopPx - padBottomPx).coerceAtLeast(1f)

                    fun xForIndex(i: Int): Float {
                        return if (series.size <= 1) padHPx + usableW / 2f
                        else padHPx + (usableW * i / (series.size - 1).toFloat())
                    }

                    fun yForValue(v: Double): Float {
                        val norm = ((v - yMin) / ySpan).toFloat().coerceIn(0f, 1f)
                        return padTopPx + usableH * (1f - norm)
                    }

                    fun selectNearest(tapX: Float) {
                        if (series.isEmpty()) return
                        var best = 0
                        var bestDist = Float.MAX_VALUE
                        for (i in series.indices) {
                            val d = abs(xForIndex(i) - tapX)
                            if (d < bestDist) {
                                bestDist = d
                                best = i
                            }
                        }
                        onPointSelected(best)
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(series) {
                                detectTapGestures { offset -> selectNearest(offset.x) }
                            }
                            .pointerInput(series) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    selectNearest(change.position.x)
                                }
                            }
                    ) {
                        // Horizontal gridlines
                        for (i in 0..4) {
                            val y = padTopPx + usableH * (i / 4f)
                            drawLine(
                                color = GridLineColor.copy(alpha = 0.72f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        // Vertical gridlines aligned with data points (up to 6 evenly spaced)
                        val vSteps = minOf(series.size, 6).coerceAtLeast(2)
                        for (i in 0 until vSteps) {
                            val idx = if (series.size <= 1) 0 else (i * (series.size - 1)) / (vSteps - 1)
                            val x = xForIndex(idx)
                            drawLine(
                                color = GridLineColor.copy(alpha = 0.55f),
                                start = Offset(x, padTopPx),
                                end = Offset(x, size.height - padBottomPx),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Moving average dashed green path
                        if (maWindow != MovingAverageWindow.OFF && series.size >= 2) {
                            val maPath = Path()
                            var started = false
                            series.forEachIndexed { idx, pt ->
                                val ma = pt.movingAverage ?: return@forEachIndexed
                                val x = xForIndex(idx)
                                val y = yForValue(ma)
                                if (!started) {
                                    maPath.moveTo(x, y)
                                    started = true
                                } else {
                                    val prevPt = series[idx - 1].movingAverage ?: ma
                                    val prevX = xForIndex(idx - 1)
                                    val prevY = yForValue(prevPt)
                                    val cx = (prevX + x) / 2f
                                    maPath.cubicTo(cx, prevY, cx, y, x, y)
                                }
                            }
                            if (started) {
                                drawPath(
                                    path = maPath,
                                    color = EmeraldPositive,
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                                    )
                                )
                            }
                        }

                        // Price actual line & subtle area fill
                        val pricePath = Path()
                        val fillPath = Path()
                        series.forEachIndexed { idx, pt ->
                            val x = xForIndex(idx)
                            val y = yForValue(pt.record.value)
                            if (idx == 0) {
                                pricePath.moveTo(x, y)
                                fillPath.moveTo(x, size.height - padBottomPx)
                                fillPath.lineTo(x, y)
                            } else {
                                val prevX = xForIndex(idx - 1)
                                val prevY = yForValue(series[idx - 1].record.value)
                                val cx = (prevX + x) / 2f
                                pricePath.cubicTo(cx, prevY, cx, y, x, y)
                                fillPath.cubicTo(cx, prevY, cx, y, x, y)
                            }
                            if (idx == series.lastIndex) {
                                fillPath.lineTo(x, size.height - padBottomPx)
                                fillPath.close()
                            }
                        }

                        if (series.size >= 2) {
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        BlueBright.copy(alpha = 0.24f),
                                        BlueBright.copy(alpha = 0.02f)
                                    ),
                                    startY = padTopPx,
                                    endY = size.height - padBottomPx
                                )
                            )
                            drawPath(
                                path = pricePath,
                                color = BlueBright,
                                style = Stroke(
                                    width = 2.8.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        // Selected crosshair line
                        val activeX = xForIndex(activeIdx)
                        val activeY = yForValue(activePoint.record.value)
                        drawLine(
                            color = BlueGlow.copy(alpha = 0.5f),
                            start = Offset(activeX, padTopPx),
                            end = Offset(activeX, size.height - padBottomPx),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )

                        // Data point markers
                        series.forEachIndexed { idx, pt ->
                            val x = xForIndex(idx)
                            val y = yForValue(pt.record.value)
                            if (idx == activeIdx) {
                                drawCircle(
                                    color = BlueGlow.copy(alpha = 0.30f),
                                    radius = 12.dp.toPx(),
                                    center = Offset(x, y)
                                )
                                drawCircle(
                                    color = Color(0xFF7BE7FF),
                                    radius = 6.dp.toPx(),
                                    center = Offset(x, y)
                                )
                                drawCircle(
                                    color = TextPrimary,
                                    radius = 2.5.dp.toPx(),
                                    center = Offset(x, y)
                                )
                            } else {
                                drawCircle(
                                    color = BlueBright,
                                    radius = 4.2.dp.toPx(),
                                    center = Offset(x, y)
                                )
                            }
                        }
                    }

                    // Floating Callout Tooltip anchored cleanly above/near active point
                    val tooltipWidthDp = 88.dp
                    val tooltipHeightDp = 46.dp
                    val tooltipWPx = with(density) { tooltipWidthDp.toPx() }
                    val tooltipHPx = with(density) { tooltipHeightDp.toPx() }
                    val rawAnchorX = xForIndex(activeIdx) - tooltipWPx / 2f
                    val clampedX = rawAnchorX.coerceIn(0f, (widthPx - tooltipWPx).coerceAtLeast(0f))
                    val rawAnchorY = yForValue(activePoint.record.value) - tooltipHPx - with(density) { 14.dp.toPx() }
                    val clampedY = if (rawAnchorY < 0f) {
                        (yForValue(activePoint.record.value) + with(density) { 14.dp.toPx() })
                            .coerceAtMost((heightPx - tooltipHPx).coerceAtLeast(0f))
                    } else {
                        rawAnchorY
                    }

                    val parsedDate = SolarHijri.parseIsoKey(activePoint.record.jalaliDateKey)
                    val dateLabel = parsedDate?.formatDayMonth(usePersianDigits, isEnglish)
                        ?: activePoint.record.jalaliDateKey

                    Column(
                        modifier = Modifier
                            .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
                            .width(tooltipWidthDp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0xE80A1830))
                            .border(1.dp, BlueBright.copy(alpha = 0.7f), RoundedCornerShape(11.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = PersianDigits.formatPrice(activePoint.record.value, usePersianDigits),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = dateLabel,
                            color = TextSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // X-axis Solar Hijri date labels
            val labelIndices = if (series.size <= 6) {
                series.indices.toList()
            } else {
                List(6) { i -> (i * (series.lastIndex)) / 5 }.distinct()
            }
            val showDay = series.size <= 6 && series.mapNotNull {
                SolarHijri.parseIsoKey(it.record.jalaliDateKey)?.month
            }.distinct().size < series.size

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 66.dp, top = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                labelIndices.forEach { idx ->
                    val lbl = PriceAnalyticsEngine.formatAxisDateLabel(
                        series[idx].record.jalaliDateKey,
                        showDay = showDay,
                        usePersianDigits = usePersianDigits,
                        isEnglish = isEnglish
                    )
                    Text(
                        text = lbl,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Multi-asset normalized (% return from period start) comparison chart for the Analytics screen.
 */
@Composable
fun ComparisonLineChart(
    seriesList: List<Triple<String, Color, List<Double>>>,
    usePersianDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val nonEmpty = seriesList.filter { it.third.size >= 2 }
    if (nonEmpty.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NavyDeepest.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.comparisonEmptyHint,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        return
    }

    val allVals = nonEmpty.flatMap { it.third }
    val minV = minOf(allVals.minOrNull() ?: -5.0, 0.0)
    val maxV = maxOf(allVals.maxOrNull() ?: 5.0, 1.0)
    val span = (maxV - minV).coerceAtLeast(1.0)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(modifier = modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .padding(vertical = 6.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padH = 12.dp.toPx()
                    val padV = 12.dp.toPx()
                    val uw = (size.width - padH * 2).coerceAtLeast(1f)
                    val uh = (size.height - padV * 2).coerceAtLeast(1f)

                    // Grid lines
                    for (i in 0..3) {
                        val y = padV + uh * (i / 3f)
                        drawLine(
                            color = GridLineColor.copy(alpha = 0.6f),
                            start = Offset(padH, y),
                            end = Offset(size.width - padH, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Zero baseline dashed
                    val zeroNorm = ((0.0 - minV) / span).toFloat().coerceIn(0f, 1f)
                    val zeroY = padV + uh * (1f - zeroNorm)
                    drawLine(
                        color = TextTertiary.copy(alpha = 0.6f),
                        start = Offset(padH, zeroY),
                        end = Offset(size.width - padH, zeroY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )

                    nonEmpty.forEach { (_, color, values) ->
                        val path = Path()
                        values.forEachIndexed { idx, v ->
                            val x = padH + uw * (idx.toFloat() / (values.size - 1).coerceAtLeast(1))
                            val yNorm = ((v - minV) / span).toFloat().coerceIn(0f, 1f)
                            val y = padV + uh * (1f - yNorm)
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                nonEmpty.take(4).forEach { (name, color, vals) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                        Text(
                            text = "$name (${PersianDigits.formatPercent(vals.last(), usePersianDigits)})",
                            color = TextSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
