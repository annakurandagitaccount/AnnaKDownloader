package com.hopper.urlDownloader;

import com.hopper.urlDownloader.service.DownloaderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Slf4j
public class UrlDownloaderApplication implements CommandLineRunner {
	@Autowired
	private DownloaderService downloaderService;

	public static void main(String[] args) {
		SpringApplication.run(UrlDownloaderApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		if (args.length == 0) {
			log.error("No configuration file provided. Please provide the path to the config JSON.");
			return;
		}
	    downloaderService.run( args[0]);
	}
}
