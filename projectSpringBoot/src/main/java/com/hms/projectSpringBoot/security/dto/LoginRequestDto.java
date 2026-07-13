package com.hms.projectSpringBoot.security.dto;

public record LoginRequestDto(String email, String password, String totpCode) {
}