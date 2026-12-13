package me.rerere.rikkahub.service

import me.rerere.rikkahub.ui.hooks.ChatInputDraft
import java.util.concurrent.ConcurrentHashMap
import kotlin.uuid.Uuid

/**
 * 按会话保存输入框里没发出去的草稿，只在内存里，进程结束就没了。
 *
 * 切换会话时聊天页的 ViewModel 会被销毁，草稿交给这里保管，下次打开同一个会话时放回输入框。
 * 发送消息后清掉；空草稿不保存。
 */
class ChatDraftStore {
    private val drafts = ConcurrentHashMap<Uuid, ChatInputDraft>()

    fun get(conversationId: Uuid): ChatInputDraft? = drafts[conversationId]

    fun save(conversationId: Uuid, draft: ChatInputDraft) {
        if (draft.isEmpty()) {
            drafts.remove(conversationId)
        } else {
            drafts[conversationId] = draft
        }
    }

    fun clear(conversationId: Uuid) {
        drafts.remove(conversationId)
    }
}
