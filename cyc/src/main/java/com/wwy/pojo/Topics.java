package com.wwy.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class Topics {
    private int id;
    private int chaptersId;
    private int type;// 1:单选，2 判断，3：填空
    private String topic;
    private String answer;
}
