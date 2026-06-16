package com.connectify.connectify.service;

import com.connectify.connectify.entity.User;
import com.connectify.connectify.exception.BusinessRuleException;
import com.connectify.connectify.kafka.ActivityPublisher;
import com.connectify.connectify.repository.ConnectionRepository;
import com.connectify.connectify.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class ConnectionServiceTest {

    @Mock
    private ConnectionRepository connectionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ActivityPublisher activityPublisher;

    @InjectMocks
    private ConnectionService connectionService;

    @Test
    void requestConnectionRejectsSelfConnection() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);

        assertThatThrownBy(() -> connectionService.requestConnection(user, userId))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("You cannot connect with yourself");
    }
}
