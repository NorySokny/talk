package com.chat.talk.model;

import java.util.Collection;
import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @ManyToMany
    @JoinTable(name="role_permissions",
        joinColumns=
            @JoinColumn(name="role_id", referencedColumnName="id"),
        inverseJoinColumns=
            @JoinColumn(name="permission_id", referencedColumnName="code")
        )
    private Set<Permission> permissions;

    @ManyToMany(mappedBy = "roles")
    private Collection<User> users;
}
