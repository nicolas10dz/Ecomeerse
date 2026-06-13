package com.taller.Ecoomerse.dto;

import lombok.Data;

@Data
public class RegisterRequestDTO {
    private String username;
    private String password;
    private Long rol;
}