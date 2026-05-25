package com.academy.eventhub.service;

import com.academy.eventhub.dto.ProfileMeRequest;
import com.academy.eventhub.dto.ProfileRequest;
import com.academy.eventhub.dto.ProfileResponse;
import com.academy.eventhub.exception.ResourceNotFoundException;
import com.academy.eventhub.mapper.ProfileMapper;
import com.academy.eventhub.model.Profile;
import com.academy.eventhub.model.User;
import com.academy.eventhub.repository.ProfileRepository;
import com.academy.eventhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;

    @Transactional(readOnly = true)
    public List<ProfileResponse> getAllProfiles() {
        return profileMapper.toResponseList(profileRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfileById(Long id) {
        return profileMapper.toResponse(findProfileById(id));
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfileByUserId(Long userId) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        return profileMapper.toResponse(profile);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile(String email) {
        User user = findUserByEmail(email);
        return getProfileByUserId(user.getId());
    }

    @Transactional
    public ProfileResponse createProfile(ProfileRequest request) {
        User user = findUserById(request.getUserId());

        if (profileRepository.existsByUserId(user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already has a profile");
        }

        Profile profile = profileMapper.fromRequest(request);
        profile.setUser(user);
        user.setProfile(profile);

        return profileMapper.toResponse(profileRepository.save(profile));
    }

    @Transactional
    public ProfileResponse updateProfile(Long id, ProfileRequest request) {
        Profile profile = findProfileById(id);
        User user = findUserById(request.getUserId());

        profileRepository.findByUserId(user.getId())
                .filter(existingProfile -> !existingProfile.getId().equals(id))
                .ifPresent(existingProfile -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "User already has a profile");
                });

        profileMapper.updateProfileFromRequest(request, profile);
        profile.setUser(user);
        user.setProfile(profile);

        return profileMapper.toResponse(profile);
    }

    @Transactional
    public ProfileResponse updateMyProfile(String email, ProfileMeRequest request) {
        User user = findUserByEmail(email);
        Profile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Profile newProfile = new Profile();
                    newProfile.setUser(user);
                    user.setProfile(newProfile);
                    return newProfile;
                });

        profileMapper.updateProfileFromMeRequest(request, profile);
        profile.setUser(user);
        user.setProfile(profile);

        return profileMapper.toResponse(profileRepository.save(profile));
    }

    @Transactional
    public void deleteProfile(Long id) {
        Profile profile = findProfileById(id);
        User user = profile.getUser();

        if (user != null) {
            user.setProfile(null);
        }

        profileRepository.delete(profile);
    }

    private Profile findProfileById(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
