package com.jenn.rickandmorty.data.repository

import com.jenn.rickandmorty.data.remote.api.RickAndMortyApi
import com.jenn.rickandmorty.data.remote.dto.CharacterDto
import com.jenn.rickandmorty.domain.model.Character
import com.jenn.rickandmorty.domain.model.CharacterStatus
import com.jenn.rickandmorty.domain.model.CharactersPage
import com.jenn.rickandmorty.domain.repository.CharacterRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CharacterRepositoryImpl @Inject constructor(
    private val api: RickAndMortyApi
) : CharacterRepository {

    override suspend fun getCharacters(
        page: Int,
        name: String?,
        status: String?
    ): Result<CharactersPage> = runCatching {
        val response = api.getCharacters(page, name, status)
        CharactersPage(
            characters = response.results.map { it.toDomain() },
            totalPages = response.info.pages,
            currentPage = page,
            hasNextPage = response.info.next != null
        )
    }

    override suspend fun getCharacterById(id: Int): Result<Character> = runCatching {
        api.getCharacterById(id).toDomain()
    }

    private fun CharacterDto.toDomain() = Character(
        id = id,
        name = name,
        status = CharacterStatus.from(status),
        species = species,
        type = type.ifBlank { "N/A" },
        gender = gender,
        origin = origin.name,
        location = location.name,
        imageUrl = image,
        episodeCount = episode.size
    )
}
