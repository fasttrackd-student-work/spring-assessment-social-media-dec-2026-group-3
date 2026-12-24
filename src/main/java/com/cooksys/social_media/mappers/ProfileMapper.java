package com.cooksys.social_media.mappers;

import org.mapstruct.Mapper;

import com.cooksys.social_media.entities.Profile;
import com.cooksys.social_media.dtos.ProfileDto;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    Profile requestDtoToEntity(ProfileDto dto);

    ProfileDto entityToResponseDto(Profile profile);
}