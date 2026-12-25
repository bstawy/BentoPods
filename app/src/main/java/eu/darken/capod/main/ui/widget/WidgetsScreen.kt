package eu.darken.capod.main.ui.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import eu.darken.capod.R
import eu.darken.capod.common.compose.BentoIcons
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.coroutine.DispatcherProvider
import eu.darken.capod.common.hasApiLevel
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.common.settings.SettingsSection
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                title = {
                    Text(
                        text = stringResource(R.string.widgets_screen_title),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = BentoIcons.ChevronLeft,
                            contentDescription = stringResource(R.string.general_navigate_up_action),
                        )
                    }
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
            // Hero: illustration trio on a soft panel, like Home/popup.
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(horizontal = 24.dp, vertical = 20.dp),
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
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (placedCount > 0) {
                            pluralStringResource(
                                R.plurals.widgets_screen_placed_count,
                                placedCount,
                                placedCount,
                            )
                        } else {
                            stringResource(R.string.widgets_screen_placed_none)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onAddBatteryWidget,
                        enabled = pinSupported,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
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

            // Manual placement instructions
            SettingsSection(
                modifier = Modifier.fillMaxWidth(),
                title = stringResource(R.string.widgets_screen_instructions_title),
            ) {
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

@Composable
private fun InstructionRow(number: Int, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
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
