package com.cooksys.social_media.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cooksys.social_media.dtos.HashtagDto;
import com.cooksys.social_media.dtos.TweetResponseDto;
import com.cooksys.social_media.services.HashtagService;

@Service
public class HashtagServiceImpl implements HashtagService{

    @Override
    public List<HashtagDto> getAllHashtag() {
        // TODO: implement in the get tags endpoint issue
        return null;
    }

    @Override
    public List<TweetResponseDto> getTweetsByLabel(String label) {
        // TODO: implement in the get tags endpoint issue
        return null;
    }
    
}
