package com.ecstudy.modules.work.param;

import lombok.Data;

@Data
public class ChaptersListParam {
    private Long bookId;
    private String chapters;
    private String chaptersTitle;
    private String body;
    private String queryStr;

}
