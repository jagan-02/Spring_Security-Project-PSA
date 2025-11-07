package com.authservice.config;

import com.authservice.service.CustomerUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class AppSecurityConfig {

    private final CustomerUserDetailsService customerUserDetailsService;

    private final JwtFilter jwtFilter;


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
//                .csrf(AbstractHttpConfigurer::disable) --> It is as same as the above line. It is called method reference
                .cors(cors -> cors.disable())
                .authenticationProvider(authProvider())
                .authorizeHttpRequests(
                        req -> {
                            req.requestMatchers(publicEndpoints).permitAll()
                                    .requestMatchers("/api/v1/auth/welcome").hasAnyRole("ADMIN", "USER", "CHINTU", "TUKU")
                        .anyRequest().authenticated();
                        }
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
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

        return provider;

    }


//    This is to create a user by ourselves through code, where we can add multiple roles to a single user
//
//    @Bean
//    public UserDetailsService userDetailsService(){
//        UserDetails user1 = User.builder()
//                .username("user1")
//                .password(encoder().encode("user1"))
//                .roles("USER")
//                .build();
//
//        UserDetails admin = User.builder()
//                .username("admin")
//                .password(encoder().encode("admin"))
//                .roles("ADMIN", "USER")
//                .build();
//
//        return new InMemoryUserDetailsManager(admin, user1);
//    }
}
