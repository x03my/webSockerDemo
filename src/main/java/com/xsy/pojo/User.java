package com.xsy.pojo;

import lombok.Data;

/**
 接收登录请求的数据
 */
@Data
public class User {

    private String userId;
    private String username;
    private String password;
}
