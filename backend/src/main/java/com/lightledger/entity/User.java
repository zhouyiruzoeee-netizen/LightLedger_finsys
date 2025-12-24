package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@Table("users")
public class User {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String username;
    private String password;
    private String name;
    private String email;
    private String role;
    private String status;
    private Date lastLogin;
    private Date createdAt;
    private String createdBy;
    private Date updatedAt;
    private String updatedBy;
}





