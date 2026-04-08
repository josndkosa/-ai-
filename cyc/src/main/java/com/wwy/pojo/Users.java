package com.wwy.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Users {
    private Integer userId;
    private String username;
    private String password;
//    role ENUM('admin', 'staff') NOT NULL,
    private String role;
    private Timestamp createdAt;
    private Timestamp lastLogin;
    private String status;
}

