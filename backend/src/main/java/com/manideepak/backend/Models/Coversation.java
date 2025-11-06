package com.manideepak.backend.Models;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Coversation {

    @JoinColumn(name = "users.id")
    private int user_id;

    @NotBlank
    @NotNull
    @Id
    private String coversation_id;

    public Coversation(int user_id){
        this.user_id = user_id;
        this.coversation_id = UUID.randomUUID().toString();  
    }
}
