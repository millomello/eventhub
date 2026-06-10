package com.academy.eventhub.controller;

import com.academy.eventhub.dto.ProfileMeRequest;
import com.academy.eventhub.dto.ProfileResponse;
import com.academy.eventhub.dto.TicketResponse;
import com.academy.eventhub.dto.UserResponse;
import com.academy.eventhub.service.ProfileService;
import com.academy.eventhub.service.TicketService;
import com.academy.eventhub.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
@Tag(name = "Me", description = "Authenticated user profile")
public class MeController {

    private final ProfileService profileService;
    private final UserService userService;
    private final TicketService ticketService;

    @GetMapping("/account")
    @Operation(summary = "Get authenticated user account")
    public UserResponse getMyAccount(Authentication authentication) {
        return userService.getUserByEmail(authentication.getName());
    }

    @GetMapping
    @Operation(summary = "Get authenticated user profile")
    public ProfileResponse getMyProfile(Authentication authentication) {
        return profileService.getMyProfile(authentication.getName());
    }

    @GetMapping("/bookings")
    @Operation(summary = "Get authenticated user bookings")
    public List<TicketResponse> getMyBookings(Authentication authentication) {
        return ticketService.getMyBookings(authentication.getName());
    }

    @PutMapping
    @Operation(summary = "Update authenticated user profile")
    public ProfileResponse updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileMeRequest request
    ) {
        return profileService.updateMyProfile(authentication.getName(), request);
    }
}
