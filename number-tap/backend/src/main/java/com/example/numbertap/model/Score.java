
package com.example.numbertap.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(indexes = { @Index(columnList = "gridSize"), @Index(columnList = "millis") })
public class Score {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String playerName;
    private int gridSize;
    private long millis;
    private Instant createdAt = Instant.now();

    public Score() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public int getGridSize() { return gridSize; }
    public void setGridSize(int gridSize) { this.gridSize = gridSize; }

    public long getMillis() { return millis; }
    public void setMillis(long millis) { this.millis = millis; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
