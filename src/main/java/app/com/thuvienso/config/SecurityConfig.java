package app.com.thuvienso.config;

import app.com.thuvienso.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
        private final UserRepository userRepository;

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public UserDetailsService userDetailsService() {
                return username -> {
                        app.com.thuvienso.entity.User user = userRepository.findByUsername(username)
                                        .orElseThrow(() -> new UsernameNotFoundException(
                                                        "Người dùng không tồn tại: " + username));

                        return User.builder()
                                        .username(user.getUsername())
                                        .password(user.getPassword())
                                        .accountExpired(false)
                                        .accountLocked(false)
                                        .credentialsExpired(false)
                                        .disabled(!user.getEnabled())
                                        .authorities(user.getRoles().stream()
                                                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                                                        .collect(Collectors.toList()))
                                        .build();
                };
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
                return authConfig.getAuthenticationManager();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(csrf -> csrf.disable())
                                .httpBasic(basic -> {
                                })
                                .authorizeHttpRequests(authorize -> authorize
                                                .requestMatchers(org.springframework.http.HttpMethod.POST,
                                                                "/books/*/borrow")
                                                .authenticated()
                                                // Public URLs
                                                .requestMatchers("/", "/home", "/books/**", "/categories/**",
                                                                "/login", "/register", "/access-denied",
                                                                "/auth/**", "/css/**", "/js/**", "/images/**",
                                                                "/uploads/**",
                                                                "/webjars/**")
                                                .permitAll()
                                                .requestMatchers("/loans/**", "/favorites/**", "/notifications/**",
                                                                "/profile/**")
                                                .authenticated()
                                                .requestMatchers("/admin/loans/**").hasRole("ADMIN")
                                                .requestMatchers(org.springframework.http.HttpMethod.GET,
                                                                "/api/books/**", "/api/categories/**")
                                                .hasAnyRole("USER", "ADMIN")
                                                .requestMatchers(org.springframework.http.HttpMethod.POST,
                                                                "/api/books/**", "/api/categories/**")
                                                .hasRole("ADMIN")
                                                .requestMatchers(org.springframework.http.HttpMethod.PUT,
                                                                "/api/books/**", "/api/categories/**")
                                                .hasRole("ADMIN")
                                                .requestMatchers(org.springframework.http.HttpMethod.DELETE,
                                                                "/api/books/**", "/api/categories/**")
                                                .hasRole("ADMIN")
                                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .defaultSuccessUrl("/", true)
                                                .failureUrl("/login?error")
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/")
                                                .permitAll())
                                .exceptionHandling(exception -> exception
                                                .accessDeniedPage("/access-denied"));

                return http.build();
        }
}
