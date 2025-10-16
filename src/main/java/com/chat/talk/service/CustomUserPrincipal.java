package com.chat.talk.service;

import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.chat.talk.model.User;

import lombok.AllArgsConstructor;

// @AllArgsConstructor
// public class CustomUserPrincipal implements UserDetails {

//     private User user;
    
//     @Override
//     public Collection<? extends GrantedAuthority> getAuthorities() {
//         // return user.getRoles().stream()
//         //     .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
//         //     .collect(Collectors.toList());
//         return new ArrayList<>();
//     }


//     @Override
//     public String getPassword() {
//         return user.getPassword();
//     }

//     @Override
//     public String getUsername() {
//         return user.getUsername();
//     }
    
//     @Override
//     public boolean isAccountNonExpired() { return true; }
    
//     @Override
//     public boolean isAccountNonLocked() { return true; }
    
//     @Override
//     public boolean isCredentialsNonExpired() { return true; }
    
//     @Override
//     public boolean isEnabled() { return user.isEnabled(); }
    
//     public User getUser() { return user; }

// }

@AllArgsConstructor
public class CustomUserPrincipal implements UserDetails {

    private User user;
    
    private Collection<? extends GrantedAuthority> authorities;

    // Factory method to create from User entity (for UserDetailsService)
    // public static CustomUserPrincipal create(User user) {
    //     List<GrantedAuthority> authorities = new ArrayList<>();
    //     // List<GrantedAuthority> authorities = user.getRoles().stream()
    //     //         .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().name()))
    //     //         .collect(Collectors.toList());
    //     return 

    // }
    
    // Factory method to create from JWT claims (for JWT filter)
    // public static CustomUserPrincipal createFromJwt(Long id, String username, String email, Collection<? extends GrantedAuthority> authorities) {
    //     return new CustomUserPrincipal(id, username, email, null, authorities);
    // }
    
    // UserDetails interface methods

    public Long getId() {
        return user.getId();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        authorities = user.getRoles().stream()
            .flatMap(role -> role.getPermissions().stream())
            .map(permission -> (GrantedAuthority) () -> permission.getKey())
            .collect(Collectors.toSet());
        System.out.println("Authorities: " + authorities);
        return authorities;
    }
    
    @Override
    public String getPassword() {
        return user.getPassword();
    }
    
    @Override
    public String getUsername() {
        return user.getUsername();
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return true;
    }
    
    // Utility methods
    public boolean hasRole(String roleName) {
        return authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_" + roleName));
    }
    
    public boolean hasAuthority(String authority) {
        return authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals(authority));
    }
    
    // @Override
    // public boolean equals(Object o) {
    //     if (this == o) return true;
    //     if (o == null || getClass() != o.getClass()) return false;
    //     CustomUserPrincipal that = (CustomUserPrincipal) o;
    //     return Objects.equals(user.id, that.id);
    // }
    
    // @Override
    // public int hashCode() {
    //     return Objects.hash(id);
    // }
}