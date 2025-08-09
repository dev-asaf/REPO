
package com.example.numbertap.dto;

import java.util.List;

public record ClickDTO(int n, long t) {}
public record SubmitDTO(String gameId, int seed, int gridSize, long startMonotonicMs,
                        long endMonotonicMs, List<ClickDTO> clicks, String playerName) {}
public record NewGameResponse(String gameId, int seed, long startAt) {}
