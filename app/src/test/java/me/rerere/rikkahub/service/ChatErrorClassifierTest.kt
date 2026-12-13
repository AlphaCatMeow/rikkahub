package me.rerere.rikkahub.service

import me.rerere.ai.util.HttpException
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class ChatErrorClassifierTest {
    private fun classify(error: Throwable) = ChatErrorClassifier.classify(error)

    // 非流式请求失败时提供商层抛出的格式
    private fun nonStreaming(code: Int, body: String) = Exception("Failed to get response: $code $body")

    @Test
    fun http401And403AreAuth() {
        assertEquals(
            ChatErrorKind.Auth,
            classify(nonStreaming(401, """{"error":{"message":"Incorrect API key provided"}}""")),
        )
        assertEquals(ChatErrorKind.Auth, classify(nonStreaming(403, """{"error":"forbidden"}""")))
        // 流式请求：状态码在 HttpException 上，信息是解析出的错误文本
        assertEquals(ChatErrorKind.Auth, classify(HttpException("Your request was blocked", 403)))
    }

    @Test
    fun authKeywordWithoutStatusIsAuth() {
        assertEquals(ChatErrorKind.Auth, classify(HttpException("Invalid API key")))
    }

    @Test
    fun http404IsModelNotFound() {
        assertEquals(ChatErrorKind.ModelNotFound, classify(nonStreaming(404, "Not Found")))
        assertEquals(ChatErrorKind.ModelNotFound, classify(HttpException("The model `gpt-9` does not exist", 404)))
    }

    @Test
    fun http400NamingTheModelIsModelNotFound() {
        assertEquals(
            ChatErrorKind.ModelNotFound,
            classify(nonStreaming(400, """{"error":{"message":"Unknown model: foo-bar"}}""")),
        )
        assertEquals(
            ChatErrorKind.ModelNotFound,
            classify(HttpException("model foo is not supported", 400)),
        )
    }

    @Test
    fun http400NotAboutModelFallsBack() {
        assertEquals(
            ChatErrorKind.Unknown,
            classify(nonStreaming(400, """{"error":{"message":"max_tokens is too large"}}""")),
        )
    }

    @Test
    fun http429IsRateLimit() {
        assertEquals(ChatErrorKind.RateLimit, classify(nonStreaming(429, "Too Many Requests")))
        assertEquals(ChatErrorKind.RateLimit, classify(HttpException("You exceeded your current quota")))
    }

    @Test
    fun http5xxIsProviderOutage() {
        assertEquals(ChatErrorKind.ProviderOutage, classify(nonStreaming(500, "Internal Server Error")))
        assertEquals(ChatErrorKind.ProviderOutage, classify(HttpException("upstream error", 503)))
        assertEquals(ChatErrorKind.ProviderOutage, classify(Exception("Unknown error: 502")))
    }

    @Test
    fun networkExceptionsAreNetwork() {
        assertEquals(ChatErrorKind.Network, classify(UnknownHostException("api.example.com")))
        assertEquals(ChatErrorKind.Network, classify(ConnectException("Failed to connect")))
        assertEquals(ChatErrorKind.Network, classify(SSLHandshakeException("handshake failed")))
        // 包在别的异常里也能认出来
        assertEquals(ChatErrorKind.Network, classify(RuntimeException("wrapped", UnknownHostException("x"))))
    }

    @Test
    fun timeoutsAreTimeout() {
        assertEquals(ChatErrorKind.Timeout, classify(SocketTimeoutException("Read timed out")))
        assertEquals(ChatErrorKind.Timeout, classify(IOException("timeout")))
        assertEquals(ChatErrorKind.Timeout, classify(Exception("Request timeout has expired")))
    }

    @Test
    fun emptyResponseIsEmptyResponse() {
        assertEquals(ChatErrorKind.EmptyResponse, classify(IllegalStateException("choices is null")))
    }

    @Test
    fun otherErrorsAreUnknown() {
        assertEquals(ChatErrorKind.Unknown, classify(IllegalStateException("something odd happened")))
        assertEquals(ChatErrorKind.Unknown, classify(RuntimeException()))
        assertEquals(ChatErrorKind.Unknown, classify(IOException("canceled")))
    }

    @Test
    fun chatErrorClassifiesOnCreation() {
        val error = ChatError(error = nonStreaming(401, "{}"))
        assertEquals(ChatErrorKind.Auth, error.kind)
        assertEquals(false, error.retryable)
        assertEquals(false, error.generation)
    }
}
