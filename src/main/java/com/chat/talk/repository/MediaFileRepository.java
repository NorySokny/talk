package com.chat.talk.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chat.talk.model.MediaFile;

public interface MediaFileRepository extends JpaRepository<MediaFile, Long>{

}
