package com.lightledger.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@Table("reports")
public class Report {
    @Id(keyType = KeyType.Auto)
    private Long id;
    private String name;
    private String type;
    private String creator;
    private Date createTime;
    private String format;
    private String filePath;
    private Date createdAt;
    private String createdBy;
}





