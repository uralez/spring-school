package com.ayakovlev.springschool.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "material")
@Getter
@Setter
public class Material extends BaseEntity {

    private String url;
    private String comment;
}