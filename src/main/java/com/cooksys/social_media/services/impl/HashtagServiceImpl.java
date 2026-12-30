package com.cooksys.social_media.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cooksys.social_media.dtos.HashtagDto;
import com.cooksys.social_media.dtos.TweetResponseDto;
import com.cooksys.social_media.mappers.HashtagMapper;
import com.cooksys.social_media.repositories.HashtagRepository;
import com.cooksys.social_media.services.HashtagService;
import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.exceptions.NotFoundException;
import com.cooksys.social_media.mappers.TweetMapper;
import com.cooksys.social_media.repositories.TweetRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class HashtagServiceImpl implements HashtagService{

    private final HashtagRepository hashtagRepository;
    private final HashtagMapper hashtagMapper; 
    private final TweetMapper tweetMapper;
    private final TweetRepository tweetRepository;
    @Override
    public List<HashtagDto> getAllHashtag() {
        return hashtagMapper.entitiesToResponseDtos(hashtagRepository.findAll());
    }

    @Override
    public List<TweetResponseDto> getTweetsByLabel(String label) {
        Hashtag hashtag = hashtagRepository.findByLabelIgnoreCase(label);
        if (hashtag == null) {
            throw new NotFoundException("Hashtag not found");
        }
        return tweetMapper.entitiesToDtos(tweetRepository.findAllByHashtagsAndDeletedFalseOrderByPostedDesc(hashtag));
    }
    
}
