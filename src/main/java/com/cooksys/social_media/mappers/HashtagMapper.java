package com.cooksys.social_media.mappers;


import java.util.List;

import org.mapstruct.Mapper;

import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.dtos.HashtagDto;

@Mapper(componentModel = "spring")
public interface HashtagMapper {

    HashtagDto entityToResponseDto(Hashtag hashtag);
    List<HashtagDto> entitiesToResponseDtos(List<Hashtag> hashtags);
}
