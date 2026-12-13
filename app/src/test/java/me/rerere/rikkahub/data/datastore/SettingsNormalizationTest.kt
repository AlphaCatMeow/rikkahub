package me.rerere.rikkahub.data.datastore

import me.rerere.ai.provider.Model
import me.rerere.ai.provider.ModelType
import me.rerere.ai.provider.ProviderSetting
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
}
