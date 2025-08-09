
package com.example.numbertap.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class GameIssue {
    @Id
    private String gameId;
    private int gridSize;
    private int seed;
    private Instant issuedAt;
    private boolean used;

    public GameIssue() {}

    public String getGameId() { return gameId; }
    public void setGameId(String gameId) { this.gameId = gameId; }

    public int getGridSize() { return gridSize; }
    public void setGridSize(int gridSize) { this.gridSize = gridSize; }

    public int getSeed() { return seed; }
    public void setSeed(int seed) { this.seed = seed; }

    public Instant getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }

    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }
}
