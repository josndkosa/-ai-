package com.wwy.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo {
    private int userId;
    private String username;
    private String name;
    private String phoneNumber;
    private String avatarUrl;
    private String email;
    private Integer age;
    private String educationLevel;
    private String address;
    private String interests;
    private String profession;
    private Integer jobYears;
    private String skills;
    private String targetPosition;
    private Integer interviewCount;
    private Timestamp lastInterviewDate;
}
