package com.darkages.core.tech;

/** The answer to "can this player learn this tech right now?". */
public enum UnlockCheck {
    /** The player can learn it. */
    OK,
    /** The player already has it. */
    ALREADY_UNLOCKED,
    /** The player has not reached the tech's age yet. */
    AGE_TOO_EARLY,
    /** One or more prerequisite techs are still locked. */
    MISSING_PREREQUISITES
}
