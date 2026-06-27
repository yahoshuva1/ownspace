package com.ownspace.controller;


import com.ownspace.exception.ConversationDoesNotExistException;
import com.ownspace.models.Conversation;
import com.ownspace.models.FindConversationRequest;
import com.ownspace.service.ConversationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/conversation")
public class ConversationController {

    private final ConversationService conversationService;


    @Autowired
    public ConversationController(ConversationService conversationService){
        this.conversationService = conversationService;
    }

    @GetMapping("/")
    List<Conversation> getUsersConversations(@RequestParam(name="userId") Integer userId){
        return conversationService.readAllConversationsWithUser(userId);
    }

    @PostMapping("/")
    public Conversation getOrCreateConversation(@RequestBody FindConversationRequest body){
        return conversationService.readOrCreateConversation(body.getUserIds());
    }

    @ExceptionHandler({ConversationDoesNotExistException.class})
    public ResponseEntity<String> handleConversationDoesNotExistException(){
        return new ResponseEntity<String>("Conversation not found", HttpStatus.NOT_FOUND);
    }
}
