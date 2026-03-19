package ru.skypro.homework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Конфигурация безопасности приложения.
 * Настраивает CORS, авторизацию запросов и HTTP Basic аутентификацию.
 * Определяет публичные эндпоинты и защищенные ресурсы.
 */
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    /**
     * Список публичных эндпоинтов, доступных без авторизации.
     * Включает Swagger-документацию, логин, регистрацию и просмотр объявлений.
     */
    private static final String[] AUTH_WHITELIST = {
            "/swagger-resources/**",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/webjars/**",
            "/login",
            "/register",
            "/ads",
            "/ads/**"
    };

    /**
     * Настраивает цепочку фильтров безопасности.
     * Определяет правила авторизации для различных эндпоинтов:
     * - Публичные эндпоинты из AUTH_WHITELIST доступны всем
     * - /ads/** и /users/** требуют аутентификации
     * - Включена CORS поддержка и HTTP Basic аутентификация
     *
     * @param http объект конфигурации HTTP безопасности
     * @return построенная цепочка фильтров безопасности
     * @throws Exception если возникла ошибка при настройке
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf()
                .disable()
                .authorizeHttpRequests(
                        authorization ->
                                authorization
                                        .mvcMatchers(AUTH_WHITELIST)
                                        .permitAll()
                                        .mvcMatchers("/ads/**", "/users/**")
                                        .authenticated())
                .cors()
                .and()
                .httpBasic(withDefaults());
        return http.build();
    }

    /**
     * Создает encoder для шифрования паролей.
     * Используется BCrypt алгоритм для безопасного хранения паролей в базе данных.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Настраивает CORS политику для всего приложения.
     * Разрешает запросы с фронтенда (http://localhost:3000)
     * и позволяет использовать все HTTP методы и заголовки.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:3000")
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
