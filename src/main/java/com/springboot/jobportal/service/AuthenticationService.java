package com.springboot.jobportal.service;

import com.springboot.jobportal.dto.AuthenticationResponseDto;
import com.springboot.jobportal.dto.LoginRequestDto;
import com.springboot.jobportal.dto.RegisterRequestDto;

public interface AuthenticationService {
    void register(RegisterRequestDto registerRequestDto) throws Exception;

    AuthenticationResponseDto login(LoginRequestDto loginRequestDto);
}
