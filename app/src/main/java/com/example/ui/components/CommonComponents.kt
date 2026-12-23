package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AssetCategory
import com.example.domain.jalali.PersianDigits
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.BlueDeep
import com.example.ui.theme.BlueGlow
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.EmeraldBadgeBg
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.NavInactive
import com.example.ui.theme.NavyCardBottom
import com.example.ui.theme.NavyCardTop
import com.example.ui.theme.NavyNavBar
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.RedBadgeBg
import com.example.ui.theme.RedNegative
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.AppTab

/**
 * Reusable elevated dark-navy gradient card with subtle blue border.
 */
@Composable
fun PriceTrackCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = CardBorder,
    topColor: Color = NavyCardTop,
    bottomColor: Color = NavyCardBottom,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.dp, borderColor.copy(alpha = 0.65f), shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Custom PriceTrack ascending bar + sweeping trend arrow emblem.
 */
@Composable
fun PriceTrackLogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barWidth = w * 0.19f
        val barRadius = CornerRadius(barWidth * 0.45f, barWidth * 0.45f)

        val barGrad = Brush.verticalGradient(
            colors = listOf(Color(0xFF00E5FF), EmeraldPositive, Color(0xFF0C8C78))
        )

        // Bar 1 (left)
        drawRoundRect(
            brush = barGrad,
            topLeft = Offset(w * 0.10f, h * 0.56f),
            size = Size(barWidth, h * 0.34f),
            cornerRadius = barRadius
        )
        // Bar 2 (center)
        drawRoundRect(
            brush = barGrad,
            topLeft = Offset(w * 0.39f, h * 0.36f),
            size = Size(barWidth, h * 0.54f),
            cornerRadius = barRadius
        )
        // Bar 3 (right)
        drawRoundRect(
            brush = barGrad,
            topLeft = Offset(w * 0.68f, h * 0.16f),
            size = Size(barWidth, h * 0.74f),
            cornerRadius = barRadius
        )

        // Crisp sweeping upward trend arrow
        val arrowPath = Path().apply {
            moveTo(w * 0.04f, h * 0.58f)
            cubicTo(w * 0.32f, h * 0.50f, w * 0.60f, h * 0.28f, w * 0.85f, h * 0.07f)
        }
        drawPath(
            path = arrowPath,
            color = TextPrimary,
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
        )
        // Arrow head
        val head = Path().apply {
            moveTo(w * 0.70f, h * 0.05f)
            lineTo(w * 0.94f, h * 0.04f)
            lineTo(w * 0.90f, h * 0.28f)
            close()
        }
        drawPath(path = head, color = TextPrimary)
    }
}

/**
 * Unified top brand header:
 * - Persian (RTL): بهاسنج + ثبت کن، بسنج، تحلیل کن.
 * - English (LTR): ValueTrack + Track. Measure. Understand.
 * Shares the exact same logo emblem, dual-tone palette, and typography hierarchy.
 */
