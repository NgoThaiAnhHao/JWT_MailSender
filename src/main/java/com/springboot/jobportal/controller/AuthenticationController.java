package com.springboot.jobportal.controller;

import com.springboot.jobportal.dto.AuthenticationResponseDto;
import com.springboot.jobportal.dto.LoginRequestDto;
import com.springboot.jobportal.dto.RegisterRequestDto;
import com.springboot.jobportal.entity.User;
import com.springboot.jobportal.entity.VerificationToken;
import com.springboot.jobportal.repository.UserRepository;
import com.springboot.jobportal.repository.VerificationRepository;
import com.springboot.jobportal.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final VerificationRepository verificationRepository;

    public AuthenticationController(AuthenticationService authenticationService, UserRepository userRepository, VerificationRepository verificationRepository) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.verificationRepository = verificationRepository;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/register")
    public void register(@Valid @RequestBody RegisterRequestDto registerRequestDto) throws Exception {
        authenticationService.register(registerRequestDto);
    }

    @Operation(summary = "Login a user")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/login")
    public AuthenticationResponseDto login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        return authenticationService.login(loginRequestDto);
    }

    @GetMapping("/verify")
    public String verifyEmail(
            @RequestParam String token
    ) {

        VerificationToken verificationToken =
                verificationRepository
                        .findByToken(token)
                        .orElseThrow();

        User user = verificationToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        return "ACCOUNT VERIFIED";
    }

    @GetMapping("/view-all-verify")
    public List<VerificationToken> viewAll() {
        return verificationRepository.findAll();
    }
}
