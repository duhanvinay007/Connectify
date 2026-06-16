package com.connectify.connectify.controller;

import com.connectify.connectify.dto.ProfileRequest;
import com.connectify.connectify.dto.ProfileResponse;
import com.connectify.connectify.entity.ProfileSearchDocument;
import com.connectify.connectify.entity.User;
import com.connectify.connectify.security.CurrentUser;
import com.connectify.connectify.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final CurrentUser currentUser;

    @GetMapping("/{userId}")
    public ProfileResponse getProfile(@PathVariable UUID userId) {
        return profileService.getProfile(userId);
    }

    @PutMapping("/me")
    public ProfileResponse updateMe(Authentication authentication, @Valid @RequestBody ProfileRequest request) {
        User user = currentUser.get(authentication);
        return profileService.updateProfile(user, request);
    }

    @GetMapping("/search")
    public List<ProfileSearchDocument> search(@RequestParam String q) {
        return profileService.search(q);
    }
}
