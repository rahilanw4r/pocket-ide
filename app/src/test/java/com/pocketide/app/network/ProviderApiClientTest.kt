package com.pocketide.app.network

import com.pocketide.app.model.ProviderProtocol
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ProviderApiClientTest {
    @Test
    fun openAiResponsesProbeUsesStructuredInputWithoutOutputCap() {
        val body = JSONObject(
            ProviderApiClient().validationBody(
                model = "muse-spark-1.3-contributor-free",
                protocol = ProviderProtocol.OPENAI_RESPONSES,
            ),
        )

        assertEquals("muse-spark-1.3-contributor-free", body.getString("model"))
        val message = body.getJSONArray("input").getJSONObject(0)
        assertEquals("user", message.getString("role"))
        val content = message.getJSONArray("content").getJSONObject(0)
        assertEquals("input_text", content.getString("type"))
        assertEquals("Hello, reply with 1 word.", content.getString("text"))
        assertEquals(false, body.has("max_output_tokens"))
    }

    @Test
    fun openRouterProbeIncludesRequestedProviderOrder() {
        val body = JSONObject(
            ProviderApiClient().validationBody(
                model = "anthropic/claude-sonnet-4.6",
                protocol = ProviderProtocol.OPENROUTER,
                openRouterProviderOrder = " anthropic, amazon-bedrock, anthropic ",
                openRouterAllowFallbacks = false,
            ),
        )

        val routing = body.getJSONObject("provider")
        assertEquals(listOf("anthropic", "amazon-bedrock"), routing.getJSONArray("order").let { array ->
            (0 until array.length()).map(array::getString)
        })
        assertFalse(routing.getBoolean("allow_fallbacks"))
    }
    @Test
    fun providerResponseReaderAcceptsSmallPayloads() {
        val response = readBoundedProviderResponse(ByteArrayInputStream("ok".toByteArray()))
        assertEquals("ok", response)
    }

    @Test
    fun providerResponseReaderRejectsOversizedPayloads() {
        val oversized = ByteArray(1_048_577)
        try {
            readBoundedProviderResponse(ByteArrayInputStream(oversized))
            throw AssertionError("Expected oversized provider response to be rejected")
        } catch (expected: IOException) {
            assertEquals("Provider response exceeded the 1 MiB safety limit.", expected.message)
        }
    }

}
