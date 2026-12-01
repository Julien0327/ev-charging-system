package com.course.ev_charging_system.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus 配置
 *
 * <p>MyBatis Plus 3.5.10+ 分页功能已内置自动配置，无需手动添加 PaginationInnerInterceptor。
 * 如需限制单页最大条数，可在 application.yml 中配置：
 * <pre>
 * mybatis-plus:
 *   page:
 *     max-limit: 500
 * </pre>
 */
@Configuration
@MapperScan("com.course.ev_charging_system.dao")
public class MyBatisPlusConfig {

    /**
     * MyBatis Plus 拦截器配置
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 乐观锁插件（预留 — 使用 @Version 注解的字段自动生效）
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

        return interceptor;
    }
}
