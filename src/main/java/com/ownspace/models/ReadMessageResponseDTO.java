package com.ownspace.models;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReadMessageResponseDTO {
    private List<MessageDTO> readMessages;
    private Conversation conversation;
   // private List<Notification> notifications;

    public List<MessageDTO> getReadMessages() {
        return readMessages;
    }

    public void setReadMessages(List<MessageDTO> readMessages) {
        this.readMessages = readMessages;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(Conversation conversation) {
        this.conversation = conversation;
    }

//    public List<Notification> getNotifications() {
//        return notifications;
//    }
//
//    public void setNotifications(List<Notification> notifications) {
//        this.notifications = notifications;
//    }


}
