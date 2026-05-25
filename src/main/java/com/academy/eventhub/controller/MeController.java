package com.academy.eventhub.controller;

import com.academy.eventhub.dto.ProfileMeRequest;
import com.academy.eventhub.dto.ProfileResponse;
import com.academy.eventhub.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class MeController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse getMyProfile(Authentication authentication) {
        return profileService.getMyProfile(authentication.getName());
    }

    @PutMapping
    public ProfileResponse updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileMeRequest request
    ) {
        return profileService.updateMyProfile(authentication.getName(), request);
    }
}
