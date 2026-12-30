package com.cooksys.social_media.services.impl;

import org.springframework.stereotype.Service;

import com.cooksys.social_media.dtos.CredentialsDto;
import com.cooksys.social_media.dtos.TweetResponseDto;
import com.cooksys.social_media.dtos.TweetRequestDto;
import com.cooksys.social_media.dtos.HashtagDto;
import com.cooksys.social_media.dtos.UserResponseDto;
import com.cooksys.social_media.entities.Tweet;
import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.exceptions.NotAuthorizedException;
import com.cooksys.social_media.exceptions.NotFoundException;
import com.cooksys.social_media.dtos.ContextDto;


import com.cooksys.social_media.services.TweetService;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

import com.cooksys.social_media.repositories.TweetRepository;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.mappers.TweetMapper;


@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    final private TweetRepository tweetRepository;
    final private TweetMapper tweetMapper;
    final private UserRepository userRepository;

    @Override
    public List<TweetResponseDto> getTweets(){
        return tweetMapper.entitiesToDtos(tweetRepository.findAllByDeletedFalseOrderByPostedDesc());
    }

    @Override
    public TweetResponseDto createTweet(TweetRequestDto tweetRequestDto){
        return null;
    }

    @Override
    public TweetResponseDto getTweetById(Long id){
        return null;
    }

    @Override
    public TweetResponseDto deleteTweetById(Long id, CredentialsDto credentials){
        return null;
    }

    @Override
    public void likeTweet(Long id, CredentialsDto credentials){
        Optional<Tweet> result = tweetRepository.findById(id);
        if(result.isEmpty() || result.get().isDeleted()){
            throw new NotFoundException("Tweet not found");
        }
        if (credentials == null) {
            throw new NotAuthorizedException("Missing credentials");
        }
        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(credentials.getUsername());
        if (user == null || !user.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new NotAuthorizedException("Invalid credentials");
        }
        if (!user.getLikedTweets().contains(result.get())) {
            user.getLikedTweets().add(result.get());
            userRepository.saveAndFlush(user);
        }
    }

    @Override
    public TweetResponseDto replyTweet(Long id, TweetRequestDto tweetRequestDto){
        return null;
    }

    @Override
    public TweetResponseDto repostTweet(Long id, CredentialsDto credentials){
        return null;
    }

    @Override
    public List<HashtagDto> getTweetTags(Long id){
        return null;
    }

    @Override
    public List<UserResponseDto> getTweetLikes(Long id){
        return null;
    }

    @Override
    public ContextDto getTweetContext(Long id){
        return null;
    }

    @Override
    public List<TweetResponseDto> getTweetReplies(Long id){
        return null;
    }

    @Override
    public List<TweetResponseDto> getTweetReposts(Long id){
        return null;
    }

    @Override
    public List<UserResponseDto> getTweetMentions(Long id){
        return null;
    }
}
