package com.barber.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "barber")
@Getter
@Setter
public class Barber extends Auditable<String> {
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "level")
    private String level;

    @Column(name = "phone")
    private String phone;
}
