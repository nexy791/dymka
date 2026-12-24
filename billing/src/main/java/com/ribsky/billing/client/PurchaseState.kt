package com.ribsky.billing.client

enum class PurchaseState {
    /** The user has Premium now. */
    ACTIVE,

    /** The store waits for the payment, Premium comes after it. */
    PENDING,

    /** The store has answered without an error, but there is no Premium. */
    INACTIVE,
}
