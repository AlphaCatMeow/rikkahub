package me.rerere.rikkahub.service

import me.rerere.ai.util.HttpException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/** 请求失败的类型，用来给用户一句看得懂的说明 */
enum class ChatErrorKind {
    /** API Key 被拒绝（401/403） */
    Auth,

    /** 提供商不认识这个模型（404，或 400 且错误里点名了模型） */
    ModelNotFound,

    /** 触发限流或额度用完（429） */
    RateLimit,

    /** 提供商自己出错（5xx） */
    ProviderOutage,

    /** 连不上提供商：域名解析失败、连接被拒、SSL 握手失败 */
    Network,

    /** 请求超时 */
    Timeout,

    /** 返回内容为空或无法解析 */
    EmptyResponse,

    /** 其他错误，只显示原始信息 */
    Unknown,
}

/**
 * 根据异常类型和信息判断错误类型。
 *
 * 提供商层抛出的错误有几种形式：非流式请求是 `Failed to get response: <code> <body>`，
 * 流式请求是带 [HttpException.statusCode] 的 [HttpException]（信息是解析出的错误文本），
 * 网络问题是 java.net / javax.net.ssl 的异常，空回复是 `choices is null`。
 */
object ChatErrorClassifier {
    private val statusInMessage = listOf(
        Regex("""Failed to get response:\s*(\d{3})"""),
        Regex("""Unknown error:\s*(\d{3})"""),
        Regex("""HTTP\s*(\d{3})"""),
    )

    private val modelNotFoundPatterns = listOf(
        Regex("""model_not_found"""),
        Regex("""(unknown|invalid|unsupported|no such)\s+model"""),
        Regex("""model\b[^\n]{0,120}?(not found|does not exist|not exist|is not supported|not supported|is not available)"""),
    )

    private val authPatterns = listOf(
        "invalid api key", "invalid_api_key", "incorrect api key", "api key not valid", "invalid x-api-key",
        "unauthorized", "authentication", "permission_denied",
    )

    private val rateLimitPatterns = listOf(
        "rate limit", "rate_limit", "ratelimit", "too many requests", "quota", "resource_exhausted",
        "insufficient_quota",
    )

    private val emptyResponsePatterns = listOf(
        "choices is null", "empty response", "no candidates",
    )

    fun classify(error: Throwable): ChatErrorKind {
        val chain = generateSequence(error) { it.cause.takeIf { cause -> cause !== it } }.take(8).toList()

        // 异常类型最可靠，先看类型
        for (e in chain) {
            when (e) {
                is SocketTimeoutException -> return ChatErrorKind.Timeout
                is UnknownHostException, is ConnectException, is NoRouteToHostException, is SSLException ->
                    return ChatErrorKind.Network

                is InterruptedIOException -> if (e.message.orEmpty().contains("timeout", ignoreCase = true)) {
                    return ChatErrorKind.Timeout
                }
            }
        }

        // 再看 HTTP 状态码
        for (e in chain) {
            val message = e.message.orEmpty()
            val status = (e as? HttpException)?.statusCode ?: statusFromMessage(message)
            if (status != null) kindOfStatus(status, message)?.let { return it }
        }

        // 最后按信息里的关键词判断
        for (e in chain) {
            val message = e.message.orEmpty().lowercase()
            if (message.isBlank()) continue
            when {
                emptyResponsePatterns.any { it in message } -> return ChatErrorKind.EmptyResponse
                authPatterns.any { it in message } -> return ChatErrorKind.Auth
                rateLimitPatterns.any { it in message } -> return ChatErrorKind.RateLimit
                mentionsMissingModel(message) -> return ChatErrorKind.ModelNotFound
                "timeout" in message || "timed out" in message -> return ChatErrorKind.Timeout
                "overloaded" in message -> return ChatErrorKind.ProviderOutage
            }
        }
        return ChatErrorKind.Unknown
    }

    private fun statusFromMessage(message: String): Int? =
        statusInMessage.firstNotNullOfOrNull { it.find(message)?.groupValues?.get(1)?.toIntOrNull() }

    private fun kindOfStatus(status: Int, message: String): ChatErrorKind? = when {
        status == 401 || status == 403 -> ChatErrorKind.Auth
        status == 404 -> ChatErrorKind.ModelNotFound
        status == 400 && mentionsMissingModel(message.lowercase()) -> ChatErrorKind.ModelNotFound
        status == 408 -> ChatErrorKind.Timeout
        status == 429 -> ChatErrorKind.RateLimit
        status in 500..599 -> ChatErrorKind.ProviderOutage
        else -> null
    }

    private fun mentionsMissingModel(lowercaseMessage: String): Boolean =
        modelNotFoundPatterns.any { it.containsMatchIn(lowercaseMessage) }
}
