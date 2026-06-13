package com.taller.Ecoomerse.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum RolEnum {
    ADMIN(1L),
    CLIENTE(2L);



    private final Long id;
}