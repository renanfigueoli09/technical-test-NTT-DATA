package com.manus.bank.infrastructure.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "com.manus.bank.infrastructure.client")
public class FeignConfig {
}
