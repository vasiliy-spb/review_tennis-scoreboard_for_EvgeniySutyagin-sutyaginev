package com.sutyaginev.tennis_scoreboard.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.DefaultServletHandlerConfigurer;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration

// В SpringConfig уже сканируются пакеты dao и service.
    // Здесь указан корневой пакет @ComponentScan("com.sutyaginev.tennis_scoreboard"),
    // который заново просканирует вообще всё: и контроллеры, и сервисы, и DAO.
    // При таком широком сканировании веб-контекст включает в себя весь проект,
    // включая сервисы, DAO и сам SpringConfig.
    // Если при этом подключить SpringConfig в getRootConfigClasses() в SpringMvcDispatcherServletInitializer (где он должен быть),
    // то все сервисы, DAO и другие бины создадутся в двух экземплярах — по одному в каждом контексте.
    // Лучше сканировать в SpringMvcConfig только пакет с контроллерами.
@ComponentScan("com.sutyaginev.tennis_scoreboard")
@EnableWebMvc
public class SpringMvcConfig implements WebMvcConfigurer {
    @Override
    public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
        configurer.enable();
    }
}
