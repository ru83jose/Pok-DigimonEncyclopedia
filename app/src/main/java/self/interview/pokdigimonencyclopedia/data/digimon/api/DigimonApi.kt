package self.interview.pokdigimonencyclopedia.data.digimon.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonDetailDto
import self.interview.pokdigimonencyclopedia.data.digimon.dto.DigimonListDto

interface DigimonApi {
    @GET("digimon")
    suspend fun getDigimon(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): DigimonListDto

    @GET("digimon/{id}")
    suspend fun getDigimonDetail(
        @Path("id") id: String
    ): DigimonDetailDto
}

