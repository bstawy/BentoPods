package eu.darken.capod.reaction.ui.popup

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.darken.capod.common.compose.Preview2
import eu.darken.capod.common.compose.PreviewWrapper
import eu.darken.capod.common.compose.preview.MockPodDataProvider
import eu.darken.capod.common.debug.logging.log
import eu.darken.capod.common.debug.logging.logTag
import eu.darken.capod.monitor.core.PodDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Single owner of the card's vertical offset and alpha.
 *
 * The offset is kept as a fraction of [hiddenOffsetPx] (0 = rest, 1 = hidden), so a layout change
 * while hidden or animating moves the hidden position along with the measured size.
 */
@Stable
class PopUpOverlayState(atRest: Boolean = false) {

    private val hiddenFraction = Animatable(if (atRest) 0f else 1f)
    private val alphaAnimatable = Animatable(if (atRest) 1f else 0f)

    /** Measured host height including its bottom padding and insets. */
    var hiddenOffsetPx by mutableFloatStateOf(0f)
        internal set

    val isMeasured: Boolean get() = hiddenOffsetPx > 0f

    val offsetPx: Float get() = hiddenFraction.value * hiddenOffsetPx

    val alpha: Float get() = alphaAnimatable.value

    private var dragStartFraction = 0f
    private var dragFraction = 0f

    /** How far the card was pulled down since [beginDrag], as a fraction of [hiddenOffsetPx]. */
    internal val draggedFraction: Float get() = dragFraction - dragStartFraction

    /** Picks the card up where it is, synchronously, fully opaque even if the enter was still fading it in. */
    internal fun beginDrag(scope: CoroutineScope) {
        dragStartFraction = hiddenFraction.value
        dragFraction = dragStartFraction
        scope.launch(start = CoroutineStart.UNDISPATCHED) { alphaAnimatable.snapTo(1f) }
    }

    /** Moves the card by [deltaPx], positive is down, clamped between rest and hidden. */
    internal fun dragBy(deltaPx: Float, scope: CoroutineScope) {
        if (!isMeasured) return
        val fraction = (dragFraction + deltaPx / hiddenOffsetPx).coerceIn(0f, 1f)
        dragFraction = fraction
        // A snap still waiting for a cancelled animation is superseded by the next one, hence the
        // absolute fraction instead of a relative delta.
        scope.launch(start = CoroutineStart.UNDISPATCHED) { hiddenFraction.snapTo(fraction) }
    }

    internal suspend fun animateToRest() = animateTo(
        fraction = 0f,
        alpha = 1f,
        durationMs = ENTER_DURATION_MS,
        easing = AppleSheetEnterEasing,
    )

    internal suspend fun animateToHidden() = animateTo(
        fraction = 1f,
        alpha = 0f,
        durationMs = EXIT_DURATION_MS,
        easing = AppleSheetExitEasing,
    )

    private suspend fun animateTo(fraction: Float, alpha: Float, durationMs: Int, easing: Easing) {
        coroutineScope {
            launch { hiddenFraction.animateTo(fraction, tween(durationMs, easing = easing)) }
            launch { alphaAnimatable.animateTo(alpha, tween(durationMs, easing = easing)) }
        }
    }

    companion object {
        const val ENTER_DURATION_MS = 380
        const val EXIT_DURATION_MS = 240

        /** Pulling the card down by this fraction of its height dismisses it on release. */
        const val DISMISS_DRAG_FRACTION = 0.3f

        /** A downward fling faster than this dismisses it regardless of the distance. */
        const val DISMISS_VELOCITY_DP_PER_S = 1200f

        /** Signature iOS bottom-sheet deceleration: fast lift, long buttery settle. */
        private val AppleSheetEnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

        /** Crisp iOS dismissal curve. */
        private val AppleSheetExitEasing = CubicBezierEasing(0.32f, 0f, 0.67f, 0f)
    }
}

@Composable
fun rememberPopUpOverlayState(): PopUpOverlayState = remember { PopUpOverlayState() }

