package com.gdg.sdg.domain.chat.repository;

import com.gdg.sdg.domain.chat.entity.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatSessionRepository extends JpaRepository<ChatSession, UUID> {

    Page<ChatSession> findByUserIdOrderByUpdatedAtDesc(UUID userId, Pageable pageable);

    List<ChatSession> findByUserIdAndTypeOrderByUpdatedAtDesc(UUID userId, String type);

    Optional<ChatSession> findByIdAndUserId(UUID id, UUID userId);

    /** 세션의 마지막 메시지 미리보기 + updatedAt 갱신 */
    @Modifying
    @Query("""
           UPDATE ChatSession cs
           SET cs.lastMessage = :lastMessage,
               cs.updatedAt  = CURRENT_TIMESTAMP
           WHERE cs.id = :id
           """)
    void updateLastMessage(@Param("id") UUID id,
                           @Param("lastMessage") String lastMessage);
}
