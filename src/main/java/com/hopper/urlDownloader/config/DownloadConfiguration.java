package com.hopper.urlDownloader.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@NoArgsConstructor
@Data
@AllArgsConstructor
public class DownloadConfiguration {
        private List<String> urls;
        private int maxDownloadTimePerUrlMillis;
        private String outputDirectory;
        private int maxConcurrentDownloads;
        //used for additional options id need
        private Map<String, String> extraOptions;




    }