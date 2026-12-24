package com.ribsky.billing.client

enum class PurchaseState {
    /** The user has Premium now. */
    ACTIVE,

    /** The user has closed the window of the store. Nothing has been paid. */
    CANCELLED,

    /** The store waits for the payment, Premium comes after it. */
    PENDING,

    /** The store has answered without an error, but there is no Premium. */
    INACTIVE,

    /** The store has this purchase already, but it could not be restored. Nothing has been paid again. */
    OWNED,
}
