package pl.uczelnia.bankkrwi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class BezpieczenstwoConfig {

    @Bean
    public PasswordEncoder koderHasel() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain regulyDostepu(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(dostep -> dostep
                .requestMatchers("/login", "/h2-console/**").permitAll()
                .requestMatchers(
                    "/magazyn/zapisz", "/magazyn/edytuj/**", "/magazyn/usun/**", "/donacje/**",
                    "/zapotrzebowania/zrealizuj/**", "/zapotrzebowania/odrzuc/**"
                ).hasAnyRole("PRACOWNIK", "ADMIN")
                .requestMatchers("/zapotrzebowania/zloz").hasAnyRole("SZPITAL", "ADMIN")
                .requestMatchers("/statystyki/moje").hasRole("DAWCA")
                .requestMatchers("/statystyki/**").hasAnyRole("PRACOWNIK", "ADMIN", "SZPITAL")
                .anyRequest().authenticated()
            )
            .formLogin(formularz -> formularz.loginPage("/login").defaultSuccessUrl("/magazyn", true))
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(naglowki -> naglowki.frameOptions(ramki -> ramki.sameOrigin()));

        return http.build();
    }
}
