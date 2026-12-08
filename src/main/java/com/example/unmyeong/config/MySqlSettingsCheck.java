package com.example.unmyeong.config;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

/**
 * mysql 프로필로 켤 때, DB 에 접속하기 "전에" 비밀번호가 정해져 있는지 확인한다.
 * Spring 은 ${DB_PASSWORD} 를 채우지 못해도 멈추지 않고 그 글자 그대로를 비밀번호로 보내서
 * 엉뚱한 접속 오류가 나기 때문에, 여기서 알아보기 쉬운 메시지로 먼저 멈춘다.
 * (BeanFactoryPostProcessor 는 DataSource 같은 빈이 만들어지기 전에 실행된다)
 */
@Configuration
@Profile("mysql")
public class MySqlSettingsCheck implements BeanFactoryPostProcessor, EnvironmentAware {

    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
        String password = environment.getProperty("spring.datasource.password");
        if (password == null || password.isBlank() || password.startsWith("${")) {
            throw new IllegalStateException("""

                    ================================================================
                     MySQL 비밀번호가 정해지지 않았습니다.
                     환경 변수 DB_PASSWORD 를 정한 뒤 IntelliJ 를 다시 켜고 실행해 주세요.
                     방법: docs/mysql/README.md  (H2 로 실행하려면 "UnmyeongApplication" 실행 구성)
                    ================================================================
                    """);
        }
    }
}
