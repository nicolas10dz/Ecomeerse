package com.taller.Ecoomerse.dto;

import lombok.Data;

@Data
public class LoginResponseDTO extends MessageResponseDTO{
    private String jwt;
}
