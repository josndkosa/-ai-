package com.ecstudy.common.web;

import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.support.config.FastJsonConfig;
import com.alibaba.fastjson.support.spring.FastJsonHttpMessageConverter;
import com.ecstudy.common.listener.ConfigListener;
import com.ecstudy.common.util.json.LongSerializer;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.context.request.RequestContextListener;
import org.springframework.web.servlet.config.annotation.*;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.ArrayList;
import java.util.List;


/**
 * Spring MVC 配置类
 * 
 * @author tangdm
 */
@Configuration
public class WebMvcConfig extends WebMvcConfigurationSupport {

    private static String dateFormat = "yyyy-MM-dd HH:mm:ss";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**").addResourceLocations("classpath:/static/"); 
        registry.addResourceHandler("/upload/**").addResourceLocations("classpath:/upload/");
    }

    /**
     * 配置消息转换
     * @param converters
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        super.configureMessageConverters(converters);

        FastJsonHttpMessageConverter fastConverter = new FastJsonHttpMessageConverter();

        // 显式设置支持的媒体类型，避免 Content-Type 包含 *
        List<org.springframework.http.MediaType> supportedMediaTypes = new ArrayList<>();
        supportedMediaTypes.add(org.springframework.http.MediaType.APPLICATION_JSON);
        fastConverter.setSupportedMediaTypes(supportedMediaTypes);

        FastJsonConfig fastJsonConfig = new FastJsonConfig();
        fastJsonConfig.setSerializerFeatures( SerializerFeature.WriteNonStringValueAsString, SerializerFeature.WriteNullStringAsEmpty, SerializerFeature.WriteDateUseDateFormat);
        fastJsonConfig.getSerializeConfig().put(Long.class, new LongSerializer());
        // fastJsonConfig.getSerializeConfig().put(Date.class, new SimpleDateFormatSerializer(dateFormat));
        fastConverter.setFastJsonConfig(fastJsonConfig);
        converters.add(fastConverter);
    }


    /**
     * RequestContextListener注册
     */
    @Bean
    public ServletListenerRegistrationBean<RequestContextListener> requestContextListenerRegistration() {
        return new ServletListenerRegistrationBean<>(new RequestContextListener());
    }

    /**
     * ConfigListener注册
     */
    @Bean
    public ServletListenerRegistrationBean<ConfigListener> configListenerRegistration() {
        return new ServletListenerRegistrationBean<>(new ConfigListener());
    }

    /**
     * 配置跨域
     * @param registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 对所有路径启用跨域
                .allowedOrigins("http://localhost:8080", "http://127.0.0.1:8080", 
                               "http://localhost:3000", "http://127.0.0.1:3000")  // 允许的域名
                .allowedOriginPatterns("*")  // 使用allowedOriginPatterns替代通配符
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")  // 允许的HTTP方法
                .allowedHeaders("*")  // 允许所有请求头
                .allowCredentials(true)  // 允许携带凭证
                .maxAge(3600);  // 预检请求的有效期，单位为秒
    }
    
    /**
     * 注册CORS过滤器，优先级高于Spring MVC的CORS配置
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // config.addAllowedOrigin("*");  // 允许所有域名
        config.addAllowedOriginPattern("*");  // 使用allowedOriginPattern替代
        config.addAllowedHeader("*");  // 允许所有请求头
        config.addAllowedMethod("*");  // 允许所有HTTP方法
        config.setAllowCredentials(true);  // 允许携带凭证
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);  // 对所有路径应用CORS配置
        
        return new CorsFilter(source);
    }
    
    /**
     * 注册拦截器
     * @param registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(new LoginInterceptor())
//                .addPathPatterns("/**")  // 拦截所有请求
//                .excludePathPatterns("/login", "/static/**");  // 排除登录页和静态资源
    }
}

