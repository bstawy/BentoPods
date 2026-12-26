package eu.darken.capod.main.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.darken.capod.common.compose.BentoIcons
import eu.darken.capod.common.theming.Carefold

/**
 * Carefold (mockups v4) building blocks for the settings area: pale gradient
 * background, uniform-radius bento cards, white pill chips, circular buttons
 * and huge titles. Dark variants follow the active color scheme, so a forced
 * dark theme gets the dark gradient even when the system is light.
 */
@Composable
internal fun carefoldIsDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
internal fun carefoldBackgroundBrush(): Brush =
    if (carefoldIsDark()) Carefold.DarkBackgroundGradient else Carefold.BackgroundGradient

@Composable
internal fun CarefoldGradientBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(carefoldBackgroundBrush()),
    ) {
        content()
    }
}

/** White (light) / dark-card bento section with the uniform Carefold radius. */
@Composable
internal fun CarefoldSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = if (carefoldIsDark()) Carefold.DarkCard else Color.White,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(Carefold.CardRadius),
        modifier = modifier.padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Column {
            if (title != null) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 2.dp),
                )
            }
            content()
        }
    }
}

@Composable
internal fun CarefoldHugeTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = 40.sp,
            lineHeight = 42.sp,
            letterSpacing = (-0.8).sp,
        ),
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Circular white button used for back / header actions. */
@Composable
internal fun CarefoldCircleButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .padding(horizontal = 4.dp)
            .size(44.dp)
            .clip(CircleShape)
            .background(if (carefoldIsDark()) Carefold.DarkCard else Color.White),
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, tint = tint)
    }
}

@Composable
internal fun CarefoldBackButton(onClick: () -> Unit) {
    CarefoldCircleButton(
        onClick = onClick,
        icon = BentoIcons.ChevronLeft,
        contentDescription = null,
    )
}

/** White pill chip (lime variant for accents on colored cards). */
@Composable
internal fun CarefoldPillChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    contentColor: Color = Carefold.Ink,
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = CircleShape,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}
