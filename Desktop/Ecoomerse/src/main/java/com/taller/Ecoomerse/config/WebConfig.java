package com.taller.Ecoomerse.config;

import org.aopalliance.intercept.Interceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.taller.Ecoomerse.security.RequiresRolesInterceptor;

import lombok.RequiredArgsConstructor;
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
        private final RequiresRolesInterceptor requiresRolesInterceptor;



        @Override
        public void addInterceptors(InterceptorRegistry registry) {
                    // Registramos el interceptor para que se ejecute en todas las rutas
            registry.addInterceptor(requiresRolesInterceptor);

        }
}