package self.interview.pokdigimonencyclopedia.domain.usecase

import javax.inject.Inject
import self.interview.pokdigimonencyclopedia.domain.model.CreatureDetail
import self.interview.pokdigimonencyclopedia.domain.repository.CreatureRepository

class GetCreatureDetailUseCase @Inject constructor(
    private val repository: CreatureRepository
) {
    suspend operator fun invoke(id: String): CreatureDetail = repository.getDetail(id)
}
