package com.student.powerbank.entity;


import lombok.Data;
import lombok.Setter;
import lombok.Getter;
import java.util.Date;

@Data // 确保包含所有 getter 和 setter
@Setter // 显式添加 setter 注解
@Getter // 显式添加 getter 注解
public class RentalRecord {
    // Getter 和 Setter 方法
    private Long id;
    private Long chargerId;
    private String userName;
    private Date rentTime;
    private Date returnTime;
    private String status;
}