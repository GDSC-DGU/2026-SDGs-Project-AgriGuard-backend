package com.gdg.sdg.domain.chat.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
    name = "chat_messages",
    indexes = {@Index(name = "idx_chat_messages_session_id", columnList = "session_id")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(updatable = false, nullable = false)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "session_id", nullable = false)
  private ChatSession session;

  @Column(nullable = false, length = 10)
  private String role;

  @Column(name = "text", nullable = false, columnDefinition = "TEXT")
  private String text;

  @Builder.Default
  @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT false")
  private Boolean verified = false;

  @Column(length = 255)
  private String source;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;
}
