package org.jetlinks.pro.gateway;

import org.jetlinks.pro.authorize.dimension.AuthenticationDimensionConfiguration;
import org.jetlinks.pro.configure.doc.SpringDocCustomizerConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.r2dbc.R2dbcAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(exclude = {
    R2dbcAutoConfiguration.class,
    SpringDocCustomizerConfiguration.class,
    AuthenticationDimensionConfiguration.class
})
@EnableDiscoveryClient
@EnableCaching
public class ApiGatewayApplication {

    public static void main(String[] args) {
        try {
            SpringApplication.run(ApiGatewayApplication.class, args);
        } catch (Throwable error) {
            System.err.println("startup failed!");
            error.printStackTrace(System.err);
            System.exit(1);
        }
    }
}
