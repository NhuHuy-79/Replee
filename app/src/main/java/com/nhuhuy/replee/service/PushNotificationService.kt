package com.nhuhuy.replee.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.nhuhuy.replee.core.domain.SessionManager
import com.nhuhuy.replee.core.domain.repository.ConversationRepository
import com.nhuhuy.replee.core.domain.usecase.UpdateDeviceTokenUseCase
import com.nhuhuy.replee.core.domain.worker.WorkerScheduler
import com.nhuhuy.replee.feature_chat.utils.ChatSessionManager
import com.nhuhuy.replee.notification.NotificationParser
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class PushNotificationService : FirebaseMessagingService() {
    @Inject
    lateinit var updateDeviceTokenUseCase: UpdateDeviceTokenUseCase

    @Inject
    lateinit var chatSessionManager: ChatSessionManager

    @Inject
    lateinit var conversationRepository: ConversationRepository

    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var serviceNotifier: ServiceNotifier

    @Inject
    lateinit var workerScheduler: WorkerScheduler

    @Inject
    lateinit var notificationParser: NotificationParser

    var dispatcher: CoroutineDispatcher = Dispatchers.IO
    private val scope = CoroutineScope(dispatcher + SupervisorJob())

    override fun onNewToken(token: String) {
        scope.launch {
            Timber.d("Device: $token")
            updateDeviceTokenUseCase(token)
        }
        super.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        scope.launch {
            val currentUserId = sessionManager.getUserIdOrNull()
            val notificationBody = notificationParser.getNotificationBody(message)
            val conversation = notificationBody?.let { response ->
                conversationRepository.getConversationById(response.conversationId)
            }
            val isMuted = conversation?.muted ?: false



            when {
                notificationBody == null -> {
                    Timber.d("Notification body is null")
                    return@launch
                }

                notificationBody.senderId == currentUserId -> {
                    Timber.d("Notification is from current user")
                    return@launch
                }

                chatSessionManager.currentChatId == notificationBody.conversationId -> {
                    Timber.d("Notification is from current chat")
                    return@launch
                }
            }

            workerScheduler.scheduleSaveMessageWorker(conversationId = notificationBody.conversationId)

            Timber.d("Notification body: $notificationBody")

            if (!isMuted) {
                serviceNotifier.showConversationNotification(notificationBody)
            }
        }
        super.onMessageReceived(message)
    }

    override fun onDestroy() {
        scope.cancel()
        Timber.d("Fcm Service is destroyed")
        super.onDestroy()
    }
}
