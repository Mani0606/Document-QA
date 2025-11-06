package com.manideepak.backend.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.manideepak.backend.Models.Users;

@Repository
public interface UserRepo extends JpaRepository<Users, Integer>{

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM Users u WHERE u.Email = :email")
    boolean doesEmailExist(@Param("email") String email);

    // Custom query for finding user by email
    @Query("SELECT u FROM Users u WHERE u.Email = :email")
    Users findUserByEmail(@Param("email") String email);

}
