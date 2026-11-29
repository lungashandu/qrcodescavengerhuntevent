package com.sourcream.qrcodescavengerhunt.services;

import com.sourcream.qrcodescavengerhunt.domain.dto.AdminSearchDto;
import com.sourcream.qrcodescavengerhunt.domain.dto.AdminStatsDto;
import com.sourcream.qrcodescavengerhunt.domain.dto.UserDto;
import com.sourcream.qrcodescavengerhunt.domain.entities.Role;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface AdminService {
    AdminStatsDto getDashboardStats();
    Slice<AdminSearchDto> searchEvents(String search, Pageable pageable);
    Slice<UserDto> searchUsers(String search, Pageable pageable);
    UserDto updateUserRole(Long userId, Role role);
}
