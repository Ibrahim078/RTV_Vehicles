package com.example.demo;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin("*")
public class ContactController {

    private final ContactService service;

    public ContactController(ContactService service) {
        this.service = service;
    }

    @PostMapping("/save")
    public Contact saveContact(@RequestBody ContactDTO contactDTO) {
        return service.saveMessage(contactDTO);
    }
}
