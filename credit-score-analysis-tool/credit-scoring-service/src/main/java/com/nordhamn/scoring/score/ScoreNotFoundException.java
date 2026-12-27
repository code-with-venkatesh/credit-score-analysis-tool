package com.nordhamn.scoring.score;

public class ScoreNotFoundException extends RuntimeException {

    public ScoreNotFoundException(Long customerId) {
        super("No score yet for customer " + customerId);
    }
}
