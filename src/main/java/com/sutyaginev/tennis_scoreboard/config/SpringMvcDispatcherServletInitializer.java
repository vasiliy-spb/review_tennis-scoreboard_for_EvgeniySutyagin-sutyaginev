package com.sutyaginev.tennis_scoreboard.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class SpringMvcDispatcherServletInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    // Сейчас getRootConfigClasses() возвращает null, из-за чего конфигурация базы данных, SessionFactory и сервисов
        // не подключается как корневой контекст приложения
        // (а подтягивается только побочным эффектом из-за широкого @ComponentScan в SpringMvcConfig).
        // Стоит возвращать здесь SpringConfig.class.
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return null;
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{
                SpringMvcConfig.class
        };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }
}
