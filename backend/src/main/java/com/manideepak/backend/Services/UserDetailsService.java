package com.manideepak.backend.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.manideepak.backend.Models.Users;
import com.manideepak.backend.Repositories.UserRepo;

@Service
public class UserDetailsService implements  org.springframework.security.core.userdetails.UserDetailsService {
    @Autowired
    private UserRepo userRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users users = userRepo.findUserByEmail(username);

        return UserDetailsImp.build(users);
    }


}
