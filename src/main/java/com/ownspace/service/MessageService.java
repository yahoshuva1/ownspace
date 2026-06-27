package com.ownspace.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.ownspace.exception.InvalidMessageException;
import com.ownspace.exception.MessageDoesNotExistException;
import com.ownspace.exception.UnableToCreateMessageException;
import com.ownspace.models.*;
import com.ownspace.repositories.MessageReactionRepository;
import com.ownspace.repositories.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messageRepository;
    private final MessageReactionRepository messageReactionRepository;
 //   private final ImageService imageService;
 //   private final NotificationService notificationService;
    private final UserService userService;
    private final ConversationService conversationService;

//    @Autowired
//    public MessageService(MessageRepository messageRepository, MessageReactionRepository messageReactionRepository,
//                         UserService userService,
//                          ConversationService conversationService) {
//        this.messageRepository = messageRepository;
//        this.messageReactionRepository = messageReactionRepository;
//        this.imageService = imageService;
//        this.notificationService = notificationService;
//        this.userService = userService;
//        this.conversationService = conversationService;
//    }

    @Autowired
    public MessageService(MessageRepository messageRepository, MessageReactionRepository messageReactionRepository,
                      UserService userService,
                          ConversationService conversationService) {
        this.messageRepository = messageRepository;
        this.messageReactionRepository = messageReactionRepository;
        this.userService = userService;
        this.conversationService = conversationService;
    }

