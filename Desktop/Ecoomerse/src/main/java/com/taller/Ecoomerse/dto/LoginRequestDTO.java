package com.taller.Ecoomerse.dto;

import lombok.Data;

@Data
public class LoginRequestDTO {
    private String username;

    private String password;

    private String rol;
}