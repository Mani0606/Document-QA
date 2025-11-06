package com.manideepak.backend.Models;


import com.drew.lang.annotations.NotNull;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Books {
    

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int Id;

    @NotBlank
    @NotNull
    private String BookName;

    @JoinColumn(name = "users.id")
    private int user_id;
    public Books(String BookName, int user_id) {
        this.BookName = BookName;
        this.user_id = user_id;
    }
}
