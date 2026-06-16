package com.connectify.connectify.repository;

import com.connectify.connectify.entity.Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConnectionRepository extends JpaRepository<Connection, UUID> {
    Optional<Connection> findByIdAndReceiverId(UUID id, UUID receiverId);

    @Query("""
        select count(c) > 0 from Connection c
        where (c.requester.id = :leftUserId and c.receiver.id = :rightUserId)
           or (c.requester.id = :rightUserId and c.receiver.id = :leftUserId)
        """)
    boolean existsBetweenUsers(UUID leftUserId, UUID rightUserId);

    @Query("""
        select c from Connection c
        where (c.requester.id = :userId or c.receiver.id = :userId)
          and c.status = com.connectify.connectify.entity.ConnectionStatus.ACCEPTED
        """)
    List<Connection> findAcceptedByUserId(UUID userId);
}
