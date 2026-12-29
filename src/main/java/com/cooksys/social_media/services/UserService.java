package com.cooksys.social_media.services;

import com.cooksys.social_media.dtos.UserRequestDto;
import com.cooksys.social_media.dtos.UserResponseDto;

import java.util.List;

public interface UserService {
    UserResponseDto postUser(UserRequestDto userReqDto);

    public List<UserResponseDto> getAllUsers();

    public UserResponseDto getUserByUsername(String username);
}
