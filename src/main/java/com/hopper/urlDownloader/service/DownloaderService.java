package com.hopper.urlDownloader.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hopper.urlDownloader.config.DownloadConfiguration;
import com.hopper.urlDownloader.entities.DownloadResult;
import com.hopper.urlDownloader.task.DownloadTask;
import com.hopper.urlDownloader.validators.DownloadConfigurationValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DownloaderService {
    private ObjectMapper objectMapper = new ObjectMapper();
    private ExecutorService executorService;
    @Autowired
    private DownloadConfigurationValidator downloadConfigurationValidator;
    @Autowired
    private FileService fileService;

    public void run(String configFilePath) {
        long globalRunTimeDownload = System.currentTimeMillis();
        long onlyDownLoadsTimes=0;
        try {
            Path path = Paths.get(configFilePath);
            DownloadConfiguration config = objectMapper.readValue(Files.newBufferedReader(path), DownloadConfiguration.class);
            downloadConfigurationValidator.validate(config);
            fileService.createDirIfNotExists(config.getOutputDirectory());
            //remove all urls null or emty remove spaces and duplicates
            log.info("remove all urls null or empty ,remove spaces and duplicates");
            config.setUrls(config.getUrls().stream().filter(StringUtils::hasText).map(String::trim).distinct().collect(Collectors.toList()));

            executorService = Executors.newFixedThreadPool(config.getMaxConcurrentDownloads());

            ExecutorCompletionService<DownloadResult> executorCompletionService = new ExecutorCompletionService<>(executorService);

            config.getUrls().forEach(url -> {
                DownloadTask downloadTask = new DownloadTask(config, url, fileService.getFileName(url));
                executorCompletionService.submit(downloadTask);
            });

            config.getUrls().forEach(url -> {
                try {
                    Future<DownloadResult> future = executorCompletionService.take();
                    DownloadResult downloadResult = future.get();
                    if (downloadResult.isSuccess()) {
                        log.info(downloadResult.runInfo());
                    } else {
                        log.error(downloadResult.runInfo());
                    }


                } catch (Exception e) {
                    log.error("Unexpected error when proccessing download result");
                }

            });



        } catch (Exception e) {
            log.error("Failed download data .Configuration file " + configFilePath);
        }
        finally {
            try {
                executorService.shutdown();
            }catch (Exception e){}
        }

        log.info("Download proccess took for all service  {} , where time {} spend only for download data from url ",System.currentTimeMillis() -globalRunTimeDownload,onlyDownLoadsTimes);
    }
}
