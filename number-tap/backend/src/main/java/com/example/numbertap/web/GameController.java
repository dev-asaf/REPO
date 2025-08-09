
package com.example.numbertap.web;

import com.example.numbertap.dto.NewGameResponse;
import com.example.numbertap.dto.SubmitDTO;
import com.example.numbertap.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class GameController {
    private final GameService service;
    public GameController(GameService service) { this.service = service; }

    @GetMapping("/game/new")
    public ResponseEntity<NewGameResponse> newGame(@RequestParam(defaultValue="25") int gridSize,
                                                   @RequestParam(required=false) String playerName) {
        return ResponseEntity.ok(service.issueNewGame(gridSize));
    }

    @PostMapping("/score/submit")
    public ResponseEntity<?> submit(@RequestBody SubmitDTO dto) {
        var res = service.submit(dto);
        if (Boolean.TRUE.equals(res.get("ok"))) return ResponseEntity.ok(res);
        return ResponseEntity.badRequest().body(res);
    }

    @GetMapping("/leaderboard/top")
    public ResponseEntity<?> top(@RequestParam(defaultValue="20") int limit) {
        return ResponseEntity.ok(service.top(limit));
    }
}
