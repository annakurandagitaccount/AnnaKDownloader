package com.hopper.urlDownloader.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DownloadResult {
    private String url;
    private Long runTime;
    private boolean isSuccess;
    private String error;

    public String runInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Url:").append(url);
        sb.append("Run time :").append(runTime);
        if (StringUtils.hasText(error)) {
            sb.append("Error : ").append(error);
        }

        sb.append(System.lineSeparator());
        return sb.toString();
    }
}