@Composable
fun PriceTrackHeader(
    hasUnreadAlerts: Boolean,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isEnglish = strings.language == AppLanguage.ENGLISH

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Notification Bell
        Box(contentAlignment = Alignment.Center) {
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.testTag("notifications_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = strings.cdNotifications,
                    tint = TextPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            if (hasUnreadAlerts) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = 10.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(RedNegative)
                )
            }
        }

        // Unified Center Brand Lockup (English ValueTrack / Persian بهاسنج)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PriceTrackLogoMark(modifier = Modifier.size(34.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Bold)) {
                            append(strings.wordmarkFirst)
                        }
                        withStyle(SpanStyle(color = EmeraldPositive, fontWeight = FontWeight.Bold)) {
                            append(strings.wordmarkSecond)
                        }
                    },
                    fontFamily = if (isEnglish) InterFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                    fontSize = if (isEnglish) 22.sp else 23.sp,
                    letterSpacing = if (isEnglish) (-0.5).sp else 0.sp,
                    maxLines = 1
                )
            }
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                fontSize = 11.5.sp,
                maxLines = 1
            )
        }

        // Profile Button
        IconButton(
            onClick = onProfileClick,
            modifier = Modifier.testTag("profile_button")
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF284D84), Color(0xFF18315A)))
                    )
                    .border(1.dp, CardBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = strings.cdProfile,
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * Category icon lookup.
 */
fun categoryIcon(category: AssetCategory): ImageVector = when (category) {
    AssetCategory.REAL_ESTATE -> Icons.Rounded.Home
    AssetCategory.CAR -> Icons.Rounded.DirectionsCar
    AssetCategory.GOLD -> Icons.Rounded.Layers
    AssetCategory.CURRENCY -> Icons.Rounded.AttachMoney
    AssetCategory.INDICATOR -> Icons.Rounded.BarChart
    AssetCategory.OTHER -> Icons.Outlined.AddCircleOutline
}

/**
 * Category accent tint for inactive icons.
 */
fun categoryIconTint(category: AssetCategory): Color = when (category) {
    AssetCategory.REAL_ESTATE -> BlueBright
    AssetCategory.CAR -> Color(0xFFB5CCE8)
    AssetCategory.GOLD -> GoldAccent
    AssetCategory.CURRENCY -> Color(0xFFDCE6F4)
    AssetCategory.INDICATOR -> Color(0xFFC5D5EA)
    AssetCategory.OTHER -> Color(0xFFD5E1F0)
}

/**
 * Thumbnail artwork displayed in the Analytics Hero Card.
 */
@Composable
fun CategoryThumbnail(
    category: AssetCategory,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val thumbRes = category.thumbnailRes
    if (thumbRes != null) {
        val strings = LocalAppStrings.current
        Image(
            painter = painterResource(id = thumbRes),
            contentDescription = strings.categoryTitle(category),
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(shape)
                .border(1.dp, CardBorder.copy(alpha = 0.8f), shape)
        )
    } else {
        // Custom vector/Canvas artwork for Indicators and Other
        Box(
            modifier = modifier
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        if (category == AssetCategory.INDICATOR) {
                            listOf(Color(0xFF0E2A52), Color(0xFF0A3A47))
                        } else {
                            listOf(Color(0xFF1A2848), Color(0xFF0F1F3B))
                        }
                    )
                )
                .border(1.dp, CardBorder, shape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val w = size.width
                val h = size.height
                if (category == AssetCategory.INDICATOR) {
                    val heights = listOf(0.32f, 0.55f, 0.44f, 0.78f, 0.92f)
                    val bw = w / 7.5f
                    heights.forEachIndexed { idx, frac ->
                        val x = idx * (w / 5f) + bw * 0.25f
                        val bh = h * frac
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(EmeraldPositive, BluePrimary)
                            ),
                            topLeft = Offset(x, h - bh),
                            size = Size(bw, bh),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                    val line = Path().apply {
                        moveTo(0f, h * 0.72f)
                        lineTo(w * 0.28f, h * 0.46f)
                        lineTo(w * 0.55f, h * 0.54f)
                        lineTo(w, h * 0.08f)
                    }
                    drawPath(
                        line,
                        color = GoldAccent,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                } else {
                    drawCircle(
                        color = BlueBright.copy(alpha = 0.2f),
                        radius = minOf(w, h) * 0.46f
                    )
                    drawCircle(
                        color = EmeraldPositive.copy(alpha = 0.65f),
                        radius = minOf(w, h) * 0.34f,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                    drawLine(
                        color = TextPrimary,
                        start = Offset(w * 0.5f, h * 0.28f),
                        end = Offset(w * 0.5f, h * 0.72f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = TextPrimary,
                        start = Offset(w * 0.30f, h * 0.5f),
                        end = Offset(w * 0.70f, h * 0.5f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

/**
 * Signed percentage pill badge (▲ +۱۸.۵٪ or ▼ -۱.۱٪) with explicit LTR sign isolation.
 */
@Composable
fun PercentageBadge(
    percentChange: Double?,
    usePersianDigits: Boolean,
    large: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (percentChange == null) {
        Text(
            text = "—",
            color = TextTertiary,
            style = if (large) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
            modifier = modifier
        )
        return
    }
    val isPositive = percentChange >= 0.0
    val fg = if (isPositive) EmeraldPositive else RedNegative
    val bg = if (isPositive) EmeraldBadgeBg else RedBadgeBg
    val arrow = if (isPositive) "▲" else "▼"
    val formatted = PersianDigits.formatPercent(percentChange, usePersianDigits)

    if (large) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = arrow, color = fg, fontSize = 13.sp)
                Text(
                    text = formatted,
                    color = fg,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    } else {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(text = arrow, color = fg, fontSize = 9.sp)
                Text(
                    text = formatted,
                    color = fg,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Compact statistical KPI card (4 across inside dashboard).
 */
@Composable
fun StatMetricCard(
    icon: ImageVector,
    iconTint: Color,
    valueText: String,
    label: String,
    unitSubtitle: String,
    topColor: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.dp, iconTint.copy(alpha = 0.28f), shape)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = valueText,
            color = TextPrimary,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            color = TextPrimary.copy(alpha = 0.88f),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "($unitSubtitle)",
            color = TextTertiary,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Prominent glowing blue primary CTA button («ثبت قیمت جدید +»).
 */
@Composable
fun PrimaryGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(elevation = 10.dp, shape = shape, ambientColor = BlueGlow, spotColor = BluePrimary)
            .clip(shape)
            .background(
                Brush.horizontalGradient(listOf(BluePrimary, BlueBright, Color(0xFF1A7DF5)))
            )
            .border(1.dp, Color(0xFF69C5FF).copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = text,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * 5-item Bottom Navigation Bar with visually prominent center Add Price button:
 * 1. داشبورد  2. تحلیل  3. ثبت قیمت (prominent)  4. تاریخچه  5. تنظیمات
 */
@Composable
fun PriceTrackBottomBar(
    activeTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    onAddPriceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = NavyNavBar,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CardBorderSubtle)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavItem(
                    label = strings.navDashboard,
                    icon = if (activeTab == AppTab.DASHBOARD) Icons.Rounded.Home else Icons.Outlined.Home,
                    selected = activeTab == AppTab.DASHBOARD,
                    onClick = { onTabSelected(AppTab.DASHBOARD) },
                    modifier = Modifier.weight(1f).testTag("nav_dashboard")
                )
                BottomNavItem(
                    label = strings.navAnalytics,
                    icon = if (activeTab == AppTab.ANALYTICS) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
                    selected = activeTab == AppTab.ANALYTICS,
                    onClick = { onTabSelected(AppTab.ANALYTICS) },
                    modifier = Modifier.weight(1f).testTag("nav_analytics")
                )

                // Prominent center Add Price action
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .height(64.dp)
                        .clickable(onClick = onAddPriceClick)
                        .testTag("nav_add_price"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(8.dp, CircleShape, ambientColor = BlueGlow, spotColor = BluePrimary)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(BlueBright, BlueDeep))
                                )
                                .border(1.5.dp, Color(0xFF7FD0FF).copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = strings.navAddPrice,
                                tint = TextPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = strings.navAddPrice,
                            color = BlueBright,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                BottomNavItem(
                    label = strings.navHistory,
                    icon = if (activeTab == AppTab.HISTORY) Icons.Rounded.History else Icons.Outlined.History,
                    selected = activeTab == AppTab.HISTORY,
                    onClick = { onTabSelected(AppTab.HISTORY) },
                    modifier = Modifier.weight(1f).testTag("nav_history")
                )
                BottomNavItem(
                    label = strings.navSettings,
                    icon = if (activeTab == AppTab.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings,
                    selected = activeTab == AppTab.SETTINGS,
                    onClick = { onTabSelected(AppTab.SETTINGS) },
                    modifier = Modifier.weight(1f).testTag("nav_settings")
                )
            }
        }
    }
}

/**
 * Minimal, responsive branded launch splash screen shared identically across بهاسنج and ValueTrack.
 */
@Composable
fun BrandSplashOverlay(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val isEnglish = strings.language == AppLanguage.ENGLISH
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF050C1B), Color(0xFF081630), Color(0xFF050C1B))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF08152B))
                    .border(1.dp, CardBorder.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                PriceTrackLogoMark(modifier = Modifier.fillMaxSize())
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Bold)) {
                        append(strings.wordmarkFirst)
                    }
                    withStyle(SpanStyle(color = EmeraldPositive, fontWeight = FontWeight.Bold)) {
                        append(strings.wordmarkSecond)
                    }
                },
                fontFamily = if (isEnglish) InterFontFamily else MaterialTheme.typography.displaySmall.fontFamily,
                fontSize = 32.sp,
                letterSpacing = if (isEnglish) (-0.6).sp else 0.sp
            )
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) BlueBright else NavInactive,
        animationSpec = spring(),
        label = "navItemColor"
    )
    Box(
        modifier = modifier
            .height(64.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .width(34.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(BlueBright)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(23.dp)
            )
            Text(
                text = label,
                color = contentColor,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

/**
 * Compact filter chip with guaranteed 48.dp touch target height via wrapper semantics.
 */
@Composable
fun DarkFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = BluePrimary
) {
    val bg = if (selected) accentColor.copy(alpha = 0.24f) else NavyRowSurface
    val border = if (selected) accentColor else CardBorderSubtle
    val fg = if (selected) TextPrimary else TextSecondary

    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
                .border(1.dp, border, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = fg,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
