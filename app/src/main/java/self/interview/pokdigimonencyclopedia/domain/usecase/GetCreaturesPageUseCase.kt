package self.interview.pokdigimonencyclopedia.domain.usecase

import javax.inject.Inject
import self.interview.pokdigimonencyclopedia.domain.model.CreaturePage
import self.interview.pokdigimonencyclopedia.domain.repository.CreatureRepository

class GetCreaturesPageUseCase @Inject constructor(
    private val repository: CreatureRepository
) {
    suspend operator fun invoke(page: Int, pageSize: Int): CreaturePage {
        return repository.getPage(page, pageSize)
    }
}
