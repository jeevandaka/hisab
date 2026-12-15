package com.jeevandaka.hisab.core.designsystem.money

/**
 * Which way a balance goes. A positive balance means others owe you; a negative one means you
 * owe them.
 */
enum class BalanceStatus {
    /** The balance is below zero: you have to pay. */
    YouOwe,

    /** The balance is above zero: money is coming to you. */
    YouAreOwed,

    /** The balance is exactly zero. */
    Settled;

    companion object {
        /** The status of a balance of [paise]. */
        fun of(paise: Long): BalanceStatus = when {
            paise < 0 -> YouOwe
            paise > 0 -> YouAreOwed
            else -> Settled
        }
    }
}
