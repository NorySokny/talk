public // =====================================================
// 1. AUDIT ENTITY
// =====================================================

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Who performed the action
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "username")
    private String username;
    
    @Column(name = "user_ip")
    private String userIp;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    // What action was performed
    @Column(name = "action")
    private String action; // CREATE, UPDATE, DELETE, LOGIN, LOGOUT, etc.
    
    @Column(name = "resource_type")
    private String resourceType; // USER, ROLE, PERMISSION, ORDER, etc.
    
    @Column(name = "resource_id")
    private String resourceId;
    
    @Column(name = "resource_name")
    private String resourceName;
    
    // When it happened
    @Column(name = "timestamp")
    private LocalDateTime timestamp;
    
    // Details of what changed
    @Column(name = "old_values", columnDefinition = "TEXT")
    private String oldValues; // JSON string of old values
    
    @Column(name = "new_values", columnDefinition = "TEXT")  
    private String newValues; // JSON string of new values
    
    // Additional context
    @Column(name = "description")
    private String description;
    
    @Column(name = "success")
    private Boolean success;
    
    @Column(name = "error_message")
    private String errorMessage;
    
    @Column(name = "session_id")
    private String sessionId;
    
    // Constructors
    public AuditLog() {}
    
    public AuditLog(Long userId, String username, String action, String resourceType) {
        this.userId = userId;
        this.username = username;
        this.action = action;
        this.resourceType = resourceType;
        this.timestamp = LocalDateTime.now();
        this.success = true;
    }
    
    // Getters and Setters
    // ... (all getters and setters)
}

// =====================================================
// 2. AUDIT SERVICE
// =====================================================

@Service
@Transactional
public class AuditService {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Log a successful action
     */
    public void logAction(String action, String resourceType, Object resourceId, 
                         Object oldValue, Object newValue, String description) {
        try {
            UserPrincipal currentUser = getCurrentUser();
            HttpServletRequest request = getCurrentRequest();
            
            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(currentUser != null ? currentUser.getId() : null);
            auditLog.setUsername(currentUser != null ? currentUser.getUsername() : "SYSTEM");
            auditLog.setAction(action);
            auditLog.setResourceType(resourceType);
            auditLog.setResourceId(String.valueOf(resourceId));
            auditLog.setTimestamp(LocalDateTime.now());
            auditLog.setSuccess(true);
            auditLog.setDescription(description);
            
            // Set request details
            if (request != null) {
                auditLog.setUserIp(getClientIpAddress(request));
                auditLog.setUserAgent(request.getHeader("User-Agent"));
                auditLog.setSessionId(request.getSession().getId());
            }
            
            // Convert objects to JSON
            if (oldValue != null) {
                auditLog.setOldValues(objectMapper.writeValueAsString(oldValue));
            }
            if (newValue != null) {
                auditLog.setNewValues(objectMapper.writeValueAsString(newValue));
            }
            
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            // Don't fail the main operation if audit fails
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }
    
    /**
     * Log a failed action
     */
    public void logFailedAction(String action, String resourceType, Object resourceId, 
                               String errorMessage, String description) {
        try {
            UserPrincipal currentUser = getCurrentUser();
            HttpServletRequest request = getCurrentRequest();
            
            AuditLog auditLog = new AuditLog();
            auditLog.setUserId(currentUser != null ? currentUser.getId() : null);
            auditLog.setUsername(currentUser != null ? currentUser.getUsername() : "SYSTEM");
            auditLog.setAction(action);
            auditLog.setResourceType(resourceType);
            auditLog.setResourceId(String.valueOf(resourceId));
            auditLog.setTimestamp(LocalDateTime.now());
            auditLog.setSuccess(false);
            auditLog.setErrorMessage(errorMessage);
            auditLog.setDescription(description);
            
            if (request != null) {
                auditLog.setUserIp(getClientIpAddress(request));
                auditLog.setUserAgent(request.getHeader("User-Agent"));
                auditLog.setSessionId(request.getSession().getId());
            }
            
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("Failed to save failed action audit log: " + e.getMessage());
        }
    }
    
    /**
     * Log authentication events (login, logout, failed login)
     */
    public void logAuthEvent(String action, String username, boolean success, String errorMessage) {
        try {
            HttpServletRequest request = getCurrentRequest();
            
            AuditLog auditLog = new AuditLog();
            auditLog.setUsername(username);
            auditLog.setAction(action);
            auditLog.setResourceType("AUTHENTICATION");
            auditLog.setTimestamp(LocalDateTime.now());
            auditLog.setSuccess(success);
            auditLog.setErrorMessage(errorMessage);
            auditLog.setDescription(action + " attempt for user: " + username);
            
            if (request != null) {
                auditLog.setUserIp(getClientIpAddress(request));
                auditLog.setUserAgent(request.getHeader("User-Agent"));
                auditLog.setSessionId(request.getSession().getId());
            }
            
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("Failed to save auth audit log: " + e.getMessage());
        }
    }
    
    // Helper methods
    private UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) authentication.getPrincipal();
        }
        return null;
    }
    
    private HttpServletRequest getCurrentRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes instanceof ServletRequestAttributes) {
            return ((ServletRequestAttributes) requestAttributes).getRequest();
        }
        return null;
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedForHeader = request.getHeader("X-Forwarded-For");
        if (xForwardedForHeader == null) {
            return request.getRemoteAddr();
        } else {
            return xForwardedForHeader.split(",")[0];
        }
    }
}

