package com.chat.talk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.chat.talk.model.Permission;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, String> {
    Permission findByKey(String key);

    boolean existsByKey(String key);
}