//    public Message createMessage(String messagePayload, List<MultipartFile> files) {
//        Message message;
//        String messageImage = "";
//
//        try {
//            ObjectMapper objectMapper = new ObjectMapper();
//            CreateMessageDTO dto = objectMapper.readValue(messagePayload, CreateMessageDTO.class);
//
//            boolean isUserInConversation = dto.getConversation().getConversationUsers().stream()
//                    .map(ApplicationUser::getUserId)
//                    .collect(Collectors.toList())
//                    .contains(dto.getSentBy().getUserId());
//
//            if (!isUserInConversation) {
//                throw new InvalidMessageException();
//            }
//
//            if (dto.getGifUrl() != null) {
//                messageImage = imageService.saveGifFromMessage(dto.getGifUrl());
//            }
//
//            if (files != null && !files.isEmpty() && !files.get(0).isEmpty()) {
//                Image savedImage = imageService.uploadImage(files.get(0), "msg");
//                messageImage = savedImage.getImageUrl();
//            }
//
//            message = (messageImage.isEmpty())
//                    ? new Message(dto.getMessageType(), dto.getSentBy(), dto.getConversation(), dto.getText())
//                    : new Message(dto.getMessageType(), dto.getSentBy(), dto.getConversation(), dto.getText(), messageImage);
//
//            message = messageRepository.save(message);
//
//            List<ApplicationUser> notificationList = message.getConversation().getConversationUsers()
//                    .stream()
//                    .filter(user -> !user.getUserId().equals(dto.getSentBy().getUserId()))
//                    .collect(Collectors.toList());
//
//            notificationService.createAndSendMessageNotifications(notificationList, message.getSentBy(), message);
//
//            return message;
//        } catch (InvalidMessageException e) {
//            throw e;
//        } catch (Exception e) {
//            throw new UnableToCreateMessageException();
//        }
//    }

    public Message createMessage(String messagePayload, List<MultipartFile> files) {

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            CreateMessageDTO dto =
                    objectMapper.readValue(messagePayload, CreateMessageDTO.class);

            ApplicationUser sender =
                    userService.getUserById(dto.getSentById());

            Conversation conversation =
                    conversationService.findById(dto.getConversationId());

            boolean isUserInConversation =
                    conversation.getConversationUsers()
                            .stream()
                            .map(ApplicationUser::getUserId)
                            .toList()
                            .contains(dto.getSentById());

            if (!isUserInConversation) {
                throw new InvalidMessageException();
            }

            String messageImage = "";

//            if (dto.getGifUrl() != null) {
//                messageImage = imageService.saveGifFromMessage(dto.getGifUrl());
//            }
//
//            if (files != null && !files.isEmpty() && !files.get(0).isEmpty()) {
//                Image savedImage = imageService.uploadImage(files.get(0), "msg");
//                messageImage = savedImage.getImageUrl();
//            }

            Message message;

            if (messageImage.isEmpty()) {
                message = new Message(
                        dto.getMessageType(),
                        sender,
                        conversation,
                        dto.getText()
                );
            } else {
                message = new Message(
                        dto.getMessageType(),
                        sender,
                        conversation,
                        dto.getText(),
                        messageImage
                );
            }

            message = messageRepository.save(message);

//            List<ApplicationUser> notificationList =
//                    conversation.getConversationUsers()
//                            .stream()
//                            .filter(user -> !user.getUserId().equals(sender.getUserId()))
//                            .toList();

//            notificationService.createAndSendMessageNotifications(
//                    notificationList,
//                    sender,
//                    message
            //);

            return message;

        } catch (InvalidMessageException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace(); // IMPORTANT for debugging
            throw new UnableToCreateMessageException();
        }
    }

    public Message createReply(String messagePayload, List<MultipartFile> files, String replyTo) {
        Integer replyToId = Integer.parseInt(replyTo);
        Message replyToMessage = messageRepository.findById(replyToId)
                .orElseThrow(MessageDoesNotExistException::new);
        Message message = this.createMessage(messagePayload, files);

        message.setReplyTo(replyToMessage);
        message.setMessageType(MessageType.REPLY);

        return messageRepository.save(message);
    }

    public ReadMessageResponseDTO readMessages(Integer userId, Integer conversationId) {
        ApplicationUser user = userService.getUserById(userId);
        Conversation conversation = conversationService.findById(conversationId);

        List<Message> messagesToRead = conversation.getConversationMessage()
                .stream()
                .filter(message -> !message.getSeenBy().contains(user) &&
                        !message.getSentBy().getUserId().equals(userId))
                .map(message -> {
                    message.getSeenBy().add(user);
                    return message;
                })
                .collect(Collectors.toList());

   //     List<Notification> notifications = notificationService.readMessageNotifications(messagesToRead, user);

        messagesToRead = messageRepository.saveAll(messagesToRead);
        List<MessageDTO> readMessagesDTO = messagesToRead.stream()
                .map(MessageDTO::new)
                .collect(Collectors.toList());

        conversation = conversationService.findById(conversationId);

     //   return new ReadMessageResponseDTO(readMessagesDTO, conversation, notifications);
        return new ReadMessageResponseDTO(readMessagesDTO, conversation);

    }

    public Message reactToMessage(ApplicationUser user, Integer messageId, String reaction) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(MessageDoesNotExistException::new);

        Set<MessageReaction> reactions = message.getReactions();
        Optional<MessageReaction> currentReaction = reactions.stream()
                .filter(r -> r.getReactionUser().getUserId().equals(user.getUserId()))
                .findFirst();

        if (currentReaction.isPresent()) {
            MessageReaction currentMessageReaction = currentReaction.get();
            reactions.remove(currentMessageReaction);
            messageReactionRepository.delete(currentMessageReaction);

            if (!currentMessageReaction.getReaction().equals(reaction)) {
                MessageReaction newReaction = messageReactionRepository.save(new MessageReaction(user, reaction));
                reactions.add(newReaction);
            }
        } else {
            MessageReaction newReaction = messageReactionRepository.save(new MessageReaction(user, reaction));
            reactions.add(newReaction);
        }

        message.setReactions(reactions);
        return messageRepository.save(message);
    }

    public Message hideMessageForUser(ApplicationUser user, Integer messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(MessageDoesNotExistException::new);

        if (message.getHiddenBy().add(user)) {
            return messageRepository.save(message);
        }
        return message;
    }
}