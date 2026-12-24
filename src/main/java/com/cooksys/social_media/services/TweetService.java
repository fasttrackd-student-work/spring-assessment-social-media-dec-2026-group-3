package com.cooksys.social_media.services;

import java.util.List;

import com.cooksys.social_media.dtos.TweetResponseDto;
import com.cooksys.social_media.dtos.TweetRequestDto;
import com.cooksys.social_media.dtos.CredentialsDto;
import com.cooksys.social_media.dtos.HashtagDto;
import com.cooksys.social_media.dtos.ContextDto;
import com.cooksys.social_media.dtos.UserResponseDto;


public interface TweetService {

    List<TweetResponseDto> getTweets();

    TweetResponseDto createTweet(TweetRequestDto tweetRequestDto);

    TweetResponseDto getTweetById(Long id);

    TweetResponseDto deleteTweetById(Long id, CredentialsDto credentials);

    void likeTweet(Long id, CredentialsDto credentials);

    TweetResponseDto replyTweet(Long id, TweetRequestDto tweetRequestDto);

    TweetResponseDto repostTweet(Long id, CredentialsDto credentials);

    List<HashtagDto> getTweetTags(Long id);

    List<UserResponseDto> getTweetLikes(Long id);

    ContextDto getTweetContext(Long id);

    List<TweetResponseDto> getTweetReplies(Long id);

    List<TweetResponseDto> getTweetReposts(Long id);

    List<UserResponseDto> getTweetMentions(Long id);
}

    
