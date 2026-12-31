package com.lawfirm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.lawfirm.mapper")
public class LawFirmApplication {

    public static void main(String[] args) {
        SpringApplication.run(LawFirmApplication.class, args);
    }
}
