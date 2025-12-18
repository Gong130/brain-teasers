package com.example.ainaojin.model;

import java.time.Instant;

public record ChatRoomSummary(long roomId, boolean started, boolean ended, Instant createdAt) {}
