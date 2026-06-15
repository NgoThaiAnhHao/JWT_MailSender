package com.springboot.jobportal.service;

import com.springboot.jobportal.dto.AuthenticationResponseDto;
import com.springboot.jobportal.dto.LoginRequestDto;
import com.springboot.jobportal.dto.RegisterRequestDto;
import com.springboot.jobportal.entity.User;
import com.springboot.jobportal.entity.UserType;
import com.springboot.jobportal.entity.VerificationToken;
import com.springboot.jobportal.enums.UserTypeRoleEnum;
import com.springboot.jobportal.repository.UserRepository;
import com.springboot.jobportal.repository.VerificationRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.UUID;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
    
    private final UserRepository userRepository;
    private final UserTypeService userTypeService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;
    private final CustomUserDetailService customUserDetailService;
    private final MailService mailService;
    private final VerificationRepository verificationRepository;

    public AuthenticationServiceImpl(UserRepository userRepository, UserTypeService userTypeService, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JWTService jwtService, CustomUserDetailService customUserDetailService, MailService mailService, VerificationRepository verificationRepository) {
        this.userRepository = userRepository;
        this.userTypeService = userTypeService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.customUserDetailService = customUserDetailService;
        this.mailService = mailService;
        this.verificationRepository = verificationRepository;
    }

    @Override
    @Transactional
    public void register(RegisterRequestDto registerRequestDto) throws Exception {
        // Checking is user input ADMIN role
        if (registerRequestDto.getUserTypeRole() == UserTypeRoleEnum.ADMIN) {
            throw new IllegalArgumentException("CANNOT REGISTER AS ADMIN");
        }

        // Checking duplicate email
        if (isEmailExist(registerRequestDto.getEmail())) {
            throw new Exception(
                    String.format("EMAIL ALREADY EXISTS (EMAIL=%s)", registerRequestDto.getEmail())
            );
        }

        User user = buildNewUser(registerRequestDto);

        String token = UUID.randomUUID().toString();

        VerificationToken verificationToken =
                new VerificationToken();

        verificationToken.setToken(token);
        verificationToken.setUser(user);

        verificationRepository.save(verificationToken);


        String verificationLink = "http://localhost:8080/api/auth/verify?token=" + token;
        mailService.sendEmail(registerRequestDto.getEmail(), "VERIFICATION", verificationLink);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public AuthenticationResponseDto login(LoginRequestDto loginRequestDto) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(), loginRequestDto.getPassword())
            );
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }

        // Checking email
        UserDetails userDetails =
                customUserDetailService.loadUserByUsername(
                        loginRequestDto.getEmail()
                );


        // Create JWT Token
        String jwtToken = jwtService.generateToken(new HashMap<>(), userDetails);

        return new AuthenticationResponseDto(jwtToken);
    }

    private User buildNewUser(RegisterRequestDto registerRequestDto) {
        User user = new User();

        user.setProvider(registerRequestDto.getProvider());
        user.setEmail(registerRequestDto.getEmail());
        user.setPassword(
                passwordEncoder.encode(registerRequestDto.getPassword())
        );
        user.setUserType(initialUserType(registerRequestDto.getUserTypeRole()));
        user.setEnabled(false);

        return user;
    }

    private boolean isEmailExist(String email) {
        return userRepository
                .findByEmail(email)
                .isPresent();
    }

    private UserType initialUserType(UserTypeRoleEnum userTypeRoleEnum) {
        // Checking is a first user in db
        if (userRepository.count() == 0) {
            // Find ADMIN from db
            return userTypeService.findByUserTypeRole(UserTypeRoleEnum.ADMIN);
        }

        // Other case
        return userTypeService.findByUserTypeRole(userTypeRoleEnum);
    }
}
