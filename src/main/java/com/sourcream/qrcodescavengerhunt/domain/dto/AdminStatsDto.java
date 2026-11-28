package com.sourcream.qrcodescavengerhunt.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatsDto {
    private long activeEvents;
    private long pastEvents;
    private long registeredUsers;
    private long totalEvents;
}
