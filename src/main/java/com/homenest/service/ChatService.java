package com.homenest.service;

import com.homenest.entity.Conversation;
import com.homenest.entity.Message;
import com.homenest.entity.Property;
import com.homenest.entity.User;
import com.homenest.repository.ConversationRepository;
import com.homenest.repository.MessageRepository;
import com.homenest.repository.PropertyRepository;
import com.homenest.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ChatService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            PropertyRepository propertyRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public Conversation createConversation(
            Long propertyId, String email) {

        User tenant = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"TENANT".equals(tenant.getRole())) {
            throw new RuntimeException(
                    "Only tenants can start conversations");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new RuntimeException("Property not found"));

        if (!Boolean.TRUE.equals(property.getIsAvailable())) {
            throw new RuntimeException("Property is not available");
        }

        Conversation conversation = new Conversation();
        conversation.setTenant(tenant);
        conversation.setOwner(property.getOwner());
        conversation.setProperty(property);

        return conversationRepository.save(conversation);
    }

    public List<Conversation> getConversations(String email) {
        return conversationRepository
                .findByTenant_EmailOrOwner_Email(email, email);
    }

    public Message sendMessage(
            Long conversationId,
            String messageText,
            String email) {

        Conversation conversation =
                getUserConversation(conversationId, email);

        if (messageText == null || messageText.isBlank()) {
            throw new RuntimeException("Message cannot be empty");
        }

        User sender = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setMessageText(messageText);

        Message savedMessage = messageRepository.save(message);

        String receiverEmail =
                conversation.getTenant().getEmail().equals(email)
                        ? conversation.getOwner().getEmail()
                        : conversation.getTenant().getEmail();

        notificationService.createNotification(
                receiverEmail,
                "You received a new chat message"
        );

        return savedMessage;
    }

    public List<Message> getMessages(
            Long conversationId, String email) {

        getUserConversation(conversationId, email);

        return messageRepository
                .findByConversation_ConversationIdOrderByCreatedAtAsc(
                        conversationId);
    }

    private Conversation getUserConversation(
            Long conversationId, String email) {

        return conversationRepository
                .findByConversationIdAndTenant_EmailOrConversationIdAndOwner_Email(
                        conversationId, email,
                        conversationId, email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Conversation not found or access denied"));
    }
}