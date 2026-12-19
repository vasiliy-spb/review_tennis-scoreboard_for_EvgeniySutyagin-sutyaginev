package com.sutyaginev.tennis_scoreboard.config;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.hibernate.HibernateTransactionManager;
import org.springframework.orm.jpa.hibernate.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@ComponentScan(basePackages = {
        "com.sutyaginev.tennis_scoreboard.dao",
        "com.sutyaginev.tennis_scoreboard.service"
})
@PropertySource("classpath:database.properties")
@EnableTransactionManagement
public class SpringConfig {

    // В классе смешаны конфигурация уровня БД (DataSource, SessionFactory, TransactionManager) и
        // общее сканирование компонентов в @ComponentScan.
        // Это нарушает Принцип единой ответственности (SRP).
        // Конфигурацию БД лучше вынести в отдельный DatabaseConfig.

    private final Environment env;

    // Если у класса есть ровно один конструктор,
        // Spring автоматически использует его для внедрения зависимостей даже без @Autowired.
    @Autowired
    public SpringConfig(Environment env) {
        this.env = env;
    }

    @Bean
    public DataSource dataSource() {

        // DriverManagerDataSource открывает новое физическое TCP-соединение с PostgreSQL на каждый запрос и
            // закрывает его после выполнения. Это учебный класс только для простых тестов, который
            // в веб-приложении создаёт большую нагрузку на БД.
            // Стоит заменить на пул соединений, например HikariCP.
        DriverManagerDataSource dataSource = new DriverManagerDataSource();

        // Вместо env.getRequiredProperty можно использовать @Value("${env_key}") в аргументах метода или полях.
        dataSource.setDriverClassName(env.getRequiredProperty("db.driver"));
        dataSource.setUrl(env.getRequiredProperty("db.url"));
        dataSource.setUsername(env.getRequiredProperty("db.username"));
        dataSource.setPassword(env.getRequiredProperty("db.password"));

        return dataSource;
    }

    private Properties hibernateProperties() {
        Properties properties = new Properties();

        // Можно вынести все строки в константы или использовать готовые из AvailableSettings.
        // В актуальных версиях Hibernate диалект определяется автоматически по драйверу БД, поэтому
            // hibernate.dialect указывать не обязательно.
        properties.put("hibernate.dialect", env.getRequiredProperty("hibernate.dialect"));

        // Вместо hibernate.show_sql (который пишет в System.out)
            // лучше настроить вывод SQL через логгер (org.hibernate.SQL).
        properties.put("hibernate.show_sql", env.getRequiredProperty("hibernate.show_sql"));

        return properties;
    }

    @Bean
    public LocalSessionFactoryBean sessionFactory(DataSource dataSource) {
        LocalSessionFactoryBean sessionFactory = new LocalSessionFactoryBean();
        sessionFactory.setDataSource(dataSource);

        // Лучше указать конкретный пакет с @Entity,
            // чтобы Hibernate при старте не сканировал контроллеры, сервисы и DAO.
        sessionFactory.setPackagesToScan("com.sutyaginev.tennis_scoreboard");
        sessionFactory.setHibernateProperties(hibernateProperties());

        return sessionFactory;
    }

    @Bean
    public HibernateTransactionManager transactionManager(SessionFactory sessionFactory) {
        return new HibernateTransactionManager(sessionFactory);
    }

    @Bean
    public static PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
        return new PersistenceExceptionTranslationPostProcessor();
    }
}
