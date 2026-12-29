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

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.sql.Timestamp;

import com.cooksys.social_media.repositories.*;
import com.cooksys.social_media.mappers.*;


@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;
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
        if (tweetRequestDto == null || tweetRequestDto.getContent() == null || tweetRequestDto.getContent().isBlank()) {
            throw new BadRequestException("Missing Content");
        }

        CredentialsDto credentials = tweetRequestDto.getCredentials();
        if (credentials == null ||
            credentials.getUsername() == null ||
            credentials.getPassword() == null) {
            throw new NotAuthorizedException("Missing Credentials");
        }

        User author = userRepository.findByCredentialsUsernameAndDeletedFalse(credentials.getUsername());

        if (author == null ||!author.getCredentials().getPassword().equals(credentials.getPassword())) {
          throw new NotAuthorizedException("Invalid Credentials");
        }

        Tweet tweet = new Tweet();
        tweet.setAuthor(author);
        tweet.setContent(tweetRequestDto.getContent());
        List<User> mentionedUsers = new ArrayList<>();

        Pattern mentionPattern = Pattern.compile("@([A-Za-z0-9_]+)");
        Matcher mentionMatcher = mentionPattern.matcher(tweetRequestDto.getContent());

        while (mentionMatcher.find()) {
            String username = mentionMatcher.group(1);

            User mentionedUser = userRepository.findByCredentialsUsernameAndDeletedFalse(username);
            if (mentionedUser != null && !mentionedUsers.contains(mentionedUser)) {
                mentionedUsers.add(mentionedUser);
            }
        }

        tweet.setUserMentions(mentionedUsers);

        List<Hashtag> hashtags = new ArrayList<>();

        Pattern hashtagPattern = Pattern.compile("#([A-Za-z0-9_]+)");
        Matcher hashtagMatcher = hashtagPattern.matcher(tweetRequestDto.getContent());

        Timestamp now = new Timestamp(System.currentTimeMillis());

        while (hashtagMatcher.find()) {
            String label = hashtagMatcher.group(1);

            Hashtag hashtag = hashtagRepository.findByLabelIgnoreCase(label);

            if (hashtag == null) {
                hashtag = new Hashtag();
                hashtag.setLabel(label);
                hashtag.setFirstUsed(now);
                hashtag.setLastUsed(now);

                hashtag = hashtagRepository.saveAndFlush(hashtag);
            } 
            else {
                hashtag.setLastUsed(now);
                hashtagRepository.saveAndFlush(hashtag);
            }

            if (!hashtags.contains(hashtag)) {
                hashtags.add(hashtag);
            }
        }

        tweet.setHashtags(hashtags);

        tweet = tweetRepository.saveAndFlush(tweet);

        return tweetMapper.entityToDto(tweet);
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
