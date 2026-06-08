package com.nhuhuy.replee

import com.google.common.truth.Truth.assertThat
import com.nhuhuy.replee.core.presentation.navigator.Chat
import com.nhuhuy.replee.core.presentation.navigator.ConversationContext
import com.nhuhuy.replee.core.presentation.navigator.Home
import com.nhuhuy.replee.deeplink.ChatDeepLinkMatcher
import com.nhuhuy.replee.deeplink.DOMAIN_URI
import com.nhuhuy.replee.deeplink.DeepLinkDispatcher
import com.nhuhuy.replee.deeplink.DeepLinkResult
import org.junit.Before
import org.junit.Test

class DeepLinkParserTest {
    private lateinit var deepLinkDispatcher: DeepLinkDispatcher

    private val fakeConversationContext = ConversationContext(
        owner = "123",
        otherUser = "456"
    )

    @Before
    fun init() {
        deepLinkDispatcher = DeepLinkDispatcher()
    }

    @Test
    fun `parse chat uri to Chat destination correctly`() {
        val chatUri = "${DOMAIN_URI}/chat/123/456"
        val actual = ChatDeepLinkMatcher.match(chatUri)
        assertThat(actual).isEqualTo(
            Chat.ChatRoom(fakeConversationContext)
        )
    }

    @Test
    fun `dispatch chat uri when not logged in should return Fallback`() {
        val chatUri = "${DOMAIN_URI}/chat/123/456"
        val actual = deepLinkDispatcher.dispatch(
            uri = chatUri,
            isLogged = false,
            currentList = emptyList()
        )
        assertThat(actual).isInstanceOf(DeepLinkResult.Fallback::class.java)
    }

    @Test
    fun `dispatch chat uri when logged in and home exists should return Success`() {
        val chatUri = "${DOMAIN_URI}/chat/123/456"
        val actual = deepLinkDispatcher.dispatch(
            uri = chatUri,
            isLogged = true,
            currentList = listOf(Home("123"))
        )
        val expected = DeepLinkResult.Success(
            destination = Chat.ChatRoom(fakeConversationContext)
        )
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun `dispatch chat uri when logged in and home NOT exists should return NeedSyntheticBackStack`() {
        val chatUri = "${DOMAIN_URI}/chat/123/456"
        val actual = deepLinkDispatcher.dispatch(
            uri = chatUri,
            isLogged = true,
            currentList = emptyList()
        )
        val expected = DeepLinkResult.NeedSyntheticBackStack(
            backstack = listOf(
                Home("123"),
                Chat.ChatRoom(fakeConversationContext)
            )
        )
        assertThat(actual).isEqualTo(expected)
    }
}
