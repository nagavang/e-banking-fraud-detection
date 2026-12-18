package org.poo.cb.fraud;

/** Outcome of a fraud check. */
public enum Decision {
    /** Nothing suspicious. */
    ALLOW,
    /** Transfer goes through, but security staff is alerted. */
    REVIEW,
    /** Transfer is rejected. */
    BLOCK
}
