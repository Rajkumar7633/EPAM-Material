package com.epam.edp.demo.mapper;

import com.epam.edp.demo.dto.auth.SignInResponseDTO;
import com.epam.edp.demo.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public SignInResponseDTO toSignInResponse(UserEntity user, String token) {
        return new SignInResponseDTO(
                token,
                user.getRole(),
                user.getFirstName() + " " + user.getLastName(),
                user.getEmail()
        );
    }
}
