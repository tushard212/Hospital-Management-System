//package system.hospital.config;//package system.hospital.config;//package system.hospital.config;

//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.web.SecurityFilterChain;
//
//import static org.springframework.security.config.Customizer.withDefaults;
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    @Autowired
//    private CustomAuthenticationProvider customAuthenticationProvider;
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(AbstractHttpConfigurer::disable)
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html","/api/auth/login").permitAll()
//                        .anyRequest().authenticated()
//                )
//                .httpBasic(withDefaults())
//
//        return http.build();
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
//        return http.getSharedObject(AuthenticationManagerBuilder.class)
//                .authenticationProvider((AuthenticationProvider) customAuthenticationProvider)
//                .build();
//    }
//}

package system.hospital.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    @Autowired
    private CustomAuthenticationProvider customAuthenticationProvider;

    @Autowired
    private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/v3/api-docs/**",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/swagger-resources/**",
                            "/webjars/**",
                            "/api/auth/login",
                            "/api/users/register",
                            "/api/auth/change-password"
                    ).permitAll()
                    .requestMatchers("/api/auth/login","/api/users/*/update","/api/users/*","/api/reports/*").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "LABTECH")
                    .requestMatchers("/api/auth/*/approve","/api/users/*/delete","/api/users","/api/users/patients","/api/users/labtech","/api/users/doctors","/api/users/admins","/api/users/by-username","/api/users/by-email","/api/appointments/*","/api/test-requests","/api/prescriptions","/api/reports","/api/records","/api/appointments","/api/test-types/*/delete","/api/test-requests/*/delete","/api/reports/*/delete","/api/prescriptions/*/delete","/api/records/*/delete","/api/test-requests/*/assign").hasRole("ADMIN")
                    .requestMatchers("/api/test-types/*/update","/api/test-types/add","/api/test-types","/api/test-types/*").hasAnyRole("ADMIN","LABTECH")
                    .requestMatchers("/api/test-requests/*/update","/api/test-requests/add","/api/test-requests/*","/api/test-requests/doctor/*").hasAnyRole("ADMIN","DOCTOR")
                    .requestMatchers("/api/reports/*/update","/api/reports/add","/api/reports/labtech/*","/api/reports/view/*").hasAnyRole("ADMIN","LABTECH")
                    .requestMatchers("/api/records/*/update","/api/records/add","/api/records/*","/api/records/doctor/*").hasAnyRole("ADMIN","DOCTOR")
                    .requestMatchers("/api/prescriptions/*/update","/api/prescriptions/add","/api/prescriptions/*").hasAnyRole("ADMIN","DOCTOR")
                    .requestMatchers("/api/departments/*/update","/api/departments/add","/api/departments","/api/departments/*","/api/departments/*/delete").hasRole("ADMIN")
                    .requestMatchers("/api/appointments/*/update","/api/appointments/doctor/*").hasAnyRole("ADMIN","DOCTOR")
                    .requestMatchers("/api/appointments/add","/api/appointments/patient/*","/api/prescriptions/patient/*").hasAnyRole("ADMIN","PATIENT")
                    .anyRequest().authenticated()
            )
            .httpBasic(httpBasic->httpBasic.authenticationEntryPoint(customAuthenticationEntryPoint))
//            .httpBasic(Customizer.withDefaults())
//                / Specific access for other roles
//                        .requestMatchers("/api/test-requests/*/update", "/api/test-requests/add", "/api/test-requests/*", "/api/test-requests/doctor/*").hasAnyRole("ADMIN","DOCTOR")
//                .requestMatchers("/api/records/*/update", "/api/records/add", "/api/records/*", "/api/records/doctor/*").hasAnyRole("ADMIN","DOCTOR")
//                .requestMatchers("/api/prescriptions/*/update", "/api/prescriptions/add", "/api/prescriptions/*").hasAnyRole("ADMIN","DOCTOR")
//                .requestMatchers("/api/appointments/*/update", "/api/appointments/doctor/*").hasAnyRole("ADMIN","DOCTOR")
//                .requestMatchers("/api/test-types/*/update", "/api/test-types/add", "/api/test-types", "/api/test-types/*").hasAnyRole("ADMIN","LABTECH")
//                .requestMatchers("/api/reports/*/update", "/api/reports/add", "/api/reports/labtech/*").hasAnyRole("ADMIN","LABTECH")
//                .requestMatchers("/api/appointments/add","/api/reports/view/*", "/api/appointments/patient/*", "/api/prescriptions/patient/*").hasAnyRole("ADMIN","PATIENT")
//
//                // Shared access
//                .requestMatchers("/api/users/register", "/api/auth/login", "/api/users/*/update", "/api/users/*", "/api/auth/change-password", "/api/reports/*").hasAnyRole("ADMIN","DOCTOR", "PATIENT", "LABTECH")
                // All other requests require authentication
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .authenticationProvider(customAuthenticationProvider)
                .build();
    }
}

