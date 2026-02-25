package com.jenn.rickandmorty.domain.usecase

import com.jenn.rickandmorty.domain.model.CharactersPage
import com.jenn.rickandmorty.domain.repository.CharacterRepository
import javax.inject.Inject

class GetCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(
        page: Int = 1,
        name: String? = null,
        status: String? = null
    ): Result<CharactersPage> {
        return repository.getCharacters(page, name, status)
    }
}
