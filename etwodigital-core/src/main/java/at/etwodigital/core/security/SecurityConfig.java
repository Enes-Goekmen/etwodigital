package at.etwodigital.core.security;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService staff(JdbcTemplate db) {
        return name -> db.query("select * from public.staff where lower(username)=lower(?)",
            (rs,i) -> User.withUsername(rs.getString("username")).password(rs.getString("password_hash"))
                .roles(rs.getString("authority")).build(), name)
            .stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("Login"));
    }

    @Bean SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a
                .requestMatchers("/", "/index.html", "/assets/**", "/logo.png",
                        "/impressum", "/datenschutz", "/login", "/admin", "/admin/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/landing/**", "/favicon.svg").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/landing/**", "/favicon.svg").permitAll()
                .requestMatchers("/api/token","/api/contact","/error").permitAll()
                .anyRequest().hasRole("ADMIN"))
            .exceptionHandling(e -> e.authenticationEntryPoint((req,res,x) -> res.setStatus(401)))
            .formLogin(f -> f.loginProcessingUrl("/api/login")
                .successHandler((req,res,a) -> res.setStatus(204))
                .failureHandler((req,res,x) -> res.setStatus(401)).permitAll())
            .logout(l -> l.logoutUrl("/api/logout").logoutSuccessHandler((req,res,a) -> res.setStatus(204)))
            .build();
    }
}
