package com.cooksys.social_media.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cooksys.social_media.dtos.HashtagDto;
import com.cooksys.social_media.dtos.TweetResponseDto;
import com.cooksys.social_media.mappers.HashtagMapper;
import com.cooksys.social_media.repositories.HashtagRepository;
import com.cooksys.social_media.services.HashtagService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class HashtagServiceImpl implements HashtagService{

    private final HashtagRepository hashtagRepository;
    private final HashtagMapper hashtagMapper; 
    @Override
    public List<HashtagDto> getAllHashtag() {
        return hashtagMapper.entitiesToResponseDtos(hashtagRepository.findAll());
    }

    @Override
    public List<TweetResponseDto> getTweetsByLabel(String label) {
        // TODO: implement in #60 the get tags endpoint issue
        return null;
    }
    
}
