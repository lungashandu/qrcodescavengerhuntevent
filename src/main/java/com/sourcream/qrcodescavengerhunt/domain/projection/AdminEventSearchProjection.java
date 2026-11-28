package com.sourcream.qrcodescavengerhunt.domain.projection;

public interface AdminEventSearchProjection {
    Long getEventId();
    String getEventName();
    String getCreator();
    Long getNumberOfLocations();
    Long getParticipants();
    String getStartTime();
    String getEndTime();
}
