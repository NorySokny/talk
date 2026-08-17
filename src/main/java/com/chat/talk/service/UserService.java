package com.chat.talk.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.chat.talk.dto.SignUpRequest;
import com.chat.talk.dto.UserCreateRequest;
import com.chat.talk.dto.UserDto;
import com.chat.talk.dto.UserUpdateRequest;
import com.chat.talk.exception.ResourceNotFoundException;
import com.chat.talk.model.Role;
import com.chat.talk.model.User;
import com.chat.talk.repository.UserRepository;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${upload.path}")
    private String uploadPath;


    @Autowired
    private RoleService roleService;

    public User create(UserCreateRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());

        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            Set<Role> roles = new HashSet<>();
            for (String roleName : request.getRoles()) {
                Role role = roleService.findByName(roleName);
                if (role == null) {
                    throw new ResourceNotFoundException("Role not found: " + roleName);
                }
                roles.add(role);
            }
            user.setRoles(roles);
        }

        return userRepository.save(user);
    }

    public User createUser(SignUpRequest userSignup) {
        User user = new User();
        user.setEmail(userSignup.getEmail());
        user.setUsername(userSignup.getUsername());
        user.setPassword(passwordEncoder.encode(userSignup.getPassword()));
        user.setPhone(userSignup.getPhone());
        user.setFirstName(userSignup.getFirstName());
        user.setLastName(userSignup.getLastName());

        Role defaultRole = roleService.findByName(com.chat.talk.DefaultUserInitializer.DEFAULT_USER_ROLE);
        if (defaultRole != null) {
            user.setRoles(new HashSet<>(Collections.singletonList(defaultRole)));
        }

        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> {
                    UserDto dto = new UserDto();
                    dto.setId(user.getId());
                    dto.setUsername(user.getUsername());
                    dto.setEmail(user.getEmail());
                    dto.setRoles(
                        user.getRoles()
                            .stream()
                            .map(Role::getName)
                            .collect(Collectors.toSet())
                    );
                    return dto;
                })
                .toList();
    }

    public Page<UserDto> pageList(int pageNumber, int pageSize) {
        Page<User> users = userRepository.findAll(PageRequest.of(pageNumber, pageSize));

        return users.map(user -> {
            UserDto dto = new UserDto();
            dto.setId(user.getId());
            dto.setUsername(user.getUsername());
            dto.setEmail(user.getEmail());
            dto.setFirstName(user.getFirstName());
            dto.setLastName(user.getLastName());
            dto.setPhone(user.getPhone());
            dto.setRoles(
                user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet())
            );
            return dto;
        });
    }

    public User getById(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            return user.get();
        } else {
            throw new ResourceNotFoundException("User not found by id");
        }
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameWithRolesAndPermissions(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
        return new CustomUserPrincipal(user, new ArrayList<>());
    }

    public User update(UserUpdateRequest userUpdateRequest, Long userId) {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (!optionalUser.isPresent()) {
            throw new UsernameNotFoundException("User not found with ID: " + userId);
        }

        User user = optionalUser.get();
        user.setEnabled(userUpdateRequest.getEnabled());

        if (userUpdateRequest.getRoleIds() != null && !userUpdateRequest.getRoleIds().isEmpty()) {
            List<Role> foundRoles = roleService.findRolesByIds(userUpdateRequest.getRoleIds());

            if (foundRoles.isEmpty()) {
                throw new IllegalArgumentException("No roles found for IDs: " + userUpdateRequest.getRoleIds());
            }

            user.getRoles().clear();

            Set<Role> roleSet = new HashSet<>(foundRoles) ;

            user.getRoles().addAll(roleSet);
        }

        return userRepository.save(user);
    }

    public void updateProfileById(Long id, String imagePath) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found by id"));
        String cleanUploadPath = uploadPath.replace("./", "").replace("\\", "/");
        String fullUrl = String.format("%s/%s/%s", baseUrl, cleanUploadPath, imagePath)
                .replaceAll("(?<!:)/{2,}", "/");
        user.setProfileImage(fullUrl);
        userRepository.save(user);
    }

    public String getGreeting(String name) {
        return "Hello, " + name + "!";
    }
}
