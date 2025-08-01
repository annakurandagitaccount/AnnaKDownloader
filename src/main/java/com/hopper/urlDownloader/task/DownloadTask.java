package com.hopper.urlDownloader.task;

import com.hopper.urlDownloader.config.DownloadConfiguration;
import com.hopper.urlDownloader.entities.DownloadResult;
import lombok.extern.slf4j.Slf4j;


import javax.print.DocFlavor;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.Callable;

@Slf4j
public class DownloadTask implements Callable<DownloadResult> {
    private final DownloadConfiguration downloadConfiguration;
    private final String url;
    private final String fileName;

    public DownloadTask(DownloadConfiguration downloadConfiguration, String url, String fileName) {
        this.downloadConfiguration = downloadConfiguration;
        this.url = url;
        this.fileName = fileName;
    }


    @Override
    public DownloadResult call() {
        long startTime = System.currentTimeMillis();
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(downloadConfiguration.getMaxDownloadTimePerUrlMillis());
            connection.setReadTimeout(downloadConfiguration.getMaxDownloadTimePerUrlMillis());

            int responseCode = connection.getResponseCode();

            if (responseCode != 200) {
                return new DownloadResult(url, System.currentTimeMillis() - startTime, false, connection.getResponseMessage());
            }
            //closable
            try (InputStream inputStream = connection.getInputStream()) {
                Path path = Paths.get(downloadConfiguration.getOutputDirectory(), fileName);
                //in case on os has the same file
                Files.copy(inputStream, path, StandardCopyOption.REPLACE_EXISTING);
            }
            return new DownloadResult(url, System.currentTimeMillis() - startTime, true, null);
        } catch (Exception e) {
            log.error("Failed in download task .Url " + url, e.getMessage(), e);
            return new DownloadResult(url, System.currentTimeMillis() - startTime, false, e.getMessage());
        } finally {
            try {
                if (connection != null)
                    connection.disconnect();
            } catch (Exception e) {
            }

        }


    }
}
