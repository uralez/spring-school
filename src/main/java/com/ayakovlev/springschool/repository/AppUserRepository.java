package com.ayakovlev.springschool.repository;

import com.ayakovlev.springschool.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    Optional<AppUser> findByTelegramId(Long telegramId);
}