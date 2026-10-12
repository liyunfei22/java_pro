package com.javapro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Java-Pro 企业后台管理系统启动入口。
 * <p>包结构说明:所有模块都在 com.javapro 根包下,
 * 因此默认的组件扫描与 @MapperScan(com.javapro.**.mapper) 能覆盖全部模块。</p>
 */
@SpringBootApplication
public class AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
