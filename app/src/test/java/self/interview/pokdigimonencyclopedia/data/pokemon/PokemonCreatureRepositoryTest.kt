package self.interview.pokdigimonencyclopedia.data.pokemon

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import self.interview.pokdigimonencyclopedia.data.pokemon.api.PokemonApi

class PokemonCreatureRepositoryTest {

    private lateinit var repository: PokemonCreatureRepository
    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PokemonApi::class.java)
        repository = PokemonCreatureRepository(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `getPage maps Pokemon list response`() = runTest {
        // Arrange
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "count": 1302,
                      "next": "https://pokeapi.co/api/v2/pokemon?offset=24&limit=24",
                      "previous": null,
                      "results": [
                        { "name": "bulbasaur", "url": "https://pokeapi.co/api/v2/pokemon/1/" },
                        { "name": "ivysaur", "url": "https://pokeapi.co/api/v2/pokemon/2/" }
                      ]
                    }
                    """.trimIndent()
                )
        )

        // Act
        val page = repository.getPage(page = 0, pageSize = 24)

        // Assert
        val request = server.takeRequest()
        val path = request.path.orEmpty()
        assertTrue(path.startsWith("/pokemon"))
        assertTrue(path.contains("offset=0"))
        assertTrue(path.contains("limit=24"))
        assertEquals(1302, page.totalCount)
        assertEquals(2, page.items.size)
        assertEquals("1", page.items.first().id)
        assertEquals("Bulbasaur", page.items.first().displayName)
        assertEquals(1, page.nextPage)
    }

    @Test
    fun `getDetail maps Pokemon detail response`() = runTest {
        // Arrange
        enqueueDetailResponses(
            detailBody = """
                {
                  "id": 25,
                  "name": "pikachu",
                  "height": 4,
                  "weight": 60,
                  "base_experience": 112,
                  "sprites": {
                    "front_default": "https://example.com/pikachu-front.png",
                    "other": {
                      "official-artwork": {
                        "front_default": "https://example.com/pikachu.png"
                      }
                    }
                  },
                  "types": [
                    { "slot": 1, "type": { "name": "electric", "url": "" } }
                  ],
                  "abilities": [
                    {
                      "slot": 1,
                      "is_hidden": false,
                      "ability": { "name": "static", "url": "" }
                    },
                    {
                      "slot": 3,
                      "is_hidden": true,
                      "ability": { "name": "lightning-rod", "url": "" }
                    }
                  ]
                }
            """.trimIndent(),
            speciesBody = """
                {
                  "flavor_text_entries": [
                    {
                      "flavor_text": "Pikachu that thunder shock.",
                      "language": { "name": "en" }
                    }
                  ],
                  "habitat": { "name": "forest" },
                  "generation": { "name": "generation-i" }
                }
            """.trimIndent()
        )

        // Act
        val detail = repository.getDetail("25")

        // Assert
        val detailRequest = server.takeRequest()
        assertEquals("/pokemon/25", detailRequest.path)
        val speciesRequest = server.takeRequest()
        assertEquals("/pokemon-species/25", speciesRequest.path)
        assertEquals("25", detail.id)
        assertEquals("Pikachu", detail.displayName)
        assertNotNull(detail.imageUrl)
        assertEquals(listOf("Electric"), detail.types)
        assertEquals(listOf("Static", "Lightning Rod (Hidden Ability)"), detail.attributes)
        assertEquals("Pikachu that thunder shock.", detail.description)
    }

    @Test
    fun `getDetail falls back to generated artwork url when sprites missing`() = runTest {
        // Arrange
        enqueueDetailResponses(
            detailBody = """
                {
                  "id": 8,
                  "name": "wartortle",
                  "height": 10,
                  "weight": 225,
                  "base_experience": null,
                  "sprites": {
                    "front_default": null,
                    "other": { "official-artwork": { "front_default": null } }
                  },
                  "types": [
                    { "slot": 2, "type": { "name": "water", "url": "" } }
                  ],
                  "abilities": []
                }
            """.trimIndent(),
            speciesBody = """
                {
                  "flavor_text_entries": [],
                  "habitat": null,
                  "generation": null
                }
            """.trimIndent()
        )

        // Act
        val detail = repository.getDetail("8")

        // Assert
        val expectedFallback =
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/8.png"
        assertEquals(expectedFallback, detail.imageUrl)
        assertNull(detail.description)
        assertEquals(emptyList<String>(), detail.attributes)
    }

    private fun enqueueDetailResponses(detailBody: String, speciesBody: String) {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(detailBody)
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(speciesBody)
        )
    }
}

