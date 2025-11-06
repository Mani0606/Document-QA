package com.manideepak.backend.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manideepak.backend.Models.Books;

@Repository
public interface BooksRepo extends JpaRepository<Books,Integer> {

}
