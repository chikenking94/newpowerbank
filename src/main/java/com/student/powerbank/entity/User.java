package com.student.powerbank.entity;

import lombok.Data;


@Data
public class User {
    private String username;
    private String password;
    private int role;// 1为用户，2为管理员

    public User( String username, String password, int role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}