package com.ownspace.repositories;


import com.ownspace.models.ApplicationUser;
import com.ownspace.models.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Integer>{
    List<Conversation> findAllByConversationUsersIn(List<ApplicationUser> users);



}
