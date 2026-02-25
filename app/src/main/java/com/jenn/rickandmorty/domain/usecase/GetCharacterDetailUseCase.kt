package com.jenn.rickandmorty.domain.usecase

import com.jenn.rickandmorty.domain.model.Character
import com.jenn.rickandmorty.domain.repository.CharacterRepository
import javax.inject.Inject

class GetCharacterDetailUseCase @Inject constructor(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(id: Int): Result<Character> {
        return repository.getCharacterById(id)
    }
}
