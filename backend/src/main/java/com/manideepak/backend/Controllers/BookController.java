package com.manideepak.backend.Controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.manideepak.backend.Services.BooksService;
import com.manideepak.backend.Services.UserDetailsImp;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/books")
public class BookController {
    @Autowired
    private BooksService booksService;

    

    @PostMapping("/upload")
    public ResponseEntity<?> UploadBook(MultipartFile file, @AuthenticationPrincipal UserDetailsImp user) {
       try {
        String result = booksService.save_file(file, user.getEmail());
        if(result=="ok"){
            return ResponseEntity.ok().body("The Data has been saved");
        }
        return ResponseEntity.badRequest().body("Something went wrong");
       } catch (Exception e) {
        return ResponseEntity.badRequest().body(e);
       }
    }

    @GetMapping("path/{bookID}/{CovnID}")
    public String BookConversation(@RequestParam String param ,  @AuthenticationPrincipal UserDetailsImp user,@PathVariable int bookID,@PathVariable("CovnID")String CovnID) {
        return booksService.Coversation(param, user.getEmail(), bookID,CovnID);
    }

    @GetMapping("/newConv")
    public ResponseEntity<?> NewCoversation(@AuthenticationPrincipal UserDetailsImp user) {
        String result = booksService.NewCoversation(user.getEmail());
        if(result == "failed"){
            return ResponseEntity.badRequest().body("Failed");
        }
        return ResponseEntity.ok().body(result);
    }
    
}