// =====================================================
// 3. AUDIT REPOSITORY
// =====================================================

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    // Find by user
    List<AuditLog> findByUserIdOrderByTimestampDesc(Long userId);
    List<AuditLog> findByUsernameOrderByTimestampDesc(String username);
    
    // Find by action
    List<AuditLog> findByActionOrderByTimestampDesc(String action);
    
    // Find by resource
    List<AuditLog> findByResourceTypeAndResourceIdOrderByTimestampDesc(String resourceType, String resourceId);
    
    // Find by time range
    List<AuditLog> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime start, LocalDateTime end);
    
    // Find failed actions
    List<AuditLog> findBySuccessFalseOrderByTimestampDesc();
    
    // Find by multiple criteria
    @Query("SELECT a FROM AuditLog a WHERE " +
           "(:userId IS NULL OR a.userId = :userId) AND " +
           "(:action IS NULL OR a.action = :action) AND " +
           "(:resourceType IS NULL OR a.resourceType = :resourceType) AND " +
           "(:success IS NULL OR a.success = :success) AND " +
           "(:startDate IS NULL OR a.timestamp >= :startDate) AND " +
           "(:endDate IS NULL OR a.timestamp <= :endDate) " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findByFilters(@Param("userId") Long userId,
                                @Param("action") String action,
                                @Param("resourceType") String resourceType,
                                @Param("success") Boolean success,
                                @Param("startDate") LocalDateTime startDate,
                                @Param("endDate") LocalDateTime endDate,
                                Pageable pageable);
}

// =====================================================
// 4. AUDIT ANNOTATION
// =====================================================

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    String action();
    String resourceType();
    String description() default "";
    boolean logParameters() default false;
    boolean logReturnValue() default false;
}

// =====================================================
// 5. AUDIT ASPECT (AOP)
// =====================================================

@Aspect
@Component
public class AuditAspect {
    
    @Autowired
    private AuditService auditService;
    
    @Around("@annotation(auditable)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable exception = null;
        
        // Get method parameters
        Object[] args = joinPoint.getArgs();
        String resourceId = extractResourceId(args);
        
        try {
            result = joinPoint.proceed();
            
            // Log successful action
            auditService.logAction(
                auditable.action(),
                auditable.resourceType(),
                resourceId,
                null, // Could extract old value if needed
                auditable.logReturnValue() ? result : null,
                auditable.description()
            );
            
            return result;
            
        } catch (Throwable t) {
            exception = t;
            
            // Log failed action
            auditService.logFailedAction(
                auditable.action(),
                auditable.resourceType(),
                resourceId,
                t.getMessage(),
                "Failed to " + auditable.description()
            );
            
            throw t;
        }
    }
    
    private String extractResourceId(Object[] args) {
        // Try to find ID from method parameters
        for (Object arg : args) {
            if (arg instanceof Long || arg instanceof String) {
                return String.valueOf(arg);
            }
            // Could add more logic to extract ID from complex objects
        }
        return null;
    }
}

