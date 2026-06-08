package com.nhuhuy.replee.feature_chat.presentation.option

import androidx.lifecycle.viewModelScope
import com.nhuhuy.replee.core.common.base.BaseViewModel
import com.nhuhuy.replee.core.common.base.reduce
import com.nhuhuy.replee.core.common.utils.InputValidator
import com.nhuhuy.replee.core.design_system.component.ValidatableInput
import com.nhuhuy.replee.core.domain.usecase.GetAccountByIdUseCase
import com.nhuhuy.replee.core.model.settings.SeedColor
import com.nhuhuy.replee.core.presentation.navigator.Home
import com.nhuhuy.replee.core.presentation.navigator.Navigator
import com.nhuhuy.replee.core.presentation.navigator.NavigatorEvent
import com.nhuhuy.replee.feature_chat.domain.usecase.block.BlockUserUseCase
import com.nhuhuy.replee.feature_chat.domain.usecase.option.DeleteConversationUseCase
import com.nhuhuy.replee.feature_chat.domain.usecase.option.LoadConversationInformationUseCase
import com.nhuhuy.replee.feature_chat.domain.usecase.option.MuteUserUseCase
import com.nhuhuy.replee.feature_chat.domain.usecase.option.ObserveChatColorUseCase
import com.nhuhuy.replee.feature_chat.domain.usecase.option.PinConversationUseCase
import com.nhuhuy.replee.feature_chat.domain.usecase.option.SelectColorUseCase
import com.nhuhuy.replee.feature_chat.domain.usecase.option.UpdateOtherNickNameUseCase
import com.nhuhuy.replee.feature_chat.presentation.option.component.SecondaryOption
import com.nhuhuy.replee.feature_chat.presentation.option.state.OptionAction
import com.nhuhuy.replee.feature_chat.presentation.option.state.OptionEvent
import com.nhuhuy.replee.feature_chat.presentation.option.state.OptionOverlay
import com.nhuhuy.replee.feature_chat.presentation.option.state.OptionState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = OptionViewModel.Factory::class)
class OptionViewModel @AssistedInject constructor(
    @Assisted("conversationId") private val conversationId: String,
    @Assisted("currentUserId") private val currentUserId: String,
    @Assisted("otherUserId") private val otherUserId: String,
    private val navigator: Navigator,
    private val getAccountByIdUseCase: GetAccountByIdUseCase,
    private val loadConversationInformationUseCase: LoadConversationInformationUseCase,
    private val observeChatColorUseCase: ObserveChatColorUseCase,
    private val selectColorUseCase: SelectColorUseCase,
    private val blockUserUseCase: BlockUserUseCase,
    private val deleteConversationUseCase: DeleteConversationUseCase,
    private val pinConversationUseCase: PinConversationUseCase,
    private val muteUserUseCase: MuteUserUseCase,
    private val updateOtherNickNameUseCase: UpdateOtherNickNameUseCase,
    private val inputValidator: InputValidator,
) : BaseViewModel<OptionAction, OptionEvent, OptionState>() {

    val themeColor: StateFlow<SeedColor> = observeChatColorUseCase().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), SeedColor.SAPPHIRE
    )

    private val _state = MutableStateFlow(OptionState(otherUserId = otherUserId))

    init {
        viewModelScope.launch {
            val otherAccount = getAccountByIdUseCase(otherUserId)
            val conversation = loadConversationInformationUseCase(conversationId)
            _state.reduce {
                copy(
                    otherUserName = otherAccount.name,
                    otherUserEmail = otherAccount.email,
                    otherUserImg = otherAccount.imageUrl,
                    pinConversation = conversation.pinned,
                    muteConversation = conversation.muted
                )
            }
        }
    }

    override val state: StateFlow<OptionState>
        get() = _state.asStateFlow()

    override fun onAction(action: OptionAction) {
        viewModelScope.launch {
            when (action) {
                OptionAction.OnBackPressed -> {
                    navigator.sendEvent(NavigatorEvent.NavigateBack)
                }

                is OptionAction.OnSecondaryOptionSelect -> {
                    when (action.secondaryOption) {
                        SecondaryOption.SET_NICK -> {
                            _state.reduce { copy(overlay = OptionOverlay.SET_NICK_NAME) }
                        }

                        SecondaryOption.BLOCK -> {
                            blockUserUseCase(otherUserId = otherUserId)
                            navigator.sendEvent(NavigatorEvent.NavigateBack)
                        }

                        SecondaryOption.SET_THEME -> {
                            _state.reduce { copy(overlay = OptionOverlay.SELECT_COLOR) }
                        }

                        SecondaryOption.DELETE_CONVERSATION -> {
                            _state.reduce { copy(overlay = OptionOverlay.DELETE_CONFIRMATION) }
                        }
                    }
                }

                is OptionAction.OnMute -> {
                    _state.reduce { copy(muteConversation = action.enable) }
                    muteUserUseCase(
                        conversationId = conversationId,
                        currentUserId = currentUserId,
                        muted = action.enable
                    )
                }

                is OptionAction.OnPin -> {
                    _state.reduce { copy(pinConversation = action.enable) }
                    pinConversationUseCase(
                        conversationId = conversationId,
                        currentUserId = currentUserId,
                        pinned = action.enable
                    )
                }

                OptionAction.OnDeleteConfirmed -> {
                    deleteConversationUseCase(conversationId)
                    _state.reduce {
                        copy(overlay = OptionOverlay.NONE)
                    }
                    navigator.sendEvent(
                        NavigatorEvent.NavigateTo(
                            destination = Home(uid = currentUserId),
                            clearBackStack = true
                        )
                    )
                }

                OptionAction.OnConversationDelete -> {
                    deleteConversationUseCase(conversationId)
                    _state.reduce {
                        copy(overlay = OptionOverlay.NONE)
                    }
                }

                OptionAction.OnDismiss -> {
                    _state.reduce { copy(overlay = OptionOverlay.NONE) }
                }

                is OptionAction.OnOtherNickNameChange -> {
                    _state.reduce {
                        copy(
                            otherUserNickName = ValidatableInput(
                                text = action.name,
                                validateResult = inputValidator.validateNickName(action.name)
                            )
                        )
                    }
                }

                OptionAction.OnNickNameSet -> {
                    val otherUserNickname = state.value.otherUserNickName
                    _state.reduce {
                        copy(
                            otherUserNickName = ValidatableInput(),
                            overlay = OptionOverlay.NONE
                        )
                    }
                    if (otherUserNickname.text.isNotEmpty()) {
                        updateOtherNickNameUseCase(
                            uid = otherUserId,
                            conversationId = conversationId,
                            nickName = otherUserNickname.text
                        )
                    }

                }

                is OptionAction.OnColorSelect -> {
                    selectColorUseCase(color = action.themeColor)
                }

                OptionAction.OnChatColorSet -> {
                    state.value.currentColor
                    _state.reduce {
                        copy(overlay = OptionOverlay.NONE)
                    }

                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("conversationId") conversationId: String,
            @Assisted("currentUserId") currentUserId: String,
            @Assisted("otherUserId") otherUserId: String,
        ): OptionViewModel
    }
}
