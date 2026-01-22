package com.example.iternalapp.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Service
public class FileService {

    private static final Path FILE_PATH = Path.of("/data/output.txt");

    public void save(String text) throws IOException {
        Files.createDirectories(FILE_PATH.getParent());
        String line = "[" + java.time.LocalDateTime.now() + "] " + text;
        Files.writeString(FILE_PATH, line + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
