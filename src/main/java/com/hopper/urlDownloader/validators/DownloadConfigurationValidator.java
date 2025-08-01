package com.hopper.urlDownloader.validators;

import com.hopper.urlDownloader.config.DownloadConfiguration;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;


@Component
@Data
@Slf4j
public class DownloadConfigurationValidator {


    public void validate(DownloadConfiguration downloadConfiguration) throws IllegalArgumentException{
        if(CollectionUtils.isEmpty(downloadConfiguration.getUrls())){
            log.error("Urls must be provided");
            throw new IllegalArgumentException("Urls must be provided");

           }
        if(downloadConfiguration.getMaxConcurrentDownloads()<1){
            log.error("Max concurrent downloads should be at least 1 ");
            throw new IllegalArgumentException("Max concurrent downloads should be at least 1");
        }
        if(downloadConfiguration.getMaxDownloadTimePerUrlMillis()<0){
            log.error("Max concurrent downloads should be at least 1 ");
            throw new IllegalArgumentException("Max concurrent downloads should be at least 1");
        }
        if(!StringUtils.hasText(downloadConfiguration.getOutputDirectory())){
            log.error("Output directory undefined");
            throw new IllegalArgumentException("Output directory undefined");

        }
    }

}
