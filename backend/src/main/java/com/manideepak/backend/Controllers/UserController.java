package com.manideepak.backend.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import com.manideepak.backend.Config.JwtUtils;
import com.manideepak.backend.Services.AuthService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.manideepak.backend.Models.LoginDTO;
import com.manideepak.backend.Models.SignupDTO;
import com.manideepak.backend.Models.Users;

@RestController
@RequestMapping("/auth")
public class UserController {
    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordEncoder passwotdEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/signup")
    public ResponseEntity<?> SignupMethod(@Valid @RequestBody SignupDTO singup) {
        try {
            if (authService.doesUserExist(singup.getEmail())) {
                return ResponseEntity.badRequest().body("Email alredy exist");
            }
            Users user = new Users(singup.getUserName(), singup.getEmail(),
                    passwotdEncoder.encode(singup.getPassword()));
            authService.save_user(user);
            return ResponseEntity.ok().body("User saved Successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> LoginMethod(@Valid @RequestBody LoginDTO login) {
        Authentication authentication;
        try {
            authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(login.getEmail(), login.getPassword()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Given Credentials are wrong: " + e.getMessage());
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwt = jwtUtils.generateTokenFromUsername(userDetails);
        return ResponseEntity.ok().body(jwt);
    }

}
