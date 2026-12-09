package io.github.logmask.samples;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 演示入口。
 *
 * <p>本地运行：{@code mvn -pl log-mask-samples -am spring-boot:run}</p>
 */
@SpringBootApplication
public class SampleApplication {

    private static final Logger log = LoggerFactory.getLogger(SampleApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(SampleApplication.class, args);

        // 接入 log-mask 后，以下敏感信息应被自动脱敏（ssn 通过 SPI 自定义规则脱敏）
        log.info("用户登录成功 phone={} password={} idCard={} ssn={}", "13812345678", "123456", "110101199001011234", "123-45-6789");
    }
}