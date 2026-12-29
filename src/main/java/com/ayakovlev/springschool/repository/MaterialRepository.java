package com.ayakovlev.springschool.repository;

import com.ayakovlev.springschool.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    Optional<Material> findByUrl(String url);
}