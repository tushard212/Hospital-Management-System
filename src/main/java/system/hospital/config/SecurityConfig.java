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
import org.springframework.http.HttpMethod;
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
                                        "/api/users/*",
                                        "/api/users/*/update",
                                        "/api/auth/change-password"
                                ).permitAll()
//                                .requestMatchers(HttpMethod.POST, "/api/auth/login").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "LABTECH")
                                .requestMatchers(HttpMethod.POST, "/api/auth/*/approve").hasRole("ADMIN")

                                //user controller
//                                .requestMatchers(HttpMethod.PUT, "/api/users/*/update").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "LABTECH")
//                                .requestMatchers(HttpMethod.GET, "/api/users/*").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "LABTECH")
                                .requestMatchers(HttpMethod.DELETE, "/api/users/*/delete").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/users/patients").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/users/labtech").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/users/doctors").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/users/admins").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/users/by-username").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/users/by-email").hasRole("ADMIN")

                                 //appointment controller
                                .requestMatchers(HttpMethod.GET, "/api/appointments/*").hasAnyRole("ADMIN","DOCTOR")
                                .requestMatchers(HttpMethod.PUT, "/api/appointments/*/update").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.GET, "/api/appointments/schedule").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.POST, "/api/appointments/book").hasAnyRole("ADMIN", "PATIENT")
                                .requestMatchers(HttpMethod.GET, "/api/appointments/patient/*").hasAnyRole("ADMIN", "PATIENT")
                                .requestMatchers(HttpMethod.GET, "/api/appointments").hasRole("ADMIN")

                                //test-request controller
                                .requestMatchers(HttpMethod.PUT, "/api/test-requests/*/update").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.POST, "/api/test-requests/add").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.GET, "/api/test-requests/*").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.GET, "/api/test-requests/doctor/*").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.GET, "/api/test-requests").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/api/test-requests/*/delete").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.PUT, "/api/test-requests/*/assign").hasRole("ADMIN")

                                //reports controller
                                .requestMatchers(HttpMethod.PUT, "/api/reports/*/update").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers(HttpMethod.POST, "/api/reports/add").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers(HttpMethod.GET, "/api/reports/labtech/*").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers(HttpMethod.GET, "/api/reports/view/*").hasAnyRole("ADMIN", "PATIENT")
                                .requestMatchers(HttpMethod.GET, "/api/reports/*").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "LABTECH")
                                .requestMatchers(HttpMethod.DELETE, "/api/reports/*/delete").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/reports").hasRole("ADMIN")

                                //prescription controller
                                .requestMatchers(HttpMethod.PUT, "/api/prescriptions/*/update").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.POST, "/api/prescriptions/add").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.GET, "/api/prescriptions/*").hasAnyRole("ADMIN", "DOCTOR","LABTECH")
                                .requestMatchers(HttpMethod.GET, "/api/prescriptions/patient/*").hasAnyRole("ADMIN", "PATIENT")
                                .requestMatchers(HttpMethod.DELETE, "/api/prescriptions/*/delete").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/prescriptions").hasRole("ADMIN")

                                //record controller
                                .requestMatchers(HttpMethod.PUT, "/api/records/*/update").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.POST, "/api/records/add").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.GET, "/api/records/*").hasAnyRole("ADMIN", "DOCTOR","LABTECH")
                                .requestMatchers(HttpMethod.GET, "/api/records/doctor/*").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers(HttpMethod.DELETE, "/api/records/*/delete").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/records").hasRole("ADMIN")

                                //test-type controller
                                .requestMatchers(HttpMethod.PUT, "/api/test-types/*/update").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers(HttpMethod.POST, "/api/test-types/add").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers(HttpMethod.GET, "/api/test-types").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers(HttpMethod.GET, "/api/test-types/*").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers(HttpMethod.DELETE, "/api/test-types/*/delete").hasRole("ADMIN")

                                //department controller
                                .requestMatchers(HttpMethod.PUT, "/api/departments/*/update").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.POST, "/api/departments/add").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/departments").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/departments/*").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/api/departments/*/delete").hasRole("ADMIN")

                                .requestMatchers("/api/auth/login", "/api/users/*/update", "/api/users/*", "/api/reports/*").hasAnyRole("ADMIN", "DOCTOR", "PATIENT", "LABTECH")
                                .requestMatchers("/api/auth/*/approve", "/api/users/*/delete", "/api/users", "/api/users/patients", "/api/users/labtech", "/api/users/doctors", "/api/users/admins", "/api/users/by-username", "/api/users/by-email", "/api/appointments/*", "/api/test-requests", "/api/prescriptions", "/api/reports", "/api/records", "/api/appointments", "/api/test-types/*/delete", "/api/test-requests/*/delete", "/api/reports/*/delete", "/api/prescriptions/*/delete", "/api/records/*/delete", "/api/test-requests/*/assign").hasRole("ADMIN")
                                .requestMatchers("/api/test-types/*/update", "/api/test-types/add", "/api/test-types", "/api/test-types/*").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers("/api/test-requests/*/update", "/api/test-requests/add", "/api/test-requests/*", "/api/test-requests/doctor/*").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers("/api/reports/*/update", "/api/reports/add", "/api/reports/labtech/*", "/api/reports/view/*").hasAnyRole("ADMIN", "LABTECH")
                                .requestMatchers("/api/records/*/update", "/api/records/add", "/api/records/*", "/api/records/doctor/*").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers("/api/prescriptions/*/update", "/api/prescriptions/add", "/api/prescriptions/*").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers("/api/departments/*/update", "/api/departments/add", "/api/departments", "/api/departments/*", "/api/departments/*/delete").hasRole("ADMIN")
                                .requestMatchers("/api/appointments/*/update", "/api/appointments/doctor/*").hasAnyRole("ADMIN", "DOCTOR")
                                .requestMatchers("/api/appointments/book", "/api/appointments/patient/*", "/api/prescriptions/patient/*").hasAnyRole("ADMIN", "PATIENT")
                                .anyRequest().authenticated()
                )
                .httpBasic(httpBasic -> httpBasic.authenticationEntryPoint(customAuthenticationEntryPoint))
//            .httpBasic(Customizer.withDefaults())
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

