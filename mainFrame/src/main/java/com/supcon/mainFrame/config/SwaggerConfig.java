package com.supcon.mainFrame.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.supcon.commonResource.LangHelper;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2 // 启用 Swagger
@EnableWebMvc
public class SwaggerConfig {

	@Value("${swagger.show}")
    private boolean swaggerShow;
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2).enable(swaggerShow)
                .apiInfo(apiInfo())
                .select()
                //为API注解的类构建Api文档
                .apis(RequestHandlerSelectors.withClassAnnotation((Api.class)))
                .paths(PathSelectors.any())
                .build();
    }
    @Bean
    public Docket createWebServiceApi() {
        return new Docket(DocumentationType.SWAGGER_2).enable(swaggerShow)
                .apiInfo(apiInfo())
                .select()
                //为API注解的类构建Api文档
                .apis(RequestHandlerSelectors.basePackage(("com.supcon.mainFrame.webserver")))
                .paths(PathSelectors.any())
                .build().groupName(LangHelper.getMessage("z_0927"));
    }

    /**
     * 构建 api 文档的详细信息函数，注意这里的注解引用的是哪个
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                // 页面标题
                .title(LangHelper.getMessage("z_0928"))
                // 版本号
                .version("1.1")
                // 描述
                .description(LangHelper.getMessage("z_0929"))
                .build();
    }
}
