package com.cooksys.social_media.services;

import java.util.List;

import com.cooksys.social_media.dtos.UserResponseDto;

public interface UserService {
    public List<UserResponseDto> getAllUsers();
    public UserResponseDto getUserByUsername(String username);
}
