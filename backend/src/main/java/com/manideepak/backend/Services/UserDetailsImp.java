package com.manideepak.backend.Services;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.manideepak.backend.Models.Users;

import lombok.*;

@Service
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDetailsImp implements UserDetails {

    private String Username;
    private  String Email;
    private String Password;

    public static UserDetailsImp build(Users user){
        return new UserDetailsImp(user.getUsername(),user.getEmail(),user.getPassword());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return this.Password;
    }

    @Override
    public String getUsername() {
        return this.Email;
    }
}