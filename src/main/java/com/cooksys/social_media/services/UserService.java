package com.cooksys.social_media.services;

import com.cooksys.social_media.dtos.CredentialsDto;
import com.cooksys.social_media.dtos.UserRequestDto;
import com.cooksys.social_media.dtos.UserResponseDto;
import com.cooksys.social_media.dtos.CredentialsDto;

import java.util.List;

import com.cooksys.social_media.dtos.CredentialsDto;
import com.cooksys.social_media.dtos.TweetResponseDto;

public interface UserService {
    public UserResponseDto postUser(UserRequestDto userReqDto);

    public UserResponseDto deleteUser(String username, CredentialsDto credDto);

    public UserResponseDto patchUser(String username, UserRequestDto userReqDto);

    public void followUser(String username, CredentialsDto credDto);

    public void unfollowUser(String username, CredentialsDto credDto);

    public List<UserResponseDto> getFollowers(String username);

    public List<UserResponseDto> getFollowing(String username);

    public List<UserResponseDto> getAllUsers();

    public UserResponseDto getUserByUsername(String username);
    public boolean validateCredentials(CredentialsDto credentials);

    public List<TweetResponseDto> getFeed(String username);
}
