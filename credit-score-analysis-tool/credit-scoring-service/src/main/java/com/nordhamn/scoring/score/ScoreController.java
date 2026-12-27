package com.nordhamn.scoring.score;

import java.util.List;

import com.nordhamn.scoring.score.LatestScoreCache.LatestScore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private final LatestScoreCache latestScoreCache;
    private final CreditScoreRepository scores;

    public ScoreController(LatestScoreCache latestScoreCache, CreditScoreRepository scores) {
        this.latestScoreCache = latestScoreCache;
        this.scores = scores;
    }

    @GetMapping("/{customerId}")
    public LatestScore latest(@PathVariable Long customerId) {
        return latestScoreCache.get(customerId);
    }

    @GetMapping("/{customerId}/history")
    public List<LatestScore> history(@PathVariable Long customerId) {
        return scores.findTop20ByCustomerIdOrderByIdDesc(customerId).stream().map(LatestScore::from).toList();
    }

    @ExceptionHandler(ScoreNotFoundException.class)
    ProblemDetail notFound(ScoreNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
