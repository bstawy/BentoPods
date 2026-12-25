package eu.darken.capod.main.ui.settings.acks

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import eu.darken.capod.R
import eu.darken.capod.common.compose.BentoIcons
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.error.ErrorEventHandler
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.common.settings.SettingsBaseItem
import eu.darken.capod.common.settings.SettingsSection

@Composable
fun AcknowledgementsScreenHost(vm: AcknowledgementsViewModel = hiltViewModel()) {
    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    AcknowledgementsScreen(
        onNavigateUp = { vm.navUp() },
        onOpenUrl = { url -> vm.openUrl(url) },
    )
}

@Composable
fun AcknowledgementsScreen(
    onNavigateUp: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                title = {
                    // BentoPods: iOS large title (mirrors DeviceSettingsScreen).
                    Text(
                        text = stringResource(R.string.settings_acknowledgements_label),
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
                            contentDescription = null,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
        ) {
            item {
                SettingsSection(title = stringResource(R.string.general_thank_you_label)) {
                    // BentoPods: upstream attribution (GPL-3.0 fork credit).
                    SettingsBaseItem(
                        title = "CAPod by d4rken-org",
                        subtitle = "BentoPods is a fork of CAPod by Matthias Urhahn, licensed under GPL-3.0.",
                        onClick = { onOpenUrl("https://github.com/d4rken-org/capod") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = stringResource(R.string.translators_thanks_title),
                        subtitle = stringResource(R.string.translators_thanks_description),
                        onClick = { onOpenUrl("https://crowdin.com/project/capod/activity-stream") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "Max Patchs",
                        subtitle = "Thanks for the lovely icons.",
                        onClick = { onOpenUrl("https://twitter.com/maxpatchs") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "OpenPods project",
                        subtitle = "Pioneering AirPod support on Android",
                        onClick = { onOpenUrl("https://github.com/adolfintel/OpenPods") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "MagicPods project",
                        subtitle = "Pioneering AirPod support on Windows",
                        onClick = { onOpenUrl("https://github.com/steam3d/MagicPods-Windows") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "LibrePods project",
                        subtitle = "Thanks to Kavish Devar for all the reverse engineering work.",
                        onClick = { onOpenUrl("https://github.com/kavishdevar/librepods") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "FuriousMAC",
                        subtitle = "Research on the continuity protocol",
                        onClick = { onOpenUrl("https://github.com/furiousMAC/continuity") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "apple-wireshark",
                        subtitle = "Thanks to Pablo Aul for the Wireshark dissector catalog of the AAP/AACP protocol.",
                        onClick = { onOpenUrl("https://github.com/pabloaul/apple-wireshark") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "crowdin.com",
                        subtitle = "For supporting translation of open-source projects",
                        onClick = { onOpenUrl("https://crowdin.com/") },
                    )
                }
            }
            item {
                SettingsSection(title = stringResource(R.string.settings_licenses_label)) {
                    SettingsBaseItem(
                        title = "Material Design Icons",
                        subtitle = "materialdesignicons.com (SIL Open Font License 1.1 / Attribution 4.0 International)",
                        onClick = { onOpenUrl("https://github.com/Templarian/MaterialDesign") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "Zwicon Icon Set",
                        subtitle = "Creative Commons Attribution 4.0 International",
                        onClick = { onOpenUrl("https://iconduck.com/sets/zwicon-icon-set") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "MagicPodsCore",
                        subtitle = "Backend service for managing AirPods on Linux. (GPL-3.0)",
                        onClick = { onOpenUrl("https://github.com/steam3d/MagicPodsCore") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "LibrePods",
                        subtitle = "Unlocking AirPods features on non-Apple devices. (GPL-3.0)",
                        onClick = { onOpenUrl("https://github.com/kavishdevar/librepods") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "apple-wireshark",
                        subtitle = "Wireshark dissector plugins for Apple protocols. (GPL-3.0)",
                        onClick = { onOpenUrl("https://github.com/pabloaul/apple-wireshark") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "Kotlin",
                        subtitle = "The Kotlin Programming Language. (APACHE 2.0)",
                        onClick = { onOpenUrl("https://github.com/JetBrains/kotlin") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "Dagger",
                        subtitle = "A fast dependency injector for Android and Java. (APACHE 2.0)",
                        onClick = { onOpenUrl("https://github.com/google/dagger") },
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = "Android",
                        subtitle = "Android Open Source Project (APACHE 2.0)",
                        onClick = { onOpenUrl("https://source.android.com/source/licenses.html") },
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingsRowDivider() {
    // Hairline inset to the row text (rows here have no icon tile).
    HorizontalDivider(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Preview2
@Composable
private fun AcknowledgementsScreenPreview() = PreviewWrapper {
    AcknowledgementsScreen(onNavigateUp = {}, onOpenUrl = {})
}
