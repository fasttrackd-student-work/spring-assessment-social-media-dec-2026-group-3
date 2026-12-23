package com.cooksys.social_media.mappers;

import com.cooksys.social_media.dtos.UserRequestDto;
import com.cooksys.social_media.dtos.UserResponseDto;
import com.cooksys.social_media.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    // need additional mapping because embedded object
    // see: https://mapstruct.org/documentation/stable/reference/html/#mapping-nested-bean-properties-to-current-target
    @Mapping(source = "credentials.username", target = "username")
    UserResponseDto entityToDto(User user);

    List<UserResponseDto> entitiesToDtos(List<User> users);

    User requestToEntity(UserRequestDto userRequestDto);

}
