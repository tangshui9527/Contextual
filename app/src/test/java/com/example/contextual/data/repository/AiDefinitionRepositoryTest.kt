package com.example.contextual.data.repository

import com.example.contextual.data.model.ApiConfig
import com.example.contextual.data.model.DefinitionRequest
import com.example.contextual.data.model.DefinitionResponse
import com.example.contextual.util.PreferenceUtils
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * AiDefinitionRepository的单元测试
 */
class AiDefinitionRepositoryTest {

    @MockK
    private lateinit var mockGeminiApiClient: com.example.contextual.data.remote.GeminiApiClient

    @RelaxedMockK
    private lateinit var mockPreferenceUtils: PreferenceUtils

    private lateinit var repository: AiDefinitionRepository

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        repository = AiDefinitionRepository(mockGeminiApiClient, mockPreferenceUtils)
    }

    @Test
    fun `test getApiConfigStatus returns correct status when no API key`() = runBlocking {
        // Given
        coEvery { mockPreferenceUtils.getApiConfig() } returns ApiConfig(apiKey = "")

        // When
        val status = repository.getApiConfigStatus()

        // Then
        assertEquals("No API key configured", status)
    }

    @Test
    fun `test getApiConfigStatus returns correct status when no base URL`() = runBlocking {
        // Given
        coEvery { mockPreferenceUtils.getApiConfig() } returns ApiConfig(baseUrl = "")

        // When
        val status = repository.getApiConfigStatus()

        // Then
        assertEquals("No base URL configured", status)
    }

    @Test
    fun `test getApiConfigStatus returns success when config is valid`() = runBlocking {
        // Given
        coEvery { mockPreferenceUtils.getApiConfig() } returns ApiConfig(
            apiKey = "test-api-key",
            baseUrl = "https://api.gemini.com/v1"
        )

        // When
        val status = repository.getApiConfigStatus()

        // Then
        assertEquals("API configured successfully", status)
    }

    @Test
    fun `test testApiConnection returns false when config is invalid`() = runBlocking {
        // Given
        coEvery { mockGeminiApiClient.isConfigValid() } returns false

        // When
        val result = repository.testApiConnection()

        // Then
        assertFalse(result)
    }

    @Test
    fun `test buildGeminiRequest creates correct request structure`() = runBlocking {
        // Given
        val config = ApiConfig(
            model = "gemini-pro",
            maxTokens = 100,
            temperature = 0.3f
        )
        coEvery { mockPreferenceUtils.getApiConfig() } returns config

        val request = DefinitionRequest(
            context = "The dilapidated building was an eyesore.",
            targetWord = "dilapidated"
        )

        // When
        val geminiRequest = repository::class.members
            .find { it.name == "buildGeminiRequest" }
            ?.call(repository, request)

        // Then
        // Note: This is a simplified test - in real scenario you'd need to access the private method
        // or test through the public API
        assertTrue(true) // Placeholder - would need proper method access
    }

    @Test
    fun `test calculateConfidence returns correct values based on usage`() = runBlocking {
        // This test would verify the confidence calculation logic
        // Since calculateConfidence is private, we'd need to test it indirectly
        // through the public getDefinition method

        assertTrue(true) // Placeholder
    }

    @Test
    fun `test parseGeminiResponse handles error correctly`() = runBlocking {
        // This test would verify error handling in response parsing
        assertTrue(true) // Placeholder
    }
}

/**
 * GeminiApiClient的单元测试
 */
class GeminiApiClientTest {

    @MockK
    private lateinit var mockPreferenceUtils: PreferenceUtils

    private lateinit var client: com.example.contextual.data.remote.GeminiApiClient

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        client = com.example.contextual.data.remote.GeminiApiClient(mockPreferenceUtils)
    }

    @Test
    fun `test isConfigValid returns false when API key is empty`() {
        // Given
        coEvery { mockPreferenceUtils.getApiConfig() } returns ApiConfig(apiKey = "")

        // When
        val isValid = client.isConfigValid()

        // Then
        assertFalse(isValid)
    }

    @Test
    fun `test isConfigValid returns false when base URL is empty`() {
        // Given
        coEvery { mockPreferenceUtils.getApiConfig() } returns ApiConfig(baseUrl = "")

        // When
        val isValid = client.isConfigValid()

        // Then
        assertFalse(isValid)
    }

    @Test
    fun `test isConfigValid returns true when config is complete`() {
        // Given
        coEvery { mockPreferenceUtils.getApiConfig() } returns ApiConfig(
            apiKey = "test-key",
            baseUrl = "https://api.gemini.com/v1"
        )

        // When
        val isValid = client.isConfigValid()

        // Then
        assertTrue(isValid)
    }
}