@Composable
fun PopUpOverlay(
    device: PodDevice,
    target: PopUpTarget,
    onClose: () -> Unit,
    onExitFinished: (token: Long) -> Unit,
    extraBottomPadding: Dp,
    modifier: Modifier = Modifier,
    state: PopUpOverlayState = rememberPopUpOverlayState(),
) {
    val currentOnExitFinished by rememberUpdatedState(onExitFinished)
    val currentOnClose by rememberUpdatedState(onClose)
    // Drag writes cancel whatever runs on the same Animatable, so they must never touch a running exit.
    val currentTarget by rememberUpdatedState(target)
    val dragScope = rememberCoroutineScope()
    val velocityTracker = remember { VelocityTracker() }
    val dismissVelocityPx = with(LocalDensity.current) { PopUpOverlayState.DISMISS_VELOCITY_DP_PER_S * density }
    // Entering needs the measured height, otherwise the slide would start from the rest position.
    val ready = !target.visible || state.isMeasured

    LaunchedEffect(target, ready) {
        if (!ready) return@LaunchedEffect
        if (target.visible) {
            state.animateToRest()
        } else {
            state.animateToHidden()
            currentOnExitFinished(target.token)
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { state.hiddenOffsetPx = it.height.toFloat() }
            // Before the graphicsLayer, so drag deltas aren't measured in the translated card's space.
            .pointerInput(Unit) {
                // Initial pass: sees the down, every move (incl. pre-slop) and the up before the drag detector does.
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        event.changes.firstOrNull()?.let { velocityTracker.addPointerInputChange(it) }
                    }
                }
            }
            .pointerInput(Unit) {
                var dragging = false
                detectVerticalDragGestures(
                    onDragStart = {
                        if (currentTarget.visible && state.isMeasured) {
                            dragging = true
                            state.beginDrag(dragScope)
                        }
                    },
                    onDragEnd = {
                        // If the target turned hidden mid-drag, the exit already animates from here.
                        if (dragging && currentTarget.visible) {
                            val dragged = state.draggedFraction
                            val velocity = velocityTracker.calculateVelocity().y
                            if (dragged >= PopUpOverlayState.DISMISS_DRAG_FRACTION || velocity >= dismissVelocityPx) {
                                log(TAG) { "Swiped down (fraction=$dragged, velocity=$velocity), closing" }
                                currentOnClose()
                            } else {
                                dragScope.launch { state.animateToRest() }
                            }
                        }
                        dragging = false
                    },
                    onDragCancel = {
                        if (dragging && currentTarget.visible) {
                            log(TAG) { "Drag cancelled, springing back" }
                            dragScope.launch { state.animateToRest() }
                        }
                        dragging = false
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        if (dragging && currentTarget.visible) state.dragBy(dragAmount, dragScope)
                    },
                )
            }
            .graphicsLayer {
                translationY = state.offsetPx
                alpha = state.alpha
                val scale = 0.96f + 0.04f * state.alpha
                scaleX = scale
                scaleY = scale
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
            }
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(bottom = 10.dp + extraBottomPadding),
    ) {
        PopUpContent(device = device, onClose = onClose)
    }
}

@Preview2
@Composable
private fun PopUpOverlayDualPodPreview() = PreviewWrapper {
    PopUpOverlay(
        device = MockPodDataProvider.dualPodMonitoredMixed(),
        target = PopUpTarget(visible = true, token = 0),
        onClose = {},
        onExitFinished = {},
        extraBottomPadding = 0.dp,
        state = remember { PopUpOverlayState(atRest = true) },
    )
}

@Preview2
@Composable
private fun PopUpOverlaySinglePodPreview() = PreviewWrapper {
    PopUpOverlay(
        device = MockPodDataProvider.singlePodMonitored(),
        target = PopUpTarget(visible = true, token = 0),
        onClose = {},
        onExitFinished = {},
        extraBottomPadding = 16.dp,
        state = remember { PopUpOverlayState(atRest = true) },
    )
}

private val TAG = logTag("Reaction", "PopUp", "Overlay")
