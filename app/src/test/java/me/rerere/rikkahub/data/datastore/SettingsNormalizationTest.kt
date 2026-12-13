package me.rerere.rikkahub.data.datastore

import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ModelType
import me.rerere.ai.provider.ProviderSetting
import me.rerere.rikkahub.data.model.Assistant
import me.rerere.rikkahub.data.model.Conversation
import me.rerere.rikkahub.data.model.getChatModelOf
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.uuid.Uuid

class SettingsNormalizationTest {
    @Test
    fun deletedBuiltInAssistantStaysDeleted() {
        val kept = DEFAULT_ASSISTANTS.last()
        val settings = Settings(assistants = listOf(kept)).withBuiltInDefaults()
        assertEquals(listOf(kept.id), settings.assistants.map { it.id })
    }

    @Test
    fun emptyAssistantsFallBackToBuiltIns() {
        val settings = Settings(assistants = emptyList()).withBuiltInDefaults()
        assertEquals(DEFAULT_ASSISTANTS.map { it.id }, settings.assistants.map { it.id })
    }

    @Test
    fun unresolvedChatModelFallsBackToTheOnlyChatModel() {
        val model = Model(modelId = "chat")
        val settings = Settings(
            chatModelId = DEFAULT_AUTO_MODEL_ID,
            providers = listOf(ProviderSetting.OpenAI(models = listOf(model))),
        ).withDefaultChatModel()
        assertEquals(model.id, settings.chatModelId)
    }

    @Test
    fun resolvedChatModelIsKeptEvenIfItsProviderIsDisabled() {
        val selected = Model(modelId = "selected")
        val settings = Settings(
            chatModelId = selected.id,
            providers = listOf(
                ProviderSetting.OpenAI(models = listOf(Model(modelId = "other"))),
                ProviderSetting.OpenAI(enabled = false, models = listOf(selected)),
            ),
        ).withDefaultChatModel()
        assertEquals(selected.id, settings.chatModelId)
    }

    @Test
    fun chatModelStaysUnresolvedWithoutUsableChatModel() {
        val unresolved = Uuid.random()
        val settings = Settings(
            chatModelId = unresolved,
            providers = listOf(
                ProviderSetting.OpenAI(enabled = false, models = listOf(Model(modelId = "disabled"))),
                ProviderSetting.OpenAI(models = listOf(Model(modelId = "embedding", type = ModelType.EMBEDDING))),
            ),
        ).withDefaultChatModel()
        assertEquals(unresolved, settings.chatModelId)
    }

    @Test
    fun picksFirstChatModelOfFirstEnabledProvider() {
        val expected = Model(modelId = "second-chat")
        val settings = Settings(
            chatModelId = DEFAULT_AUTO_MODEL_ID,
            providers = listOf(
                ProviderSetting.OpenAI(enabled = false, models = listOf(Model(modelId = "disabled"))),
                ProviderSetting.OpenAI(models = listOf(Model(modelId = "embedding", type = ModelType.EMBEDDING))),
                ProviderSetting.OpenAI(
                    models = listOf(Model(modelId = "image", type = ModelType.IMAGE), expected, Model(modelId = "later")),
                ),
                ProviderSetting.OpenAI(models = listOf(Model(modelId = "last-provider"))),
            ),
        ).withDefaultChatModel()
        assertEquals(expected.id, settings.chatModelId)
    }

    @Test
    fun normalizedSelectsChatModelAndLeavesOtherModelIdsAlone() {
        val model = Model(modelId = "chat")
        val settings = Settings(
            chatModelId = DEFAULT_AUTO_MODEL_ID,
            fastModelId = DEFAULT_AUTO_MODEL_ID,
            translateModeId = DEFAULT_AUTO_MODEL_ID,
            providers = listOf(ProviderSetting.OpenAI(models = listOf(model))),
        ).normalized()
        assertEquals(model.id, settings.chatModelId)
        assertEquals(DEFAULT_AUTO_MODEL_ID, settings.fastModelId)
        assertEquals(DEFAULT_AUTO_MODEL_ID, settings.translateModeId)
    }

    @Test
    fun tooLowBubbleOpacityIsRaisedToMinimum() {
        val settings = Settings(displaySetting = DisplaySetting(bubbleOpacity = 0.1f)).normalized()
        assertEquals(MIN_BUBBLE_OPACITY, settings.displaySetting.bubbleOpacity, 0.0001f)
    }

    @Test
    fun bubbleOpacityInRangeIsKept() {
        val settings = Settings(displaySetting = DisplaySetting(bubbleOpacity = 0.7f)).normalized()
        assertEquals(0.7f, settings.displaySetting.bubbleOpacity, 0.0001f)
    }

    @Test
    fun assistantWithDeletedModelFallsBackToGlobalChatModel() {
        val global = Model(modelId = "global")
        val deletedModelId = Uuid.random()
        val assistant = Assistant(chatModelId = deletedModelId)
        val settings = Settings(
            chatModelId = global.id,
            assistantId = assistant.id,
            assistants = listOf(assistant),
            providers = listOf(ProviderSetting.OpenAI(models = listOf(global))),
        ).normalized()

        assertEquals(global.id, settings.getChatModelOfAssistant(assistant)?.id)
        assertEquals(global.id, settings.getCurrentChatModel()?.id)
        val conversation = Conversation(assistantId = assistant.id, messageNodes = emptyList())
        assertEquals(global.id, settings.getChatModelOf(conversation)?.id)
        // 只是解析时退回，助手上保存的选择不改写
        assertEquals(deletedModelId, settings.assistants.single().chatModelId)
    }

    @Test
    fun assistantModelWinsWhenItResolves() {
        val global = Model(modelId = "global")
        val own = Model(modelId = "own")
        val assistant = Assistant(chatModelId = own.id)
        val settings = Settings(
            chatModelId = global.id,
            assistantId = assistant.id,
            assistants = listOf(assistant),
            providers = listOf(ProviderSetting.OpenAI(models = listOf(global, own))),
        )

        assertEquals(own.id, settings.getChatModelOfAssistant(assistant)?.id)
        assertEquals(own.id, settings.getCurrentChatModel()?.id)
    }
}
