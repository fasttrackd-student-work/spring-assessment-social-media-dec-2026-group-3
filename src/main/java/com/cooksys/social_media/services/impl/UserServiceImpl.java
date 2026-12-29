package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.dtos.CredentialsDto;
import com.cooksys.social_media.dtos.UserRequestDto;
import com.cooksys.social_media.dtos.UserResponseDto;
import com.cooksys.social_media.entities.Profile;
import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.exceptions.BadRequestException;
import com.cooksys.social_media.exceptions.NotAuthorizedException;
import com.cooksys.social_media.exceptions.NotFoundException;
import com.cooksys.social_media.mappers.UserMapper;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.UserService;
import com.cooksys.social_media.services.ValidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ValidateService validateService;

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
    public UserResponseDto deleteUser(String username, CredentialsDto credDto) {
        // validate that the userName exists in the database
        if (!validateService.usernameExists(username)) {
            // throw if it doesnt
            throw new NotFoundException("Supplied username does not exist.");
        } else {
            Optional<User> potentialUser = userRepository.findByCredentialsUsername(username);
            if (potentialUser.isPresent()) {
                User user = potentialUser.get();

                String queriedUsername = user.getCredentials().getUsername();
                String queriedPass = user.getCredentials().getPassword();

                // make sure that username/pass is the same as what was given in cred
                if (queriedUsername.equals(credDto.getUsername()) && queriedPass.equals(credDto.getPassword())) {
                    user.setDeleted(true);
                    return userMapper.entityToDto(userRepository.saveAndFlush(user));
                } else {
                    throw new NotAuthorizedException("Supplied credentials don't match credentials derived from username.");
                }

            } else {
                throw new NotFoundException("Supplied username does not exist.");
            }
        }
    }

    @Override
    public UserResponseDto patchUser(String username, UserRequestDto userReqDto) {
        /*
        Does: Updates the profile (body: UserRequestDto).
        Only the profile fields sent are changed: an empty profile changes nothing
        Returns: the updated UserResponseDto
        Error when: no such active user; credentials missing or don't match; profile missing
         */

        // try to find user
        Optional<User> potentialUser = userRepository.findByCredentialsUsername(username);

        if (potentialUser.isPresent()){
            User user = potentialUser.get();

            // determine if active, profiles and credentials exist, and match username in call
            if (!user.isDeleted()
                    // pretty sure the readme wants different error codes, possible refactor
                    && userReqDto.getCredentials() != null
                    && userReqDto.getProfile() != null
                    && user.getCredentials().getUsername().equals(userReqDto.getCredentials().getUsername())
                    && user.getCredentials().getPassword().equals(userReqDto.getCredentials().getPassword())
            ) {
                // update only the fields that are changed
                // I don't think email can be "", correct me if wrong
                if(userReqDto.getProfile().getEmail() != null && !userReqDto.getProfile().getEmail().isBlank()) {
                    user.getProfile().setEmail(userReqDto.getProfile().getEmail());
                }
                if(userReqDto.getProfile().getFirstName() != null) {
                    user.getProfile().setFirstName(userReqDto.getProfile().getFirstName());
                }
                if(userReqDto.getProfile().getLastName() != null) {
                    user.getProfile().setLastName(userReqDto.getProfile().getLastName());
                }
                if(userReqDto.getProfile().getPhone() != null) {
                    user.getProfile().setPhone(userReqDto.getProfile().getPhone());
                }

                return userMapper.entityToDto(userRepository.saveAndFlush(user));
            } else {
                throw new NotAuthorizedException("Username supplied doesn't match credentials");
            }

        } else {
            throw new NotFoundException("Username supplied does not exist");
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
