package com.backend.meal.planner.service.ai;

import com.backend.meal.planner.model.ai.Conversation;
import com.backend.meal.planner.repository.ai.ConversationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;

    public Conversation getOrCreate(String conversationId) {

        if (conversationId == null || conversationId.isBlank()) {

            return conversationRepository.save(new Conversation());
        }

        UUID id = UUID.fromString(conversationId);

        return conversationRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Conversation not found"
                        ));
    }
}