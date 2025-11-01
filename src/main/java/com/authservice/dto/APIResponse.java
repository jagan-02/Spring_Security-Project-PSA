package com.authservice.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class APIResponse<T> {
    private String message;
    private int status;
    private T data;

}
