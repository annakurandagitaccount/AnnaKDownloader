package com.hopper.urlDownloader.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Service
public class FileService {

    public void createDirIfNotExists(String dirName) throws IOException {
        Path dir = Paths.get(dirName);
        if (Files.notExists(dir)) {
            //create all dirs in path , if it exists it do nothing
            Files.createDirectories(dir);

        }
    }

    //CREate file names from url and add timestamp for files uniqness
    public String getFileName(String url) {
        url = url.trim();
        //  /a/bb/c/file.pdf -> file.pdf.get index from /file.pdf and add 1 to get file name
        url = url.substring(url.lastIndexOf("/") + 1);

        return url;
    }
}
