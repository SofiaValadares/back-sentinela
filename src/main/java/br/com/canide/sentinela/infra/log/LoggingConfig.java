package br.com.canide.sentinela.infra.log;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggingConfig {

    @Bean
    public FilterRegistrationBean<UserRequestLoggingFilter> userRequestLoggingFilter() {
        var reg = new FilterRegistrationBean<UserRequestLoggingFilter>();
        reg.setFilter(new UserRequestLoggingFilter());
        reg.addUrlPatterns("/sentinela/api/*"); // já limita a rota
        reg.setOrder(2);
        return reg;
    }
}
