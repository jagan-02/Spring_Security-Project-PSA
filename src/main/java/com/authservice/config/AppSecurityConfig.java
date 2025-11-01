package com.authservice.config;

import com.authservice.service.CustomerUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static java.util.Base64.getEncoder;

@Configuration
@EnableWebSecurity
public class AppSecurityConfig {

    private CustomerUserDetailsService customerUserDetailsService;

    public AppSecurityConfig(CustomerUserDetailsService customerUserDetailsService) {
        this.customerUserDetailsService = customerUserDetailsService;
    }
    //    To permit all URIs to be accessed directly through browser

//    @Bean
//    public SecurityFilterChain securityConfig(HttpSecurity http) throws Exception{
//        http.authorizeHttpRequests(
//                req->{
//                    req.anyRequest().permitAll();
//                }
//        );
//        return http.build();
//    }



//    To permit specific URI to be accessed directly through browser

//    @Bean
//    public SecurityFilterChain securityConfig(HttpSecurity http) throws Exception{
//        http.authorizeHttpRequests(
//                req -> {
//                    req.requestMatchers("/api/v1/welcome/hello").permitAll()
//                            .anyRequest().authenticated();
//                }
//        );
//
//        return http.build();
//    }


    String[] publicEndpoints = {
            "/api/v1/auth/register",
            "/api/v1/auth/login",
            "/api/v1/auth/update-password",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/webjars/**"
    };

//    To permit specific URI from AuthController
//    As we are connecting it through postman(a 3rd party app), we need to disable the csrf

    @Bean
    public SecurityFilterChain securityConfig(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .authenticationProvider(authProvider())
                .authorizeHttpRequests(
                        req -> {
                            req.requestMatchers(publicEndpoints).permitAll()
                                    .requestMatchers("/api/v1/auth/welcome").hasAnyRole("ADMIN", "USER")
                        .anyRequest().authenticated();
                        }
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }


    @Bean
    public PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
        return configuration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authProvider() {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        provider.setUserDetailsService(customerUserDetailsService);
        provider.setPasswordEncoder(encoder());

        return provider; //This object is never been used in the code

    }
}
