package com.nhuhuy.replee.core.presentation.navigator

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Navigator @Inject constructor() {
    private val _navigationEvent: Channel<NavigatorEvent> = Channel()
    val navigationEvent: Flow<NavigatorEvent> = _navigationEvent.receiveAsFlow()

    fun sendEvent(event: NavigatorEvent) {
        _navigationEvent.trySend(event)
    }
}

sealed interface NavigatorEvent {
    data object NavigateBack : NavigatorEvent
    data class NavigateTo(
        val destination: Destination,
        val clearBackStack: Boolean = false
    ) : NavigatorEvent

    data class ReplaceWithDestination(
        val destination: Destination
    ) : NavigatorEvent
}

