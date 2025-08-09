
package com.example.numbertap.repo;

import com.example.numbertap.model.Score;
import com.example.numbertap.model.GameIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ScoreRepo extends JpaRepository<Score, Long> {
    List<Score> findTop20ByOrderByMillisAsc();
}
public interface GameIssueRepo extends JpaRepository<GameIssue, String> { }
