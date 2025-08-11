package com.ly.usercenterbackendmaster;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.ly.usercenterbackendmaster.mapper")
@EnableScheduling
public class UserCenterBackendMasterApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserCenterBackendMasterApplication.class, args);
    }

}
