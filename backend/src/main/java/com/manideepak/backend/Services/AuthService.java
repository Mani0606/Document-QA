package com.manideepak.backend.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.manideepak.backend.Models.Users;
import com.manideepak.backend.Repositories.UserRepo;

@Service
public class AuthService {

    @Autowired
    private UserRepo userRepo;

    public boolean doesUserExist(String Email){
        return (boolean) userRepo.doesEmailExist(Email);
    }
    
    public void save_user(Users user){
        userRepo.save(user);
    }
}
