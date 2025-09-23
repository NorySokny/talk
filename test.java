public // 1. WebSocket Configuration
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable simple broker for destinations prefixed with "/topic" and "/queue"
        config.enableSimpleBroker("/topic", "/queue");
        // Set prefix for messages FROM client TO server
        config.setApplicationDestinationPrefixes("/app");
        // Set prefix for user-specific destinations
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register STOMP endpoint
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // Add JWT authentication interceptor
        registration.interceptors(new JwtChannelInterceptor(jwtTokenProvider));
    }
}

// 2. JWT Channel Interceptor for WebSocket Authentication
@Component
public class JwtChannelInterceptor implements ChannelInterceptor {
    
    private final JwtTokenProvider jwtTokenProvider;
    
    public JwtChannelInterceptor(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            // Get token from headers
            String token = accessor.getFirstNativeHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                
                if (jwtTokenProvider.validateToken(token)) {
                    String username = jwtTokenProvider.getUsernameFromToken(token);
                    
                    // Set user in the accessor
                    accessor.setUser(() -> username);
                }
            }
        }
        
        return message;
    }
}

// 3. Chat Message Model
@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String content;
    
    @Column(nullable = false)
    private String sender;
    
    @Column(nullable = false)
    private String recipient;
    
    @CreationTimestamp
    private LocalDateTime timestamp;
    
    @Enumerated(EnumType.STRING)
    private MessageType type = MessageType.CHAT;
    
    // Constructors, getters, setters
    public ChatMessage() {}
    
    public ChatMessage(String content, String sender, String recipient, MessageType type) {
        this.content = content;
        this.sender = sender;
        this.recipient = recipient;
        this.type = type;
    }
    
    // Getters and setters...
}

// 4. Message Type Enum
public enum MessageType {
    CHAT, JOIN, LEAVE
}

// 5. Chat Controller
@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;

    // Send private message
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessage chatMessage, Principal principal) {
        // Set sender from authenticated user
        chatMessage.setSender(principal.getName());
        
        System.out.println("Message from: " + chatMessage.getSender() + " to: " + chatMessage.getRecipient());
        
        // Save message to database
        chatMessageRepository.save(chatMessage);
        
        // Send to recipient
        messagingTemplate.convertAndSendToUser(
            chatMessage.getRecipient(), 
            "/queue/messages", 
            chatMessage
        );
        
        System.out.println("Sent to recipient: " + chatMessage.getRecipient());
        
        // Also send to sender for confirmation (so they see their own message)
        messagingTemplate.convertAndSendToUser(
            chatMessage.getSender(), 
            "/queue/messages", 
            chatMessage
        );
        
        System.out.println("Sent to sender: " + chatMessage.getSender());
    }
    
    // Get chat history
    @MessageMapping("/chat.getHistory")
    public void getChatHistory(@Payload Map<String, String> request, Principal principal) {
        String otherUser = request.get("otherUser");
        String currentUser = principal.getName();
        
        // Get messages between two users
        List<ChatMessage> messages = chatMessageRepository
            .findMessagesBetweenUsers(currentUser, otherUser);
        
        messagingTemplate.convertAndSendToUser(
            currentUser,
            "/queue/history",
            messages
        );
    }
    
    // Handle user connection
    @MessageMapping("/chat.addUser")
    public void addUser(@Payload ChatMessage chatMessage, 
                       SimpMessageHeaderAccessor headerAccessor,
                       Principal principal) {
        
        String username = principal.getName();
        headerAccessor.getSessionAttributes().put("username", username);
        
        // Notify user is online (optional)
        chatMessage.setType(MessageType.JOIN);
        chatMessage.setSender(username);
        
        messagingTemplate.convertAndSend("/topic/public", chatMessage);
    }
}

// 6. Chat Message Repository
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    @Query("SELECT c FROM ChatMessage c WHERE " +
           "(c.sender = :user1 AND c.recipient = :user2) OR " +
           "(c.sender = :user2 AND c.recipient = :user1) " +
           "ORDER BY c.timestamp ASC")
    List<ChatMessage> findMessagesBetweenUsers(@Param("user1") String user1, 
                                             @Param("user2") String user2);
    
    @Query("SELECT c FROM ChatMessage c WHERE " +
           "(c.sender = :user1 AND c.recipient = :user2) OR " +
           "(c.sender = :user2 AND c.recipient = :user1) " +
           "ORDER BY c.timestamp DESC")
    Page<ChatMessage> findMessagesBetweenUsersWithPagination(
        @Param("user1") String user1, 
        @Param("user2") String user2, 
        Pageable pageable);
}

// 7. WebSocket Event Listener (Optional - for connection handling)
@Component
public class WebSocketEventListener {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventListener.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        logger.info("Received a new web socket connection");
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = (String) headerAccessor.getSessionAttributes().get("username");
        
        if(username != null) {
            logger.info("User Disconnected: " + username);
            
            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setType(MessageType.LEAVE);
            chatMessage.setSender(username);
            
            messagingTemplate.convertAndSend("/topic/public", chatMessage);
        }
    }
} {
    
}
