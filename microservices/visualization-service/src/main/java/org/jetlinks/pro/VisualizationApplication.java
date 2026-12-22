package org.jetlinks.pro;

import org.hswebframework.web.authorization.basic.configuration.EnableAopAuthorize;
import org.hswebframework.web.crud.annotation.EnableEasyormRepository;
import org.hswebframework.web.logging.aop.EnableAccessLogger;
import org.jetlinks.pro.elastic.search.configuration.ElasticSearchConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchClientAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication(
    scanBasePackages = {"org.jetlinks.pro"},
    exclude = {
        DataSourceAutoConfiguration.class,
        RabbitAutoConfiguration.class,
        KafkaAutoConfiguration.class,
        ElasticsearchClientAutoConfiguration.class,
        ElasticSearchConfiguration.class
    })
@EnableCaching
@EnableEasyormRepository("org.jetlinks.pro.**.entity")
@EnableAopAuthorize
@EnableAccessLogger
public class VisualizationApplication {

    public static void main(String[] args) {
        try {
            SpringApplication.run(VisualizationApplication.class, args);
        } catch (Throwable error) {
            System.err.println("startup failed!");
            error.printStackTrace(System.err);
            System.exit(1);
        }
    }

}
