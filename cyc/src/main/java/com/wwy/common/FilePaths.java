package com.wwy.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class FilePaths {
    private int id;
    private String fileName;
    private String absolutePath;
    private String relativePath;
}
