package com.connectify.connectify.service;

import com.connectify.connectify.dto.ProfileRequest;
import com.connectify.connectify.dto.ProfileResponse;
import com.connectify.connectify.entity.ProfileSearchDocument;
import com.connectify.connectify.entity.User;
import com.connectify.connectify.entity.UserProfile;
import com.connectify.connectify.exception.ResourceNotFoundException;
import com.connectify.connectify.repository.ProfileSearchRepository;
import com.connectify.connectify.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository profileRepository;
    private final ProfileSearchRepository searchRepository;

    @Cacheable(value = "profiles", key = "#userId")
    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        return profileRepository.findByUserId(userId)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }

    @CacheEvict(value = "profiles", key = "#user.id")
    @Transactional
    public ProfileResponse updateProfile(User user, ProfileRequest request) {
        UserProfile profile = profileRepository.findByUserId(user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));

        profile.setHeadline(request.headline());
        profile.setBio(request.bio());
        profile.setLocation(request.location());
        profile.setCompany(request.company());
        profile.setSkills(request.skills());
        profile.setWebsiteUrl(request.websiteUrl());
        profile.setUpdatedAt(Instant.now());

        UserProfile savedProfile = profileRepository.save(profile);
        index(savedProfile);
        return toResponse(savedProfile);
    }

    public List<ProfileSearchDocument> search(String query) {
        return searchRepository.findByFullNameContainingOrHeadlineContainingOrSkillsContaining(query, query, query);
    }

    private void index(UserProfile profile) {
        User user = profile.getUser();
        try {
            searchRepository.save(new ProfileSearchDocument(
                user.getId(),
                user.getFullName(),
                profile.getHeadline(),
                profile.getBio(),
                profile.getLocation(),
                profile.getCompany(),
                profile.getSkills()
            ));
        } catch (RuntimeException ex) {
            log.warn("Profile indexing skipped for user {}", user.getId(), ex);
        }
    }

    private ProfileResponse toResponse(UserProfile profile) {
        User user = profile.getUser();
        return new ProfileResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            profile.getHeadline(),
            profile.getBio(),
            profile.getLocation(),
            profile.getCompany(),
            profile.getSkills(),
            profile.getWebsiteUrl(),
            profile.getUpdatedAt()
        );
    }
}
