package com.gdg.sdg.domain.chat.repository;

import com.gdg.sdg.domain.chat.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    /** 세션 내 메시지 전체 — 시간 오름차순 */
    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);

    /** 최근 N개 메시지 (컨텍스트 윈도우용) */
    List<ChatMessage> findTop20BySessionIdOrderByCreatedAtDesc(UUID sessionId);

    long countBySessionId(UUID sessionId);

    void deleteBySessionId(UUID sessionId);
}
