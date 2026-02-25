package com.jenn.rickandmorty.data.remote.api

import com.jenn.rickandmorty.data.remote.dto.CharacterDto
import com.jenn.rickandmorty.data.remote.dto.CharacterResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int = 1,
        @Query("name") name: String? = null,
        @Query("status") status: String? = null
    ): CharacterResponseDto

    @GET("character/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): CharacterDto

    companion object {
        const val BASE_URL = "http://rickandmortyapi.com/api/"
    }
}
