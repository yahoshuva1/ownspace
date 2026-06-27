package com.ownspace.models;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor

public class ApplicationUser {

    @Id
    @GeneratedValue(strategy =GenerationType.AUTO)
    @Column(name = "user_id")
    private Integer userId;

    private String firstName;
    private String lastName;
    @Column(unique = true)
    private String email;
    @Column(unique = true)
    private String username;
    @JsonIgnore
    private String password;
    private String phoneNumber;
    private Date dobBirth;

    private boolean enabled;

    @Column(nullable = true)
    @JsonIgnore
    private Long verification;


    @ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(
            name="user_role_junction",
            joinColumns = {@JoinColumn(name="user_id")},
            inverseJoinColumns = {@JoinColumn(name="role_id")}
    )
    private Set<Role> authorities;

    public ApplicationUser(){
        this.authorities = new HashSet<>();
        this.enabled = false;
    }
}
