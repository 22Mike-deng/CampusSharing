package com.my.campussharing;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.my.campussharing.mapper")
@EnableScheduling
public class CampusSharingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusSharingApplication.class, args);
        System.out.println("项目启动成功！");
    }

}
