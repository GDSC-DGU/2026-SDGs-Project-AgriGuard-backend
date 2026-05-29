package com.gdg.sdg.domain.chat;

import static org.assertj.core.api.Assertions.assertThat;

import com.gdg.sdg.domain.chat.entity.ChatMessage;
import com.gdg.sdg.domain.chat.entity.ChatSession;
import com.gdg.sdg.domain.chat.repository.ChatMessageRepository;
import com.gdg.sdg.domain.chat.repository.ChatSessionRepository;
import com.gdg.sdg.domain.user.entity.User;
import com.gdg.sdg.domain.user.repository.UserRepository;
import com.gdg.sdg.integration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class ChatMessageRepositoryIntegrationTest extends BaseIntegrationTest {

  @Autowired private ChatMessageRepository chatMessageRepository;
  @Autowired private ChatSessionRepository chatSessionRepository;
  @Autowired private UserRepository userRepository;

  @Test
  void save_withTextField() {
    User user =
        User.builder().email("chat@example.com").passwordHash("hashed").name("테스트 유저").build();
    userRepository.saveAndFlush(user);

    ChatSession session = ChatSession.builder().user(user).type("free").title("테스트 세션").build();
    chatSessionRepository.saveAndFlush(session);

    ChatMessage message =
        ChatMessage.builder().session(session).role("user").text("고추 잎이 누렇게 변했어요").build();

    ChatMessage saved = chatMessageRepository.save(message);
    chatMessageRepository.flush();

    ChatMessage found = chatMessageRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getText()).isEqualTo("고추 잎이 누렇게 변했어요");
    assertThat(found.getRole()).isEqualTo("user");
  }
}
