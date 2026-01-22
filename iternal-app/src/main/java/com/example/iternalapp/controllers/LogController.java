package com.example.iternalapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

import com.example.iternalapp.service.FileService;

@RestController
@RequestMapping("/internal/logs")
public class LogController {
    private final FileService fileService;

    @Autowired
    public LogController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<?> save(@RequestBody String text) throws IOException {
        fileService.save(text);
        return ResponseEntity.ok().build();
    }
}

