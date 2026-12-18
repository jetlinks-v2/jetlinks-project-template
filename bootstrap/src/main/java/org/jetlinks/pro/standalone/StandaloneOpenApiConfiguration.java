package org.jetlinks.pro.standalone;

import org.jetlinks.pro.auth.service.LocalApiClientManager;
import org.jetlinks.pro.openapi.OpenApiClientManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration(proxyBeanMethods = false)
public class StandaloneOpenApiConfiguration {

    @Bean
    @Primary
    public OpenApiClientManager standaloneOpenApiClientManager(LocalApiClientManager localApiClientManager) {
        return localApiClientManager;
    }
}
