package javastart.inventory.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                /*
                 * 현재 기존 form들이 CSRF 토큰 없이 작성되어 있으므로 일단 비활성화합니다.
                 * 나중에 보안을 강화할 때 각 form에 CSRF 토큰을 넣고 활성화하는 것이 좋습니다.
                 */
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/login", "/register").permitAll()

                        /*
                         * 사용자 관리는 관리자만 허용
                         */
                        .requestMatchers("/admin/users/**").hasRole("ADMIN")

                        /*
                         * 삭제, 기준정보 수정 등은 관리자만 허용
                         */
                        .requestMatchers("/items/**").hasRole("ADMIN")
                        .requestMatchers("/usage-types/**").hasRole("ADMIN")
                        .requestMatchers("/suppliers/**").hasRole("ADMIN")

                        /*
                         * 삭제 기능은 관리자만 허용
                         */
                        .requestMatchers("/stock-ins/*/delete").hasRole("ADMIN")
                        .requestMatchers("/stock-outs/*/delete").hasRole("ADMIN")

                        /*
                         * 입고/출고 등록 및 수정은 ADMIN, USER 허용
                         */
                        .requestMatchers("/stock-ins/new", "/stock-ins", "/stock-ins/*/edit").hasAnyRole("ADMIN", "USER")
                        .requestMatchers("/stock-outs/new", "/stock-outs", "/stock-outs/*/edit").hasAnyRole("ADMIN", "USER")

                        /*
                         * 조회 화면은 로그인한 사용자 모두 허용
                         */
                        .requestMatchers(
                                "/",
                                "/inventories/**",
                                "/stock-histories/**",
                                "/stock-ins/**",
                                "/stock-outs/**"
                        ).hasAnyRole("ADMIN", "USER", "VIEWER")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )

                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}