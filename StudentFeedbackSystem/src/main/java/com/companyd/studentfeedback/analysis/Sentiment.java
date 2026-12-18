package com.companyd.studentfeedback.analysis;

/** Simple sentiment tag for a comment (FR13). */
public enum Sentiment {
    /** More positive than negative words. */
    POSITIVE,
    /** More negative than positive words. */
    NEGATIVE,
    /** Balanced or no sentiment words. */
    NEUTRAL
}
