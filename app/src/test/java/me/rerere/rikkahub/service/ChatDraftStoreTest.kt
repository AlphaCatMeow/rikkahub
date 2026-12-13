package me.rerere.rikkahub.service

import me.rerere.ai.ui.UIMessagePart
import me.rerere.rikkahub.ui.hooks.ChatInputDraft
import me.rerere.rikkahub.ui.hooks.ChatInputState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.uuid.Uuid

class ChatDraftStoreTest {
    private val image = UIMessagePart.Image("file:///upload/a.png")

    @Test
    fun `drafts are kept per conversation`() {
        val store = ChatDraftStore()
        val a = Uuid.random()
        val b = Uuid.random()

        store.save(a, ChatInputDraft("hello", listOf(image)))
        store.save(b, ChatInputDraft("other", emptyList()))

        assertEquals(ChatInputDraft("hello", listOf(image)), store.get(a))
        assertEquals(ChatInputDraft("other", emptyList()), store.get(b))
    }

    @Test
    fun `unknown conversation has no draft`() {
        assertNull(ChatDraftStore().get(Uuid.random()))
    }

    @Test
    fun `saving an empty draft removes the old one`() {
        val store = ChatDraftStore()
        val id = Uuid.random()
        store.save(id, ChatInputDraft("hello", emptyList()))

        store.save(id, ChatInputDraft("", emptyList()))

        assertNull(store.get(id))
    }

    @Test
    fun `clear removes the draft`() {
        val store = ChatDraftStore()
        val id = Uuid.random()
        store.save(id, ChatInputDraft("hello", emptyList()))

        store.clear(id)

        assertNull(store.get(id))
    }

    @Test
    fun `draft saved while editing is the pre-edit draft`() {
        val state = ChatInputState()
        state.setMessageText("my draft")
        state.startEditing(Uuid.random(), listOf(UIMessagePart.Text("old message")))

        assertEquals(ChatInputDraft("my draft", emptyList()), state.draftForSaving())
    }

    @Test
    fun `draft round trips through the input state`() {
        val store = ChatDraftStore()
        val id = Uuid.random()
        val before = ChatInputState().apply {
            setMessageText("unsent")
            messageContent = listOf(image)
        }
        store.save(id, before.draftForSaving())

        val after = ChatInputState().apply { store.get(id)?.let { restoreDraft(it) } }

        assertEquals("unsent", after.textContent.text.toString())
        assertEquals(listOf(image), after.messageContent)
        assertFalse(after.isEditing())
    }
}
