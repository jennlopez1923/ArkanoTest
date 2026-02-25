package com.jenn.rickandmorty.domain.repository

import com.jenn.rickandmorty.domain.model.Character
import com.jenn.rickandmorty.domain.model.CharactersPage

interface CharacterRepository {
    suspend fun getCharacters(page: Int, name: String? = null, status: String? = null): Result<CharactersPage>
    suspend fun getCharacterById(id: Int): Result<Character>
}
