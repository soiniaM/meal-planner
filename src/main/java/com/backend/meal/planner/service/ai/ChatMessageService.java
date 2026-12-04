package com.backend.meal.planner.service.ai;

import com.backend.meal.planner.dto.MessageRole;
import com.backend.meal.planner.model.ai.ChatMessage;
import com.backend.meal.planner.model.ai.Conversation;
import com.backend.meal.planner.repository.ai.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;

    public List<ChatMessage> getHistory(UUID conversationId) {

        return chatMessageRepository
                .findByConversationIdOrderByCreatedAtAsc(
                        conversationId
                );
    }

    public void saveMessage(
            Conversation conversation,
            MessageRole role,
            String content) {

        ChatMessage message = new ChatMessage();

        message.setConversation(conversation);
        message.setRole(role);
        message.setContent(content);

        chatMessageRepository.save(message);
    }
}