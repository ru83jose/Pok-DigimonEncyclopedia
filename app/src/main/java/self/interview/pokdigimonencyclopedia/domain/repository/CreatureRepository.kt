package self.interview.pokdigimonencyclopedia.domain.repository

import self.interview.pokdigimonencyclopedia.domain.model.CreatureDetail
import self.interview.pokdigimonencyclopedia.domain.model.CreaturePage

interface CreatureRepository {
    suspend fun getPage(page: Int, pageSize: Int): CreaturePage
    suspend fun getDetail(id: String): CreatureDetail
}

