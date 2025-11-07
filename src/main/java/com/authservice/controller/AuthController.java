package com.authservice.controller;

import com.authservice.dto.APIResponse;
import com.authservice.dto.LoginDto;
import com.authservice.dto.UserDto;
import com.authservice.service.AuthService;
import com.authservice.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")

// Instead of this annotation, we can add a constructor based dependency, but then we won't use final keyword
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final AuthenticationManager manager;

    private final JwtService jwtService;


//    http://localhost:8080/api/v1/auth/register

    @PostMapping("/register")
    public ResponseEntity<APIResponse<String>> register(@RequestBody UserDto userDto) {
        APIResponse<String> response = authService.register(userDto);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
    }

//    http://localhost:8080/api/v1/auth/login
    @PostMapping("/login")
    public ResponseEntity<APIResponse<String>> loginCheck(@RequestBody LoginDto loginDto){

        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword());


        try {

            Authentication authenticate = manager.authenticate(token);

            if(authenticate.isAuthenticated()){

                String jwtToken = jwtService.generateJwtToken(loginDto.getUsername(),
                        authenticate.getAuthorities().iterator().next().getAuthority());

                APIResponse<String> response = APIResponse.<String>builder()
                        .message("Login successful")
                        .status(200)
                        .data(jwtToken)
                        .build();
                return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        APIResponse<String> response = APIResponse.<String>builder()
                .message("Login failed")
                .status(500)
                .data("Un-authorized access")
                .build();
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));

    }
}
