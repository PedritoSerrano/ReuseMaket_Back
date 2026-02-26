package com.salesianostriana.dam.reusemarket.security;

import com.salesianostriana.dam.reusemarket.security.error.JwtAccessDeniedHandler;
import com.salesianostriana.dam.reusemarket.security.error.JwtAuthenticationEntryPoint;
import com.salesianostriana.dam.reusemarket.security.jwt.JwtAuthenticationFilter;
import com.salesianostriana.dam.reusemarket.usuario.model.Usuario;
import com.salesianostriana.dam.reusemarket.usuario.model.UsuarioRole;
import com.salesianostriana.dam.reusemarket.usuario.repository.UsuarioRepository;
import com.sun.tools.jconsole.JConsoleContext;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuthenticationFilter authenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .httpBasic(basic -> basic.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(
                    except->
                            except
                                    .accessDeniedHandler(jwtAccessDeniedHandler)
                                    .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                )
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .cors(corfConf -> {
                    CorsConfiguration configuration = new CorsConfiguration();
                    configuration.setAllowedOrigins(List.of("http://localhost:4200"));
                    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH"));
                    configuration.setAllowedHeaders(List.of(
                            "*"
                    ));
                    configuration.setAllowCredentials(true);
                    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                    source.registerCorsConfiguration("/**", configuration);
                    corfConf.configurationSource(source);


                });

        http.authorizeHttpRequests(
                auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/categorias").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/productos").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/valoraciones/usuario/**").authenticated()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/download/**").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/v1/categorias").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/categorias/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/categorias/**").hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        .anyRequest().authenticated()


        );
        http.addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();


    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }


    @PostConstruct
    void init() {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(Usuario.builder()
                            .username("admin")
                    .nombre("Admin Principal")
                    .email("admin@reusemarket.com")
                    .password(passwordEncoder.encode("admin123"))
                    .activo(true)
                            .fechaRegistro(LocalDate.now())
                    .roles(Set.of(UsuarioRole.ADMIN))
                    .build());
            usuarioRepository.save(Usuario.builder()
                    .username("angel")
                    .nombre("Ángel Naranjo")
                    .email("angel@reusemarket.com")
                    .password(passwordEncoder.encode("angel123thebest"))
                    .activo(true)
                    .fechaRegistro(LocalDate.now())
                    .roles(Set.of(UsuarioRole.ADMIN))
                    .build());
            usuarioRepository.save(Usuario.builder()
                    .username("luismi")
                    .nombre("Luismi López")
                    .email("luismi@reusemarket.com")
                    .password(passwordEncoder.encode("luismi123ermejo"))
                    .activo(true)
                    .fechaRegistro(LocalDate.now())
                    .roles(Set.of(UsuarioRole.ADMIN))
                    .build());
            usuarioRepository.save(Usuario.builder()
                    .username("miguel")
                    .nombre("Miguel Campos")
                    .email("miguel@reusemarket.com")
                    .password(passwordEncoder.encode("bocataManoloYa"))
                    .activo(true)
                    .fechaRegistro(LocalDate.now())
                    .roles(Set.of(UsuarioRole.ADMIN))
                    .build());

            usuarioRepository.save(Usuario.builder()
                    .username("user")
                    .nombre("Pedro")
                    .email("pedro@user.com")
                    .password(passwordEncoder.encode("user123"))
                    .activo(true)
                            .fechaRegistro(LocalDate.now())
                    .roles(Set.of(UsuarioRole.USER))
                    .build());
        }
    }


}


