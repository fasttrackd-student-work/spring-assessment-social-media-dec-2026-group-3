package com.cooksys.social_media.services.impl;

import org.springframework.stereotype.Service;

import com.cooksys.social_media.dtos.CredentialsDto;
import com.cooksys.social_media.dtos.TweetResponseDto;
import com.cooksys.social_media.dtos.TweetRequestDto;
import com.cooksys.social_media.dtos.HashtagDto;
import com.cooksys.social_media.dtos.UserResponseDto;
import com.cooksys.social_media.dtos.ContextDto;
import com.cooksys.social_media.entities.*;
import com.cooksys.social_media.exceptions.*;


import com.cooksys.social_media.services.TweetService;

import lombok.RequiredArgsConstructor;

import java.util.List;

import com.cooksys.social_media.repositories.*;
import com.cooksys.social_media.mappers.*;


@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final TweetMapper tweetMapper;
    private final HashtagMapper hashtagMapper;
    private final TweetMapper tweetMapper;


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
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if(tweet == null){
            throw new NotFoundException("No Such Active Tweet");
        }
        if (credentials == null ||
            credentials.getUsername() == null ||
            credentials.getPassword() == null) {
            throw new BadRequestException("Missing Credentials");
        }
        User author = tweet.getAuthor();
        if (!author.getCredentials().getUsername().equals(credentials.getUsername()) ||!author.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new NotAuthorizedException("Invalid Credentials");
        }

        TweetResponseDto response = tweetMapper.entityToDto(tweet);
        tweet.setDeleted(true);
        tweetRepository.saveAndFlush(tweet);

        return response;
    }

    @Override
    public void likeTweet(Long id, CredentialsDto credentials){
        return;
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
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if(tweet == null){
            throw new NotFoundException("No Such Active Tweet");
        }

        return hashtagMapper.entitiesToResponseDtos(tweet.getHashtags());
    }

    @Override
    public List<UserResponseDto> getTweetLikes(Long id){
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if(tweet == null){
            throw new NotFoundException("No Such Active Tweet");
        }
        return userMapper.entitiesToDtos(userRepository.findByLikedTweetsIdAndDeletedFalse(id));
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
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);

        if (tweet == null) {
            throw new NotFoundException("No Such Active Tweet");
        }

        List<Tweet> reposts = tweetRepository.findByRepostOf_IdAndDeletedFalse(id);

        return tweetMapper.entitiesToDtos(reposts);
    }

    @Override
    public List<UserResponseDto> getTweetMentions(Long id){
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if(tweet == null){
            throw new NotFoundException("No Such Active Tweet");
        }
        return userMapper.entitiesToDtos(tweet.getUserMentions());
    }
}
