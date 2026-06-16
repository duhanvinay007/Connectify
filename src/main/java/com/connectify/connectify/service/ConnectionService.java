package com.connectify.connectify.service;

import com.connectify.connectify.dto.ConnectionResponse;
import com.connectify.connectify.entity.Connection;
import com.connectify.connectify.entity.ConnectionStatus;
import com.connectify.connectify.entity.User;
import com.connectify.connectify.exception.BusinessRuleException;
import com.connectify.connectify.exception.ResourceNotFoundException;
import com.connectify.connectify.kafka.ActivityEvent;
import com.connectify.connectify.kafka.ActivityPublisher;
import com.connectify.connectify.repository.ConnectionRepository;
import com.connectify.connectify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConnectionService {

    private final ConnectionRepository connectionRepository;
    private final UserRepository userRepository;
    private final ActivityPublisher activityPublisher;

    @Transactional
    public ConnectionResponse requestConnection(User requester, UUID receiverId) {
        if (requester.getId().equals(receiverId)) {
            throw new BusinessRuleException("You cannot connect with yourself");
        }
        if (connectionRepository.existsBetweenUsers(requester.getId(), receiverId)) {
            throw new BusinessRuleException("Connection request already exists");
        }

        User receiver = userRepository.findById(receiverId)
            .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        Connection connection = new Connection();
        connection.setRequester(requester);
        connection.setReceiver(receiver);
        Connection savedConnection = connectionRepository.save(connection);
        activityPublisher.publish(new ActivityEvent(requester.getId(), "CONNECTION_REQUESTED", receiverId, Instant.now()));
        return toResponse(savedConnection);
    }

    @Transactional
    public ConnectionResponse acceptConnection(User receiver, UUID connectionId) {
        Connection connection = connectionRepository.findByIdAndReceiverId(connectionId, receiver.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Connection request not found"));

        connection.setStatus(ConnectionStatus.ACCEPTED);
        Connection savedConnection = connectionRepository.save(connection);
        activityPublisher.publish(new ActivityEvent(receiver.getId(), "CONNECTION_ACCEPTED", savedConnection.getRequester().getId(), Instant.now()));
        return toResponse(savedConnection);
    }

    @Transactional(readOnly = true)
    public List<ConnectionResponse> acceptedConnections(User user) {
        return connectionRepository.findAcceptedByUserId(user.getId()).stream()
            .map(this::toResponse)
            .toList();
    }

    private ConnectionResponse toResponse(Connection connection) {
        return new ConnectionResponse(
            connection.getId(),
            connection.getRequester().getId(),
            connection.getReceiver().getId(),
            connection.getStatus(),
            connection.getCreatedAt()
        );
    }
}
