package com.nhuhuy.replee.feature_chat.presentation.pin

import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.nhuhuy.replee.core.common.base.BaseViewModel
import com.nhuhuy.replee.core.common.base.reduce
import com.nhuhuy.replee.core.domain.usecase.GetAccountByIdUseCase
import com.nhuhuy.replee.core.domain.usecase.GetCurrentAccountUseCase
import com.nhuhuy.replee.core.presentation.navigator.Chat
import com.nhuhuy.replee.core.presentation.navigator.Navigator
import com.nhuhuy.replee.core.presentation.navigator.NavigatorEvent
import com.nhuhuy.replee.feature_chat.domain.usecase.message.ObservePinnedMessagesUseCase
import com.nhuhuy.replee.feature_chat.domain.usecase.message.UnPinMessageUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = PinViewModel.Factory::class)
class PinViewModel @AssistedInject constructor(
    @Assisted("conversationId") private val conversationId: String,
    @Assisted("otherUserId") private val otherUserId: String,
    @Assisted("currentUserId") private val currentUserId: String,
    private val navigator: Navigator,
    observePinnedMessagesUseCase: ObservePinnedMessagesUseCase,
    private val getCurrentAccountUseCase: GetCurrentAccountUseCase,
    private val getAccountByIdUseCase: GetAccountByIdUseCase,
    private val unPinMessageUseCase: UnPinMessageUseCase
) : BaseViewModel<PinAction, PinEvent, PinState>() {
    val pinnedMessages = observePinnedMessagesUseCase(
        conversationId = conversationId,
        currentUserId = currentUserId
    ).cachedIn(viewModelScope)

    private val _state = MutableStateFlow(PinState())

    init {
        viewModelScope.launch {
            val currentAccountDeferred = async { getCurrentAccountUseCase() }
            val otherUserDeferred = async { getAccountByIdUseCase(otherUserId) }
            _state.reduce {
                copy(
                    currentUser = currentAccountDeferred.await(),
                    otherUser = otherUserDeferred.await()
                )
            }
        }
    }

    override val state: StateFlow<PinState>
        get() = _state.asStateFlow()

    override fun onAction(action: PinAction) {
        viewModelScope.launch {
            when (action) {
                PinAction.OnBackPress -> {
                    navigator.sendEvent(NavigatorEvent.NavigateBack)
                }

                is PinAction.OnPinOff -> {
                    unPinMessageUseCase(action.message)
                }

                is PinAction.OnMessageClick -> {
                    navigator.sendEvent(
                        NavigatorEvent.NavigateTo(
                            destination = Chat.ChatRoom(
                                uid = otherUserId,
                                anchorMessageId = action.message.messageId
                            )
                        )
                    )
                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("otherUserId") otherUserId: String,
            @Assisted("conversationId") conversationId: String,
            @Assisted("currentUserId") currentUserId: String
        ): PinViewModel
    }
}
