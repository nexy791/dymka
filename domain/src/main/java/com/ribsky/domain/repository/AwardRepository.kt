package com.ribsky.domain.repository

import com.ribsky.domain.model.award.Award

interface AwardRepository {

    fun getEarned(): Set<Award>

    fun setEarned(awards: Set<Award>)
}
