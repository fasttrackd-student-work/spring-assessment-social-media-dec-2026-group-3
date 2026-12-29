package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.dtos.UserRequestDto;
import com.cooksys.social_media.dtos.UserResponseDto;
import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.exceptions.BadRequestException;
import com.cooksys.social_media.exceptions.NotAuthorizedException;
import com.cooksys.social_media.exceptions.NotFoundException;
import com.cooksys.social_media.mappers.UserMapper;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponseDto postUser(UserRequestDto userReqDto) {

        // check for req body (credentials/profile) empty
        if (userReqDto.getCredentials() == null || userReqDto.getProfile() == null) {
            throw new BadRequestException("Empty body in user request.");
        }

        // save some typing
        String reqUsername = userReqDto.getCredentials().getUsername();
        String reqPassword = userReqDto.getCredentials().getPassword();
        String reqEmail = userReqDto.getProfile().getEmail();

        // check username, password or email missing
        if (reqUsername == null || reqUsername.isBlank()) {
            throw new BadRequestException("User provided has no username.");
        }
        if (reqPassword == null || reqPassword.isBlank()) {
            throw new BadRequestException("User provided has no password.");
        }
        if (reqEmail == null || reqEmail.isBlank()) {
            throw new BadRequestException("User provided has no email");
        }

        // attempt to lookup by username
        Optional<User> potentialUser = userRepository.findByCredentialsUsername(reqUsername);

        if (potentialUser.isPresent()) {

            User user = potentialUser.get();

            // if user already exists and is not deleted, throw
            if (!user.isDeleted()) {
                throw new BadRequestException("Active user already exists.");
            }
            // if user already exists and the password is the same, flip flag
            else if (user.getCredentials().getPassword().equals(reqPassword)) {
                user.setDeleted(false);
                return userMapper.entityToDto(userRepository.saveAndFlush(user));
            }
            // otherwise throw, passwords should match
            else {
                throw new NotAuthorizedException("Password of another user must match.");
            }

        }
        // if user not found, post a new user
        else {
            User newUser = userMapper.requestToEntity(userReqDto);
            return userMapper.entityToDto(userRepository.saveAndFlush(newUser));
        }

    }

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
}
