package system.hospital.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import system.hospital.dto.ApiResponse;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
//        ApiResponse<Void> apiResponse = new ApiResponse<>(
//                HttpStatus.UNAUTHORIZED.value(),
//                authException.getMessage(),
//                null
//        );
//        ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiResponse);
        response.getWriter().write("{\"status\":401,\"message\":\"" + authException.getMessage() + "\",\"data\":null}");
    }
}
