//package system.hospital.config;//package system.hospital.config;
////
////import org.springframework.context.annotation.Bean;
////import org.springframework.context.annotation.Configuration;
////import org.springframework.security.config.Customizer;
////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
////import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
////import org.springframework.security.web.SecurityFilterChain;
////
////@Configuration
////@EnableWebSecurity
////public class SecurityConfig {
////    @Bean
////    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
////
////
////
////        httpSecurity
////                .authorizeHttpRequests(authorize->authorize.anyRequest().authenticated())
////                .oauth2Login(Customizer.withDefaults()); //here it'll throw error as google is not the only oAuth client
////
////
////
////
////
////
////        return httpSecurity.build();
////    }
////}
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.web.SecurityFilterChain;
//
//import static org.springframework.security.config.Customizer.withDefaults;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF for stateless REST APIs
//                .authorizeHttpRequests(auth -> auth
//                        // Permit access to Swagger UI and API docs endpoints
//                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
//                        .anyRequest().authenticated() // Secure all other application endpoints
//                )
//                .httpBasic(withDefaults()); // Enable HTTP Basic Authentication
//
//        return http.build();
//    }
//
//    // Note: A PasswordEncoder bean and user details (in-memory or custom) are also required for basic auth to function.
//}