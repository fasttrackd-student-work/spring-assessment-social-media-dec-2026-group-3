package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.dtos.UserResponseDto;
import com.cooksys.social_media.dtos.CredentialsDto;
import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.exceptions.*;
import com.cooksys.social_media.mappers.UserMapper;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.UserService;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    @Override
    public List<UserResponseDto> getAllUsers() {
        return userMapper.entitiesToDtos(userRepository.findAllByDeletedFalse());
    }
    @Override
    public UserResponseDto getUserByUsername(String username) {
        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(username);
        if (user == null) {
            throw new NotFoundException("User not found");
        }
        return userMapper.entityToDto(user);
    }

    @Override
    public boolean validateCredentials(CredentialsDto credentials){

        if(credentials == null || credentials.getUsername() == null || credentials.getPassword() == null){
            throw new NotAuthorizedException("Null Credential");
        }

        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(credentials.getUsername());

        if (user == null) {
            throw new NotAuthorizedException("Username Not Found");

        }

        if (!user.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new NotAuthorizedException("Wrong Password");
        }

        return true;
    }
}
