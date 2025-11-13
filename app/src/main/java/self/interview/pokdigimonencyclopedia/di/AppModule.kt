package self.interview.pokdigimonencyclopedia.di

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import self.interview.pokdigimonencyclopedia.BuildConfig
import self.interview.pokdigimonencyclopedia.data.digimon.DigimonCreatureRepository
import self.interview.pokdigimonencyclopedia.data.digimon.api.DigimonApi
import self.interview.pokdigimonencyclopedia.data.pokemon.PokemonCreatureRepository
import self.interview.pokdigimonencyclopedia.data.pokemon.api.PokemonApi
import self.interview.pokdigimonencyclopedia.domain.model.CreatureSource
import self.interview.pokdigimonencyclopedia.domain.repository.CreatureRepository
import self.interview.pokdigimonencyclopedia.domain.source.CreatureSourceController

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.BASIC
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun providePokemonApi(
        moshi: Moshi,
        okHttpClient: OkHttpClient
    ): PokemonApi = createRetrofit(POKEMON_BASE_URL, moshi, okHttpClient)
        .create(PokemonApi::class.java)

    @Provides
    @Singleton
    fun provideDigimonApi(
        moshi: Moshi,
        okHttpClient: OkHttpClient
    ): DigimonApi = createRetrofit(DIGIMON_BASE_URL, moshi, okHttpClient)
        .create(DigimonApi::class.java)

    @Provides
    @Singleton
    fun provideCreatureSourceController(): CreatureSourceController {
        val initialSource = when (BuildConfig.CREATURE_SOURCE.uppercase()) {
            CreatureSource.POKEMON.value -> CreatureSource.POKEMON
            CreatureSource.DIGIMON.value -> CreatureSource.DIGIMON
            else -> error("Unknown creature source ${BuildConfig.CREATURE_SOURCE}")
        }
        return CreatureSourceController(initialSource)
    }

    @Provides
    @Singleton
    fun provideCreatureRepository(
        pokemonRepository: PokemonCreatureRepository,
        digimonRepository: DigimonCreatureRepository,
        sourceController: CreatureSourceController
    ): CreatureRepository = object : CreatureRepository {
        override suspend fun getPage(page: Int, pageSize: Int) =
            repositoryFor(sourceController.current, pokemonRepository, digimonRepository)
                .getPage(page, pageSize)

        override suspend fun getDetail(id: String) =
            repositoryFor(sourceController.current, pokemonRepository, digimonRepository)
                .getDetail(id)
    }

    private fun createRetrofit(
        baseUrl: String,
        moshi: Moshi,
        okHttpClient: OkHttpClient
    ): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .client(okHttpClient)
        .build()

    private fun repositoryFor(
        source: CreatureSource,
        pokemonRepository: CreatureRepository,
        digimonRepository: CreatureRepository
    ): CreatureRepository = when (source) {
        CreatureSource.POKEMON -> pokemonRepository
        CreatureSource.DIGIMON -> digimonRepository
    }

    private const val POKEMON_BASE_URL = "https://pokeapi.co/api/v2/"
    private const val DIGIMON_BASE_URL = "https://digi-api.com/api/v1/"
}

