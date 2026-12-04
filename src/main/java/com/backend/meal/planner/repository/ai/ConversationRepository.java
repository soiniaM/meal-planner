package com.backend.meal.planner.repository.ai;

import com.backend.meal.planner.model.ai.Conversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;


public interface ConversationRepository
        extends JpaRepository<Conversation, UUID> {
}