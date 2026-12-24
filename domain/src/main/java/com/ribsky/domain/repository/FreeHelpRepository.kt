package com.ribsky.domain.repository

/** The one hint that everybody gets without Преміум. It belongs to the phone and not to an account. */
interface FreeHelpRepository {

    /** The task the free hint was spent on, null while there still is one. */
    var hintTask: String?
}
