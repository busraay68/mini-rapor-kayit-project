package org.example.miniraporkayit.configuration;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import jakarta.annotation.PostConstruct;
import org.example.miniraporkayit.filter.RequestLoggingFilter;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;

@Configuration(proxyBeanMethods = false)
public class LoggingConfig {

    @PostConstruct
    public void logYonlendirmeleriniAyarla() {
        LoggerContext context =
                (LoggerContext) LoggerFactory.getILoggerFactory();

        Logger root = context.getLogger(Logger.ROOT_LOGGER_NAME);

        var console = Objects.requireNonNull(root.getAppender("CONSOLE"));
        var file = Objects.requireNonNull(root.getAppender("FILE"));

        var requestLogger = context.getLogger(OturumWebConfig.class);
        requestLogger.addAppender(file);
        requestLogger.setAdditive(false);

        var responseLogger = context.getLogger(RequestLoggingFilter.class);
        responseLogger.addAppender(file);
        responseLogger.setAdditive(false);

        var sqlLogger = context.getLogger("org.hibernate.SQL");
        sqlLogger.addAppender(console);
        sqlLogger.setAdditive(false);
    }
}