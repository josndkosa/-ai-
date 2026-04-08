package com.wwy.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("interview")
public class Interview {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;            // technical, behavioral, comprehensive
    private Integer status;         // 0: 进行中, 1: 已完成
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
} 