package com.sourcream.qrcodescavengerhunt.services.impl;

import com.sourcream.qrcodescavengerhunt.domain.dto.AdminSearchDto;
import com.sourcream.qrcodescavengerhunt.domain.dto.AdminStatsDto;
import com.sourcream.qrcodescavengerhunt.domain.dto.UserDto;
import com.sourcream.qrcodescavengerhunt.domain.entities.Role;
import com.sourcream.qrcodescavengerhunt.domain.entities.UserEntity;
import com.sourcream.qrcodescavengerhunt.domain.enums.EventStatus;
import com.sourcream.qrcodescavengerhunt.domain.projection.AdminEventSearchProjection;
import com.sourcream.qrcodescavengerhunt.domain.projection.EventTimeProjection;
import com.sourcream.qrcodescavengerhunt.mappers.UserMapper;
import com.sourcream.qrcodescavengerhunt.repositories.EventRepository;
import com.sourcream.qrcodescavengerhunt.repositories.UserRepository;
import com.sourcream.qrcodescavengerhunt.services.AdminService;
import com.sourcream.qrcodescavengerhunt.services.UserService;
import com.sourcream.qrcodescavengerhunt.util.UserContext;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Service
public class AdminServiceImpl implements AdminService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final UserMapper userMapper;
    private final UserContext userContext;

    public AdminServiceImpl(EventRepository eventRepository, UserRepository userRepository, UserService userService, UserMapper userMapper, UserContext userContext) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.userMapper = userMapper;
        this.userContext = userContext;
    }

    @Override
    public AdminStatsDto getDashboardStats() {
        LocalDateTime now = LocalDateTime.now();

        long activeEvents = 0;
        long pastEvents = 0;
        long upComingEvents = 0;

        for (EventTimeProjection event : eventRepository.findAllProjectedBy()) {
            LocalDateTime startTime = parseEventTime(event.getStartTime());
            LocalDateTime endTime = parseEventTime(event.getEndTime());

            if (now.isBefore(startTime)) {
                upComingEvents++;
            } else if (now.isAfter(endTime)) {
                pastEvents++;
            } else {
                activeEvents++;
            }
        }

        long totalEvents = activeEvents + pastEvents + upComingEvents;

        return AdminStatsDto.builder()
                .activeEvents(activeEvents)
                .pastEvents(pastEvents)
                .registeredUsers(userRepository.count())
                .totalEvents(totalEvents)
                .build();
    }

    @Override
    public Slice<AdminSearchDto> searchEvents(String search, Pageable pageable) {
        String searchTerm = normaliseSearch(search);

        return eventRepository.searchAdminEvents(searchTerm, pageable)
                .map(this::mapEventSearchResult);
    }

    @Override
    public Slice<UserDto> searchUsers(String search, Pageable pageable) {
        String searchTerm = normaliseSearch(search);

        return userRepository.searchUsers(searchTerm, pageable)
                .map(userMapper::mapTo);
    }

    @Override
    public UserDto updateUserRole(Long userId, Role role) {
        if (userId == null || userId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User ID must be a positive number"
            );
        }

        if (role == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Role must not be null"
            );
        }

        UserEntity currentUser = userContext.getCurrentUser();

        if (currentUser.getId().equals(userId) && role != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tou cannot remove your own administrator role"
            );
        }

        UserEntity updatedUser = userService.updateUserRole(userId, role);

        return userMapper.mapTo(updatedUser);
    }

    private AdminSearchDto mapEventSearchResult(AdminEventSearchProjection projection) {
        LocalDateTime now = LocalDateTime.now();

        LocalDateTime startTime = parseEventTime(projection.getStartTime());
        LocalDateTime endTime = parseEventTime(projection.getEndTime());

        EventStatus status;

        if (now.isBefore(startTime)) {
            status = EventStatus.UPCOMING;
        } else if (now.isAfter(endTime)) {
            status = EventStatus.PAST;
        } else {
            status = EventStatus.ACTIVE;
        }

        return AdminSearchDto.builder()
                .eventId(projection.getEventId())
                .eventName(projection.getEventName())
                .creator(projection.getCreator())
                .numberOfLocations(projection.getNumberOfLocations())
                .participants(projection.getParticipants())
                .status(status)
                .build();
    }

    private LocalDateTime parseEventTime(String value) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "An event contains a missing start or end time"
            );
        }

        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "An event contains an invalid date/time value " + exception
            );
        }

    }

    private String normaliseSearch(String search) {
        return search == null || search.isBlank()
                ? null
                : search.trim();
    }
}
