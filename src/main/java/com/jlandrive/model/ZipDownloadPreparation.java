package com.jlandrive.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZipDownloadPreparation {
    private String token;
    private String fileName;
    private String downloadUrl;
}
