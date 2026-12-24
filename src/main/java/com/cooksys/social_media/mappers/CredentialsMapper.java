package com.cooksys.social_media.mappers;

import org.mapstruct.Mapper;

import com.cooksys.social_media.entities.Credentials;
import com.cooksys.social_media.dtos.CredentialsDto;

@Mapper(componentModel = "spring")
public interface CredentialsMapper {

    Credentials requestDtoToEntity(CredentialsDto dto);

}
