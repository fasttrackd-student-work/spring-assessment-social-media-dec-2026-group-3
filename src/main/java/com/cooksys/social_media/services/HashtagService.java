package com.cooksys.social_media.services;


import com.cooksys.social_media.dtos.HashtagDto;
import com.cooksys.social_media.dtos.TweetResponseDto;

import java.util.List;

public interface HashtagService {
    List<HashtagDto> getAllHashtag();

    List<TweetResponseDto> getTweetsByLabel(String label);

}
