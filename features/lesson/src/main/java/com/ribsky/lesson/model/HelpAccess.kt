package com.ribsky.lesson.model

/** What a tap on the hint or on the solution leads to. */
enum class HelpAccess {
    OPEN,

    /** Without Преміум there is one for all the lessons, and it is not used yet. */
    ONLY_FREE,
    CLOSED,
}
