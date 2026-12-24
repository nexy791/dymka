package com.ribsky.domain.repository

/** The one hint and the one solution that everybody gets without Преміум. They belong to the phone and not to an account. */
interface FreeHelpRepository {

    /** The task the free hint was spent on, null while there still is one. */
    var hintTask: String?

    var isSolutionUsed: Boolean
}
