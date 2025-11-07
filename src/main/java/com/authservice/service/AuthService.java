package com.authservice.service;

import com.authservice.dto.APIResponse;
import com.authservice.dto.UserDto;
import com.authservice.entity.User;
import com.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public APIResponse<String> register(UserDto dto) {

//        As we can directly return the same thing, we don't need the response variable. It is shown in the next if block
        if(userRepository.existsByUsername(dto.getUsername())) {

//            Never use 'new' before .builder() method, as it is a static method, not an instance method.
        APIResponse<String> response = APIResponse.<String>builder()
                    .message("Registration Failed")
                    .status(500)
                    .data("User already exists with this username.")
                    .build();
            return response;
        }

//        Here it's shown how to return directly, called as inline variable.
        if(userRepository.existsByEmail(dto.getEmail())) {
            return APIResponse.<String>builder()
                    .message("Registration Failed")
                    .status(500)
                    .data("User already exists with this email.")
                    .build();
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        userRepository.save(user);

        return APIResponse.<String>builder()
                .message("Registration Done")
                .status(201)
                .data("User created successfully.")
                .build();
    }

}
