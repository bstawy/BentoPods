package eu.darken.capod.main.ui.settings.support.contactform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.darken.capod.common.BuildConfigWrap
import eu.darken.capod.common.SupportLinks
import eu.darken.capod.common.coroutine.DispatcherProvider
import eu.darken.capod.common.debug.logging.log
import eu.darken.capod.common.debug.logging.logTag
import eu.darken.capod.common.debug.recording.core.DebugSession
import eu.darken.capod.common.debug.recording.core.DebugSessionManager
import eu.darken.capod.common.debug.recording.core.RecorderModule
import eu.darken.capod.common.flow.DynamicStateFlow
import eu.darken.capod.common.flow.SingleEventFlow
import eu.darken.capod.common.uix.ViewModel4
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import javax.inject.Inject

@HiltViewModel
class ContactFormViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    @ApplicationContext private val context: Context,
    private val sessionManager: DebugSessionManager,
) : ViewModel4(dispatcherProvider) {

    enum class Category { QUESTION, FEATURE, BUG }

    data class State(
        val category: Category = Category.QUESTION,
        val description: String = "",
        val expectedBehavior: String = "",
        val isSending: Boolean = false,
        val isRecording: Boolean = false,
        val recordingStartedAt: Long = 0L,
        val sessions: List<DebugSession.Ready> = emptyList(),
        val selectedSessionId: String? = null,
    ) {
        val isBug: Boolean get() = category == Category.BUG

        val descriptionWords: Int
            get() = description.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }.size

        val expectedWords: Int
            get() = expectedBehavior.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }.size

        val canSend: Boolean
            get() = descriptionWords >= 20
                    && (!isBug || expectedWords >= 10)
                    && !isSending
                    && !isRecording
    }

    sealed interface Event {
        data class OpenIssue(val intent: Intent) : Event
        data class ShowSnackbar(val message: String) : Event
        data object ShowConsentDialog : Event
        data object ShowShortRecordingWarning : Event
    }

    val events = SingleEventFlow<Event>()

    private val stater = DynamicStateFlow(TAG, vmScope) { State() }
    val state = stater.flow

    @Volatile private var autoSelectSessionId: String? = null

    init {
        combine(
            sessionManager.recorderState,
            sessionManager.sessions,
        ) { recorderState, allSessions ->
            val completed = allSessions.filterIsInstance<DebugSession.Ready>().take(MAX_PICKER_SESSIONS)
            stater.updateBlocking {
                val pendingAutoSelect = autoSelectSessionId
                val newSelectedId = when {
                    pendingAutoSelect != null && completed.any { it.id == pendingAutoSelect } -> {
                        autoSelectSessionId = null
                        pendingAutoSelect
                    }
                    selectedSessionId != null && completed.none { it.id == selectedSessionId } -> null
                    else -> selectedSessionId
                }
                copy(
                    isRecording = recorderState.isRecording,
                    recordingStartedAt = recorderState.recordingStartedAt,
                    sessions = completed,
                    selectedSessionId = newSelectedId,
                )
            }
        }.launchIn(vmScope)
    }

    fun updateCategory(category: Category) = launch {
        stater.updateBlocking { copy(category = category) }
    }

    fun updateDescription(text: String) = launch {
        if (text.length <= 5000) {
            stater.updateBlocking { copy(description = text) }
        }
    }

    fun updateExpectedBehavior(text: String) = launch {
        if (text.length <= 5000) {
            stater.updateBlocking { copy(expectedBehavior = text) }
        }
    }

    fun selectLogSession(id: String) = launch {
        stater.updateBlocking { copy(selectedSessionId = id) }
    }

    fun deleteLogSession(id: String) = launch {
        log(TAG) { "deleteLogSession($id)" }
        sessionManager.deleteSession(id)
    }

    fun refreshLogSessions() = launch {
        sessionManager.refresh()
    }

    fun startRecording() {
        events.tryEmit(Event.ShowConsentDialog)
    }

    fun doStartRecording() = launch {
        log(TAG) { "doStartRecording()" }
        sessionManager.startRecording()
    }

    fun stopRecording() = launch {
        when (val result = sessionManager.requestStopRecording()) {
            is RecorderModule.StopResult.TooShort -> events.tryEmit(Event.ShowShortRecordingWarning)
            is RecorderModule.StopResult.Stopped -> {
                log(TAG) { "stopRecording() -> ${result.sessionId}" }
                autoSelectSessionId = result.sessionId
            }
            is RecorderModule.StopResult.NotRecording -> {}
        }
    }

    fun forceStopRecording() = launch {
        log(TAG) { "forceStopRecording()" }
        val result = sessionManager.forceStopRecording()
        if (result != null) autoSelectSessionId = result.sessionId
    }

    fun confirmSent() = launch {
        val selectedId = stater.value().selectedSessionId
        if (selectedId != null) {
            log(TAG) { "confirmSent() deleting session $selectedId" }
            sessionManager.deleteSession(selectedId)
        }
        navUp()
    }

    fun send() = launch {
        val currentState = stater.value()
        if (!currentState.canSend) return@launch

        stater.updateBlocking { copy(isSending = true) }

        try {
            val categoryTag = when (currentState.category) {
                Category.QUESTION -> "Question"
                Category.FEATURE -> "Feature"
                Category.BUG -> "Bug"
            }

            val firstWords = currentState.description.trim()
                .split("\\s+".toRegex())
                .take(8)
                .joinToString(" ")

            val title = "[$categoryTag] $firstWords"

            val body = buildString {
                appendLine(currentState.description.trim())
                if (currentState.isBug && currentState.expectedBehavior.isNotBlank()) {
                    appendLine()
                    appendLine("--- Expected behavior ---")
                    appendLine(currentState.expectedBehavior.trim())
                }
                if (currentState.selectedSessionId != null) {
                    appendLine()
                    appendLine("A debug log was recorded in the app. Please attach the debug log zip to this issue if asked.")
                }
                appendLine()
                appendLine("--- Device info ---")
                appendLine("App: ${BuildConfigWrap.VERSION_DESCRIPTION}")
                appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            }

            // GitHub issue URLs have practical length limits; keep the prefill bounded
            // and let the user paste anything longer on the issue page itself.
            val issueUri = Uri.parse(SupportLinks.NEW_ISSUE_URL).buildUpon()
                .appendQueryParameter("title", title.take(200))
                .appendQueryParameter("body", body.take(6000))
                .build()
            val intent = Intent(Intent.ACTION_VIEW, issueUri)
            events.tryEmit(Event.OpenIssue(intent))
        } finally {
            stater.updateBlocking { copy(isSending = false) }
        }
    }

    companion object {
        private val TAG = logTag("Settings", "Support", "ContactForm", "VM")
        private const val MAX_PICKER_SESSIONS = 3
    }
}
