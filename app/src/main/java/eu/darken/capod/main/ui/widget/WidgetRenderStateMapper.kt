package eu.darken.capod.main.ui.widget

import android.content.Context
import androidx.annotation.ColorInt
import androidx.appcompat.view.ContextThemeWrapper
import eu.darken.capod.R
import eu.darken.capod.monitor.core.PodDevice
import eu.darken.capod.monitor.core.battery.BatteryEstimate
import eu.darken.capod.monitor.core.battery.displayMinutes
import eu.darken.capod.pods.core.apple.PodModel
import eu.darken.capod.pods.core.apple.ble.formatBatteryDurationShort
import eu.darken.capod.pods.core.apple.ble.getBatteryDrawable

object WidgetRenderStateMapper {

    fun map(
        context: Context,
        device: PodDevice?,
        theme: WidgetTheme,
        isPro: Boolean,
        hasConfiguredProfile: Boolean,
        profileLabel: String?,
        layout: BatteryLayout = BatteryLayout.NARROW,
        estimate: BatteryEstimate? = null,
    ): WidgetRenderState {
        val bgColor = resolvedBgColor(context, theme)
        val textColor = resolvedTextColor(context, theme)
        val iconColor = resolvedIconColor(context, theme)

        return when {
            !isPro -> WidgetRenderState.Message(
                theme = theme,
                resolvedBgColor = bgColor,
                resolvedTextColor = textColor,
                resolvedIconColor = iconColor,
                layout = layout,
                primaryText = context.getString(R.string.upgrade_capod_label),
                secondaryText = context.getString(R.string.upgrade_capod_description),
            )

            device != null && device.hasDualPods -> WidgetRenderState.DualPod(
                theme = theme,
                resolvedBgColor = bgColor,
                resolvedTextColor = textColor,
                resolvedIconColor = iconColor,
                layout = layout,
                deviceLabel = profileLabel ?: device.getLabel(context),
                leftIcon = device.leftPodIcon,
                leftPercent = device.batteryLeft,
                leftCharging = device.isLeftPodCharging == true,
                leftInEar = device.isLeftInEar == true,
                leftEstimate = estimate?.left.estimateText(context, device.isLeftPodCharging == true),
                rightIcon = device.rightPodIcon,
                rightPercent = device.batteryRight,
                rightCharging = device.isRightPodCharging == true,
                rightInEar = device.isRightInEar == true,
                rightEstimate = estimate?.right.estimateText(context, device.isRightPodCharging == true),
                caseIcon = device.caseIcon,
                casePercent = device.batteryCase,
                caseCharging = device.isCaseCharging == true,
            )

            device != null && device.model != PodModel.UNKNOWN -> WidgetRenderState.SinglePod(
                theme = theme,
                resolvedBgColor = bgColor,
                resolvedTextColor = textColor,
                resolvedIconColor = iconColor,
                layout = layout,
                deviceLabel = profileLabel ?: device.getLabel(context),
                headsetIcon = device.iconRes,
                percent = device.batteryHeadset,
                batteryIcon = getBatteryDrawable(device.batteryHeadset),
                charging = device.isHeadsetBeingCharged == true,
                worn = device.isBeingWorn == true,
                estimate = estimate?.headset.estimateText(context, device.isHeadsetBeingCharged == true),
            )

            device != null -> WidgetRenderState.Message(
                theme = theme,
                resolvedBgColor = bgColor,
                resolvedTextColor = textColor,
                resolvedIconColor = iconColor,
                layout = layout,
                primaryText = context.getString(R.string.pods_unknown_label),
            )

            else -> {
                val messageRes = if (hasConfiguredProfile) {
                    R.string.widget_no_data_label
                } else {
                    R.string.overview_nomaindevice_label
                }
                WidgetRenderState.Message(
                    theme = theme,
                    resolvedBgColor = bgColor,
                    resolvedTextColor = textColor,
                    resolvedIconColor = iconColor,
                    layout = layout,
                    primaryText = context.getString(messageRes),
                )
            }
        }
    }

    private fun BatteryEstimate.Pod?.estimateText(context: Context, charging: Boolean): String? =
        this?.displayMinutes(charging)?.let { formatBatteryDurationShort(context, it) }

    // Carefold defaults (mockups v4): the default/Material-You preset renders
    // the pale Carefold background in light mode and the dark Carefold
    // background at night. Glance has no gradient brush, so the widget uses
    // the gradient's top color as a solid; custom/preset colors stored on
    // the widget are always respected.
    private fun isNight(context: Context): Boolean =
        (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES

    @ColorInt
    fun resolvedBgColor(context: Context, theme: WidgetTheme): Int {
        val bgColor = theme.backgroundColor
        return if (bgColor != null) {
            WidgetTheme.applyAlpha(bgColor, theme.backgroundAlpha)
        } else if (isNight(context)) {
            0xFF101A14.toInt() // Carefold.DarkBgTop
        } else {
            0xFFEFF7E4.toInt() // Carefold.BgTop
        }
    }

    @ColorInt
    fun resolvedTextColor(context: Context, theme: WidgetTheme): Int {
        return theme.foregroundColor ?: if (isNight(context)) {
            0xFFF5F5F7.toInt()
        } else {
            0xFF14201A.toInt() // Carefold.Ink
        }
    }

    @ColorInt
    fun resolvedIconColor(context: Context, theme: WidgetTheme): Int {
        return theme.foregroundColor ?: if (isNight(context)) {
            0xFFC8F542.toInt() // Carefold.Lime
        } else {
            0xFF1F7A72.toInt() // Carefold.Teal
        }
    }

    @ColorInt
    fun resolveThemeColor(context: Context, attr: Int): Int {
        val themedContext = ContextThemeWrapper(
            context,
            com.google.android.material.R.style.Theme_Material3_DynamicColors_DayNight,
        )
        val typedArray = themedContext.theme.obtainStyledAttributes(intArrayOf(attr))
        val color = typedArray.getColor(0, android.graphics.Color.BLACK)
        typedArray.recycle()
        return color
    }
}
