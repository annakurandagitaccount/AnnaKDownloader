package com.hopper.urlDownloader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hopper.urlDownloader.config.DownloadConfiguration;
import com.hopper.urlDownloader.service.DownloaderService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.Executors;

import static java.lang.Thread.sleep;

@SpringBootTest
class UrlDownloaderApplicationTests {

//	@Test
//	void contextLoads() {
//	}

    private final static int PORT = 8087;
    private final static String DIR = "downloads_repository";

    @Autowired
    private DownloaderService downloaderService;

    private static HttpServer httpServer;

    private static String f1Name = "urlFile1.txt";
    private static String f2Name = "urlFile2.txt";
    private static String f3name = "urlFile3.txt";
    private static String url1 =  "http://localhost:" + PORT + "/"+f1Name;
    private static String url_bad =  "http://localhost:" + PORT + "/"+f2Name;
    private static String url3 =  "http://localhost:" + PORT + "/"+f3name;


    @BeforeAll
    public static void initHttpServer() throws Exception {
        String f_ok = "This file response downlowd code 200";
        String f_ok_long = "This file response downlowd code 200 with delay";
        String f_bad = "This file response downlowd bad response";
        httpServer = HttpServer.create(new InetSocketAddress(PORT), 0);
        httpServer.createContext("/"+f1Name, exchange -> {
            byte[] response = f_ok.getBytes();
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(response);
            }


        });

        httpServer.createContext("/"+f2Name, exchange -> {
            byte[] response = f_bad.getBytes();
            exchange.sendResponseHeaders(500, response.length);
            exchange.close();


        });

        httpServer.createContext("/"+f3name, exchange -> {
            //do some delay
            try {
                sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            byte[] response = f_ok_long.getBytes();
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(response);
            }


        });
        httpServer.setExecutor(Executors.newFixedThreadPool(4));
        httpServer.start();

    }

    @Test
    public void downloadFilesTest() throws IOException {
        DownloadConfiguration downloadConfiguration = new DownloadConfiguration();
        downloadConfiguration.setUrls(List.of(
                url1, url_bad,url3
        ));
        downloadConfiguration.setMaxConcurrentDownloads(2);
        downloadConfiguration.setMaxDownloadTimePerUrlMillis(5000);
        downloadConfiguration.setOutputDirectory(DIR);

        File configFile = File.createTempFile("config", ".json");
        try (FileWriter fw = new FileWriter(configFile)) {
            new ObjectMapper().writeValue(fw, downloadConfiguration);


        }

        downloaderService.run(configFile.getAbsolutePath());
        Assertions.assertTrue(Files.exists(Paths.get(DIR,f1Name)), f1Name);
        Assertions.assertTrue(Files.exists(Paths.get(DIR,f3name)), f3name);
        Assertions.assertFalse(Files.exists(Paths.get(DIR,f2Name)), f2Name);


    }


    @BeforeEach
    public void init() throws IOException {
        Files.createDirectories(Paths.get(DIR));
        Files.walk(Paths.get(DIR)).map(Path::toFile).forEach(File::delete);
    }

    @AfterAll
    public static void stopAll() {
        httpServer.stop(0);
    }
}
