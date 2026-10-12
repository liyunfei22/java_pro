package com.javapro.framework.doc;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc(Swagger)接口文档配置。
 * <p>本项目的唯一调试入口:登录获取 token 后点右上角 Authorize 填入即可调试全部接口。</p>
 */
@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Java-Pro 企业后台管理系统 API")
                        .description("学习 Java 主流 Web 技术的实战项目:Spring Boot 3 / MyBatis-Plus / Redis / Spring Security + JWT / RBAC<br>"
                                + "登录接口 POST /auth/login 获取 accessToken 后,点击 Authorize 输入即可调试受保护接口。")
                        .version("1.0.0"))
                .components(new Components().addSecuritySchemes("bearer",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }
}
