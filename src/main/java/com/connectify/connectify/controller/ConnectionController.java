package com.connectify.connectify.controller;

import com.connectify.connectify.dto.ConnectionResponse;
import com.connectify.connectify.entity.User;
import com.connectify.connectify.security.CurrentUser;
import com.connectify.connectify.service.ConnectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/connections")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;
    private final CurrentUser currentUser;

    @PostMapping("/{receiverId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ConnectionResponse requestConnection(Authentication authentication, @PathVariable UUID receiverId) {
        User requester = currentUser.get(authentication);
        return connectionService.requestConnection(requester, receiverId);
    }

    @PatchMapping("/{connectionId}/accept")
    public ConnectionResponse acceptConnection(Authentication authentication, @PathVariable UUID connectionId) {
        User receiver = currentUser.get(authentication);
        return connectionService.acceptConnection(receiver, connectionId);
    }

    @GetMapping
    public List<ConnectionResponse> myConnections(Authentication authentication) {
        User user = currentUser.get(authentication);
        return connectionService.acceptedConnections(user);
    }
}
