package com.manideepak.backend.Models;


import jakarta.persistence.Id;

import com.drew.lang.annotations.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "Users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Email") // Only make email unique
})
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @NotBlank
    @Email
    @Column(name = "Email")
    private String Email;

    @NotNull
    @NotBlank
    @Size(min = 4, max = 10)
    @Column(name = "Username")
    private String Username;

    @NotBlank
    @NotNull
    @JsonIgnore
    @Column(name = "Password")
    private String Password;

    public Users(String Username, String Email, String Password) {
        this.Email = Email;
        this.Username = Username;
        this.Password = Password;
    }
}
