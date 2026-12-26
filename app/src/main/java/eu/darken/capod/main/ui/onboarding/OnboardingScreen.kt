package eu.darken.capod.main.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import eu.darken.capod.R
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper

import eu.darken.capod.common.error.ErrorEventHandler
import eu.darken.capod.common.theming.Carefold
import eu.darken.capod.common.navigation.NavigationEventHandler

@Composable
fun OnboardingScreenHost(vm: OnboardingViewModel = hiltViewModel()) {
    ErrorEventHandler(vm)
    NavigationEventHandler(vm)

    OnboardingScreen(
        onPrivacyPolicy = { vm.openPrivacyPolicy() },
        onContinue = { vm.finishOnboarding() },
    )
}

@Composable
fun OnboardingScreen(
    onPrivacyPolicy: () -> Unit,
    onContinue: () -> Unit,
) {
    // Carefold welcome (mockups v4): pale gradient, full-bleed lime-mint hero
    // with the illustration trio, huge headline, dark pill Continue.
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Carefold.DarkBackgroundGradient else Carefold.BackgroundGradient),
    ) {
        Scaffold(containerColor = Color.Transparent) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Lime-mint hero bento card.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Carefold.CardRadius))
                            .background(Carefold.HeroGradient)
                            .padding(horizontal = 24.dp, vertical = 24.dp),
                    ) {
                        Column {
                            Surface(
                                color = Color.White,
                                contentColor = Carefold.Ink,
                                shape = CircleShape,
                            ) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                )
                            }

                            // Actual illustrations, untinted — never Left/Right/Case text.
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.device_airpods_gen4anc_left),
                                    contentDescription = null,
                                    modifier = Modifier.size(84.dp),
                                )
                                Image(
                                    painter = painterResource(R.drawable.device_airpods_gen4anc_case),
                                    contentDescription = null,
                                    modifier = Modifier.size(104.dp),
                                )
                                Image(
                                    painter = painterResource(R.drawable.device_airpods_gen4anc_right),
                                    contentDescription = null,
                                    modifier = Modifier.size(84.dp),
                                )
                            }

                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 46.sp,
                                    lineHeight = 48.sp,
                                    letterSpacing = (-1).sp,
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Carefold.Ink,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        color = if (isDark) Carefold.DarkCard else Color.White,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(Carefold.CardRadius),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            OnboardingFeatureRow(text = stringResource(R.string.onboarding_body1), isDark = isDark)
                            OnboardingDivider()
                            OnboardingFeatureRow(text = stringResource(R.string.onboarding_body2), isDark = isDark)
                            OnboardingDivider()
                            OnboardingFeatureRow(text = stringResource(R.string.onboarding_body3), isDark = isDark)
                            OnboardingDivider()
                            OnboardingFeatureRow(text = stringResource(R.string.onboarding_body4), isDark = isDark)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                Button(
                    onClick = onContinue,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Carefold.Ink,
                        contentColor = Carefold.Lime,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    Text(
                        text = stringResource(R.string.general_continue_action),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = onPrivacyPolicy) {
                    Text(
                        text = stringResource(R.string.settings_privacy_policy_label),
                        color = if (isDark) Carefold.Lime else Carefold.Teal,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun OnboardingFeatureRow(text: String, isDark: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.TwoTone.CheckCircle,
            contentDescription = null,
            tint = if (isDark) Carefold.Lime else Carefold.Teal,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        )
    }
}

@Composable
private fun OnboardingDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 54.dp, end = 20.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Preview2
@Composable
private fun OnboardingScreenPreview() = PreviewWrapper {
    OnboardingScreen(onPrivacyPolicy = {}, onContinue = {})
}