// =====================================================
// 6. USAGE IN CONTROLLERS
// =====================================================

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AuditService auditService;
    
    @PostMapping("/users")
    @PreAuthorize("@securityService.hasPermission(authentication, 'USER_CREATE')")
    @Auditable(action = "CREATE", resourceType = "USER", description = "Create new user")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        try {
            User user = userService.createUser(request);
            
            // Manual audit logging with more details
            auditService.logAction("CREATE", "USER", user.getId(), null, user, 
                "User created with username: " + user.getUsername());
            
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to create user");
        }
    }
    
    @PutMapping("/users/{id}")
    @PreAuthorize("@securityService.hasPermission(authentication, 'USER_UPDATE')")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        try {
            // Get old values for audit
            User oldUser = userService.findById(id);
            
            User updatedUser = userService.updateUser(id, request);
            
            // Log the change with old and new values
            auditService.logAction("UPDATE", "USER", id, oldUser, updatedUser, 
                "User updated: " + updatedUser.getUsername());
            
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            auditService.logFailedAction("UPDATE", "USER", id, e.getMessage(), 
                "Failed to update user");
            return ResponseEntity.badRequest().body("Failed to update user");
        }
    }
    
    @DeleteMapping("/users/{id}")
    @PreAuthorize("@securityService.hasPermission(authentication, 'USER_DELETE')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            User user = userService.findById(id);
            userService.deleteUser(id);
            
            auditService.logAction("DELETE", "USER", id, user, null, 
                "User deleted: " + user.getUsername());
            
            return ResponseEntity.ok("User deleted successfully");
        } catch (Exception e) {
            auditService.logFailedAction("DELETE", "USER", id, e.getMessage(), 
                "Failed to delete user");
            return ResponseEntity.badRequest().body("Failed to delete user");
        }
    }
    
    // Permission changes (very important to audit!)
    @PostMapping("/roles/{roleId}/permissions/{permissionId}")
    @PreAuthorize("@securityService.hasPermission(authentication, 'PERMISSION_ASSIGN')")
    public ResponseEntity<?> assignPermissionToRole(@PathVariable Long roleId, 
                                                   @PathVariable Long permissionId) {
        try {
            Role role = roleService.findById(roleId);
            Permission permission = permissionService.findById(permissionId);
            
            roleService.assignPermissionToRole(roleId, permissionId);
            
            auditService.logAction("ASSIGN_PERMISSION", "ROLE", roleId, null, null,
                String.format("Assigned permission '%s' to role '%s'", 
                    permission.getName(), role.getName()));
            
            return ResponseEntity.ok("Permission assigned successfully");
        } catch (Exception e) {
            auditService.logFailedAction("ASSIGN_PERMISSION", "ROLE", roleId, e.getMessage(),
                "Failed to assign permission to role");
            return ResponseEntity.badRequest().body("Failed to assign permission");
        }
    }
}

// =====================================================
// 7. AUDIT QUERY CONTROLLER
// =====================================================

@RestController
@RequestMapping("/api/audit")
@PreAuthorize("@securityService.hasPermission(authentication, 'AUDIT_READ')")
public class AuditController {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    @GetMapping("/logs")
    public ResponseEntity<Page<AuditLog>> getAuditLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) Boolean success,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        
        Page<AuditLog> auditLogs = auditLogRepository.findByFilters(
            userId, action, resourceType, success, startDate, endDate, pageable);
        
        return ResponseEntity.ok(auditLogs);
    }
    
    @GetMapping("/users/{userId}/logs")
    public ResponseEntity<List<AuditLog>> getUserAuditLogs(@PathVariable Long userId) {
        List<AuditLog> logs = auditLogRepository.findByUserIdOrderByTimestampDesc(userId);
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/failed-actions")
    public ResponseEntity<List<AuditLog>> getFailedActions() {
        List<AuditLog> failedActions = auditLogRepository.findBySuccessFalseOrderByTimestampDesc();
        return ResponseEntity.ok(failedActions);
    }
    
    @GetMapping("/resources/{resourceType}/{resourceId}/logs")
    public ResponseEntity<List<AuditLog>> getResourceAuditLogs(
            @PathVariable String resourceType, 
            @PathVariable String resourceId) {
        List<AuditLog> logs = auditLogRepository
            .findByResourceTypeAndResourceIdOrderByTimestampDesc(resourceType, resourceId);
        return ResponseEntity.ok(logs);
    }
}

// =====================================================
// 8. AUTHENTICATION EVENT LISTENER
// =====================================================

@Component
public class AuthenticationEventListener {
    
    @Autowired
    private AuditService auditService;
    
    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();
        auditService.logAuthEvent("LOGIN", username, true, null);
    }
    
    @EventListener
    public void onAuthenticationFailure(AbstractAuthenticationFailureEvent event) {
        String username = event.getAuthentication().getName();
        String errorMessage = event.getException().getMessage();
        auditService.logAuthEvent("LOGIN_FAILED", username, false, errorMessage);
    }
    
    @EventListener
    public void onLogout(SessionDestroyedEvent event) {
        // Get user from security context before session is destroyed
        for (SecurityContext securityContext : event.getSecurityContexts()) {
            Authentication authentication = securityContext.getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                String username = authentication.getName();
                auditService.logAuthEvent("LOGOUT", username, true, null);
            }
        }
    }
} {
    
}
