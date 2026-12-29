package com.cooksys.social_media.services;

import com.cooksys.social_media.dtos.UserRequestDto;
import com.cooksys.social_media.dtos.UserResponseDto;

public interface UserService {
    UserResponseDto postUser(UserRequestDto userReqDto);
}
