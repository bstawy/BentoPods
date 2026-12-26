package eu.darken.capod.main.ui.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.coroutine.DispatcherProvider
import eu.darken.capod.common.hasApiLevel
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.main.ui.settings.CarefoldBackButton
import eu.darken.capod.main.ui.settings.CarefoldGradientBackground
import eu.darken.capod.main.ui.settings.CarefoldHugeTitle
import eu.darken.capod.main.ui.settings.CarefoldPillChip
import eu.darken.capod.main.ui.settings.carefoldIsDark
import eu.darken.capod.common.uix.ViewModel4
import javax.inject.Inject

@HiltViewModel
class WidgetsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
) : ViewModel4(dispatcherProvider)

@Composable
fun WidgetsScreenHost(vm: WidgetsViewModel = hiltViewModel()) {
    NavigationEventHandler(vm)

    val context = LocalContext.current
    var placedCount by remember { mutableStateOf(placedWidgetCount(context)) }
    var pinFailed by remember { mutableStateOf(false) }

    // Returning from the launcher's pin flow (or manual placement) refreshes the count.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        placedCount = placedWidgetCount(context)
    }

    val pinSupported = remember(context) {
        hasApiLevel(Build.VERSION_CODES.O) &&
            AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported
    }

    WidgetsScreen(
        placedCount = placedCount,
        pinSupported = pinSupported && !pinFailed,
        onNavigateUp = { vm.navUp() },
        onAddBatteryWidget = {
            pinFailed = !requestPinBatteryWidget(context)
        },
    )
}

private fun placedWidgetCount(context: Context): Int {
    val manager = AppWidgetManager.getInstance(context)
    val battery = manager.getAppWidgetIds(ComponentName(context, WidgetProvider::class.java)).size
    val anc = manager.getAppWidgetIds(ComponentName(context, AncWidgetProvider::class.java)).size
    return battery + anc
}

private fun requestPinBatteryWidget(context: Context): Boolean {
    if (!hasApiLevel(Build.VERSION_CODES.O)) return false
    return try {
        AppWidgetManager.getInstance(context).requestPinAppWidget(
            ComponentName(context, WidgetProvider::class.java),
            null,
            null,
        )
    } catch (_: Exception) {
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetsScreen(
    placedCount: Int,
    pinSupported: Boolean,
    onNavigateUp: () -> Unit,
    onAddBatteryWidget: () -> Unit,
) {
    CarefoldGradientBackground {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
                title = {
                    CarefoldHugeTitle(text = stringResource(R.string.widgets_screen_title))
                },
                navigationIcon = {
                    CarefoldBackButton(onClick = onNavigateUp)
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            // Carefold hero: grouped card with the illustration trio.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(Carefold.CardRadius))
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.device_airpods_gen4anc_left),
                                contentDescription = null,
                                modifier = Modifier.size(72.dp),
                            )
                            Image(
                                painter = painterResource(R.drawable.device_airpods_gen4anc_case),
                                contentDescription = null,
                                modifier = Modifier.size(84.dp),
                            )
                            Image(
                                painter = painterResource(R.drawable.device_airpods_gen4anc_right),
                                contentDescription = null,
                                modifier = Modifier.size(72.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.widgets_screen_subtitle),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CarefoldPillChip(
                        text = if (placedCount > 0) {
                            pluralStringResource(
                                R.plurals.widgets_screen_placed_count,
                                placedCount,
                                placedCount,
                            )
                        } else {
                            stringResource(R.string.widgets_screen_placed_none)
                        },
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onAddBatteryWidget,
                        enabled = pinSupported,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Carefold.Teal,
                            contentColor = Color.White,
                            disabledContainerColor = Carefold.Ink.copy(alpha = 0.35f),
                            disabledContentColor = Carefold.Lime.copy(alpha = 0.7f),
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.widgets_screen_add_battery_action),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    if (!pinSupported) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.widgets_screen_add_unsupported),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Manual placement instructions: white bento card.
            Surface(
                color = if (carefoldIsDark()) Carefold.DarkCard else Color.White,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(Carefold.CardRadius),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.widgets_screen_instructions_title).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 2.dp),
                    )
                InstructionRow(
                    number = 1,
                    text = stringResource(R.string.widgets_screen_instructions_step1),
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                InstructionRow(
                    number = 2,
                    text = stringResource(R.string.widgets_screen_instructions_step2),
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                InstructionRow(
                    number = 3,
                    text = stringResource(R.string.widgets_screen_instructions_step3),
                )
                Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Text(
                text = stringResource(R.string.widgets_screen_configure_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 12.dp),
            )
        }
    }
    }
}

@Composable
private fun InstructionRow(number: Int, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(Carefold.Lime),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Carefold.Ink,
            )
        }
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
    }
}

@Preview2
@Composable
private fun WidgetsScreenPreview() = PreviewWrapper {
    WidgetsScreen(
        placedCount = 2,
        pinSupported = true,
        onNavigateUp = {},
        onAddBatteryWidget = {},
    )
}

@Preview2
@Composable
private fun WidgetsScreenUnsupportedPreview() = PreviewWrapper {
    WidgetsScreen(
        placedCount = 0,
        pinSupported = false,
        onNavigateUp = {},
        onAddBatteryWidget = {},
    )
}
