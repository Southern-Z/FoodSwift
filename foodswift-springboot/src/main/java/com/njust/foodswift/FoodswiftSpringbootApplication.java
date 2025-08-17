package com.njust.foodswift;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan(basePackages = {"com.njust.foodswift.mapper"})
public class FoodswiftSpringbootApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodswiftSpringbootApplication.class, args);
    }

}
