package self.interview.pokdigimonencyclopedia.data.pokemon.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import self.interview.pokdigimonencyclopedia.data.pokemon.dto.PokemonDetailDto
import self.interview.pokdigimonencyclopedia.data.pokemon.dto.PokemonListDto
import self.interview.pokdigimonencyclopedia.data.pokemon.dto.PokemonSpeciesDto

interface PokemonApi {
    @GET("pokemon")
    suspend fun getPokemon(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int
    ): PokemonListDto

    @GET("pokemon/{id}")
    suspend fun getPokemonDetail(
        @Path("id") id: String
    ): PokemonDetailDto

    @GET("pokemon-species/{id}")
    suspend fun getPokemonSpecies(
        @Path("id") id: String
    ): PokemonSpeciesDto
}

