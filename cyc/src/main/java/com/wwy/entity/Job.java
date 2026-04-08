package com.wwy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("tb_job")
public class Job {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String company;
    private String jobName;
    private String salary;
    private String location;
    private String degree;
    private String experience;
    private String skills;
    private String jobDesc;
    private String url;
} 