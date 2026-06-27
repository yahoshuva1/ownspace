package com.ownspace.repositories;


import com.ownspace.models.MessageReaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageReactionRepository extends JpaRepository<MessageReaction, Integer>{
}

