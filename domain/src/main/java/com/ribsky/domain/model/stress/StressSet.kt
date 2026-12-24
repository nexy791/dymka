package com.ribsky.domain.model.stress

/** The lists of the stress words. A word stands in one of them. */
enum class StressSet(val hasPrem: Boolean) {

    /** The words from the programme of ЗНО/НМТ. */
    EXAM(false),

    /** More words that are often said with a wrong stress. */
    EXTENDED(true)
}
