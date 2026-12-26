package eu.darken.capod.main.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Book
import androidx.compose.material.icons.automirrored.twotone.MenuBook
import androidx.compose.material.icons.twotone.DevicesOther
import androidx.compose.material.icons.twotone.Favorite
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material.icons.twotone.SupportAgent
import androidx.compose.material.icons.twotone.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.BuildConfigWrap
import eu.darken.capod.common.PrivacyPolicy
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.darken.capod.common.error.ErrorEventHandler
import eu.darken.capod.common.navigation.Nav
import eu.darken.capod.common.navigation.NavigationEventHandler
import eu.darken.capod.common.settings.SettingsBaseItem
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.common.upgrade.ui.settingsUpgradeStatusTitle

@Composable
fun SettingsScreenHost(vm: SettingsViewModel = hiltViewModel()) {
    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    val state by vm.state.collectAsStateWithLifecycle(initialValue = null)
    state?.let {
        SettingsScreen(
            state = it,
            onNavigateUp = { vm.navUp() },
            onGeneralSettings = { vm.navTo(Nav.Settings.General) },
            onDeviceManager = { vm.navTo(Nav.Main.DeviceManager) },
            onUpgradeStatus = { vm.navTo(Nav.Main.Upgrade(manage = true)) },
            onSupport = { vm.navTo(Nav.Settings.Support) },
            onWiki = { vm.openUrl("https://github.com/bstawy/BentoPods#readme") },
            onChangelog = { vm.openUrl("https://github.com/bstawy/BentoPods/releases") },
            onHelpTranslate = { vm.openUrl("https://crowdin.com/project/capod") },
            onAcknowledgements = { vm.navTo(Nav.Settings.Acknowledgements) },
            onPrivacyPolicy = { vm.openUrl(PrivacyPolicy.URL) },
            onSponsor = { url -> vm.openUrl(url) },
        )
    }
}

@Composable
fun SettingsScreen(
    state: SettingsViewModel.State,
    onNavigateUp: () -> Unit,
    onGeneralSettings: () -> Unit,
    onDeviceManager: () -> Unit,
    onUpgradeStatus: () -> Unit,
    onSupport: () -> Unit,
    onWiki: () -> Unit,
    onChangelog: () -> Unit,
    onHelpTranslate: () -> Unit,
    onAcknowledgements: () -> Unit,
    onPrivacyPolicy: () -> Unit,
    onSponsor: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    CarefoldGradientBackground {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
                title = {
                    CarefoldHugeTitle(text = stringResource(R.string.settings_label))
                },
                navigationIcon = {
                    CarefoldBackButton(onClick = onNavigateUp)
                },
                actions = {
                    val sponsorUrl = state.sponsorUrl
                    if (state.isPro && sponsorUrl != null) {
                        CarefoldCircleButton(
                            onClick = { onSponsor(sponsorUrl) },
                            icon = Icons.TwoTone.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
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
                CarefoldSection {
                    SettingsBaseItem(
                        title = stringResource(R.string.settings_general_label),
                        subtitle = stringResource(R.string.settings_general_description),
                        icon = Icons.TwoTone.Settings,
                        onClick = onGeneralSettings,
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = stringResource(R.string.settings_devices_label),
                        subtitle = stringResource(R.string.settings_devices_description),
                        icon = Icons.TwoTone.DevicesOther,
                        onClick = onDeviceManager,
                    )
                }
            }
            item {
                // Always visible: owners need a way to check their Pro/supporter status, and
                // non-owners get another path to the upgrade screen. settingsUpgradeStatusTitle()
                // has a separate implementation per flavor source set, reading the same resource
                // its own upgrade screen titles itself with — so this banner can't drift from it.
                // The subtitle resource is flavor-overridden (foss vs gplay values) directly.
                // Carefold: periwinkle bento banner with a lime pill (mockups v4, Settings).
                Surface(
                    color = if (carefoldIsDark()) Carefold.DarkPeriwinkle else Carefold.Periwinkle,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(Carefold.CardRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(Carefold.CardRadius))
                        .clickable(role = Role.Button, onClick = onUpgradeStatus),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settingsUpgradeStatusTitle(),
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                text = stringResource(R.string.settings_upgrade_status_description),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        CarefoldPillChip(
                            text = stringResource(R.string.upgrade_badge_label),
                            containerColor = Carefold.Lime,
                            contentColor = Carefold.Ink,
                        )
                    }
                }
            }
            item {
                CarefoldSection(title = stringResource(R.string.settings_category_other_label)) {
                    SettingsBaseItem(
                        title = stringResource(R.string.settings_support_label),
                        subtitle = stringResource(R.string.settings_support_description),
                        icon = Icons.TwoTone.SupportAgent,
                        onClick = onSupport,
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = stringResource(R.string.settings_wiki_label),
                        subtitle = stringResource(R.string.settings_wiki_description),
                        icon = Icons.AutoMirrored.TwoTone.MenuBook,
                        onClick = onWiki,
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = stringResource(R.string.changelog_label),
                        subtitle = BuildConfigWrap.VERSION_DESCRIPTION,
                        iconPainter = painterResource(R.drawable.ic_changelog_onsurface),
                        onClick = onChangelog,
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = stringResource(R.string.help_translate_label),
                        subtitle = stringResource(R.string.help_translate_description),
                        icon = Icons.TwoTone.Translate,
                        onClick = onHelpTranslate,
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = stringResource(R.string.settings_acknowledgements_label),
                        subtitle = stringResource(R.string.general_thank_you_label),
                        icon = Icons.TwoTone.Favorite,
                        onClick = onAcknowledgements,
                    )
                    SettingsRowDivider()
                    SettingsBaseItem(
                        title = stringResource(R.string.settings_privacy_policy_label),
                        subtitle = stringResource(R.string.settings_privacy_policy_desc),
                        icon = Icons.TwoTone.Book,
                        onClick = onPrivacyPolicy,
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
    }
}

@Composable
private fun SettingsRowDivider() {
    // Hairline inset to the row text (16dp padding + 32dp icon tile + 16dp gap).
    HorizontalDivider(
        modifier = Modifier.padding(start = 64.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Preview2
@Composable
private fun SettingsScreenPreview() = PreviewWrapper {
    SettingsScreen(
        state = SettingsViewModel.State(isPro = true, sponsorUrl = "https://example.com"),
        onNavigateUp = {},
        onGeneralSettings = {},
        onDeviceManager = {},
        onUpgradeStatus = {},
        onSupport = {},
        onWiki = {},
        onChangelog = {},
        onHelpTranslate = {},
        onAcknowledgements = {},
        onPrivacyPolicy = {},
        onSponsor = {},
    )
}
