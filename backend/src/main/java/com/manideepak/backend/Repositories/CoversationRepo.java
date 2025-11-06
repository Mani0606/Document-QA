package com.manideepak.backend.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manideepak.backend.Models.Coversation;

@Repository
public interface CoversationRepo extends JpaRepository<Coversation,String>{

}
