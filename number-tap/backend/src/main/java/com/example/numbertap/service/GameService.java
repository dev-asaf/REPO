
package com.example.numbertap.service;

import com.example.numbertap.model.GameIssue;
import com.example.numbertap.model.Score;
import com.example.numbertap.repo.GameIssueRepo;
import com.example.numbertap.repo.ScoreRepo;
import com.example.numbertap.dto.*;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

@Service
public class GameService {
    private final GameIssueRepo issueRepo;
    private final ScoreRepo scoreRepo;
    private final SecureRandom rng = new SecureRandom();

    public GameService(GameIssueRepo issueRepo, ScoreRepo scoreRepo) {
        this.issueRepo = issueRepo;
        this.scoreRepo = scoreRepo;
    }

    public NewGameResponse issueNewGame(int gridSize) {
        if (gridSize != 25 && gridSize != 36) gridSize = 25;
        int seed = rng.nextInt();
        String gameId = UUID.randomUUID().toString();
        GameIssue gi = new GameIssue();
        gi.setGameId(gameId);
        gi.setGridSize(gridSize);
        gi.setSeed(seed);
        gi.setIssuedAt(Instant.now());
        gi.setUsed(false);
        issueRepo.save(gi);

        long startAt = System.currentTimeMillis() + 3000;
        return new NewGameResponse(gameId, seed, startAt);
    }

    public Map<String,Object> submit(SubmitDTO dto) {
        Map<String,Object> resp = new HashMap<>();

        Optional<GameIssue> giOpt = issueRepo.findById(dto.gameId());
        if (giOpt.isEmpty()) return reject("Invalid gameId", resp);
        GameIssue gi = giOpt.get();
        if (gi.isUsed()) return reject("This gameId was already used", resp);
        if (gi.getGridSize() != dto.gridSize()) return reject("Grid size mismatch", resp);
        if (gi.getSeed() != dto.seed()) return reject("Seed mismatch", resp);
        if (dto.clicks() == null || dto.clicks().isEmpty()) return reject("No clicks", resp);
        if (dto.clicks().size() != dto.gridSize()) return reject("Incomplete clicks", resp);
        if (dto.endMonotonicMs() <= dto.startMonotonicMs()) return reject("Invalid timer", resp);

        int expected = 1;
        long prevT = -1;
        for (var c : dto.clicks()) {
            if (c.n() != expected) return reject("Wrong order at " + expected, resp);
            if (c.t() <= prevT) return reject("Non-increasing timestamps", resp);
            if (c.t() < 0 || c.t() > (dto.endMonotonicMs() - dto.startMonotonicMs()) + 1000)
                return reject("Out-of-range timestamp", resp);
            prevT = c.t();
            expected++;
        }

        long total = dto.endMonotonicMs() - dto.startMonotonicMs();
        long lastClick = dto.clicks().get(dto.clicks().size()-1).t();
        if (lastClick > total + 1000) return reject("Timing mismatch", resp);

        gi.setUsed(true); issueRepo.save(gi);

        Score s = new Score();
        s.setPlayerName(Optional.ofNullable(dto.playerName()).orElse("Player"));
        s.setGridSize(dto.gridSize());
        s.setMillis(Math.max(0, total));
        scoreRepo.save(s);

        resp.put("ok", true); resp.put("millis", s.getMillis());
        return resp;
    }

    private Map<String,Object> reject(String msg, Map<String,Object> resp) {
        resp.put("ok", false); resp.put("message", msg); return resp;
    }

    public List<Map<String,Object>> top(int limit) {
        return scoreRepo.findTop20ByOrderByMillisAsc().stream().limit(limit)
                .map(s -> Map.of(
                        "id", s.getId(),
                        "playerName", s.getPlayerName(),
                        "gridSize", s.getGridSize(),
                        "millis", s.getMillis(),
                        "createdAt", s.getCreatedAt().toString()
                )).toList();
    }
}
