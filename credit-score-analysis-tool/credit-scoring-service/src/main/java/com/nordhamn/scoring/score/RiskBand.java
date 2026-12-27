package com.nordhamn.scoring.score;

public enum RiskBand {
    LOW, MEDIUM, HIGH;

    public static RiskBand of(int score) {
        if (score >= 720) return LOW;
        if (score >= 600) return MEDIUM;
        return HIGH;
    }
}
