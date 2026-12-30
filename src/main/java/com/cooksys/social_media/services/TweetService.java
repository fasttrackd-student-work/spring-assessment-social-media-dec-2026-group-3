package com.cooksys.social_media.services;

import com.cooksys.social_media.dtos.*;

import java.util.List;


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

    
