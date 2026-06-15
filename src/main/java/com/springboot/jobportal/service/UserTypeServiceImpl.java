package com.springboot.jobportal.service;

import com.springboot.jobportal.entity.UserType;
import com.springboot.jobportal.enums.UserTypeRoleEnum;
import com.springboot.jobportal.repository.UserTypeRepository;
import org.springframework.stereotype.Service;

@Service
public class UserTypeServiceImpl implements UserTypeService {

    private final UserTypeRepository userTypeRepository;

    public UserTypeServiceImpl(UserTypeRepository userTypeRepository) {
        this.userTypeRepository = userTypeRepository;
    }

    @Override
    public UserType findByUserTypeRole(UserTypeRoleEnum userTypeRoleEnum) {
        return userTypeRepository
                .findByUserTypeRole(userTypeRoleEnum)
                .orElseThrow(() ->
                        new RuntimeException(
                                String.format("USER TYPE NOT FOUND (ROLE=%s)", userTypeRoleEnum.toString())
                        )
                );
    }
}
