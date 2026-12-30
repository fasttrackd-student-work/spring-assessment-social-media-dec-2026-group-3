package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.dtos.*;
import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.entities.Tweet;
import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.exceptions.BadRequestException;
import com.cooksys.social_media.exceptions.NotAuthorizedException;
import com.cooksys.social_media.exceptions.NotFoundException;
import com.cooksys.social_media.mappers.HashtagMapper;
import com.cooksys.social_media.mappers.TweetMapper;
import com.cooksys.social_media.mappers.UserMapper;
import com.cooksys.social_media.repositories.HashtagRepository;
import com.cooksys.social_media.repositories.TweetRepository;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.TweetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;
    private final UserMapper userMapper;
    private final HashtagMapper hashtagMapper;
    private final TweetMapper tweetMapper;

    @Override
    public List<TweetResponseDto> getTweets() {
        return tweetMapper.entitiesToDtos(tweetRepository.findAllByDeletedFalseOrderByPostedDesc());
    }

    @Override
    public TweetResponseDto createTweet(TweetRequestDto tweetRequestDto) {
        return createTweet(tweetRequestDto, null);
    }

    private TweetResponseDto createTweet(TweetRequestDto tweetRequestDto, Tweet inReplyTo) {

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

        if (author == null || !author.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new NotAuthorizedException("Invalid Credentials");
        }

        Tweet tweet = new Tweet();
        tweet.setAuthor(author);
        tweet.setContent(tweetRequestDto.getContent());
        tweet.setInReplyTo(inReplyTo);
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
            } else {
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
    public TweetResponseDto getTweetById(Long id) {
        Optional<Tweet> result = tweetRepository.findById(id);
        if (result.isEmpty() || result.get().isDeleted()) {
            throw new NotFoundException("Tweet not found");
        }
        return tweetMapper.entityToDto(result.get());
    }

    @Override
    public TweetResponseDto deleteTweetById(Long id, CredentialsDto credentials) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) {
            throw new NotFoundException("No Such Active Tweet");
        }
        if (credentials == null ||
                credentials.getUsername() == null ||
                credentials.getPassword() == null) {
            throw new BadRequestException("Missing Credentials");
        }
        User author = tweet.getAuthor();
        if (!author.getCredentials().getUsername().equals(credentials.getUsername()) || !author.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new NotAuthorizedException("Invalid Credentials");
        }

        TweetResponseDto response = tweetMapper.entityToDto(tweet);
        tweet.setDeleted(true);
        tweetRepository.saveAndFlush(tweet);

        return response;
    }

    @Override
    public void likeTweet(Long id, CredentialsDto credentials) {
        Optional<Tweet> result = tweetRepository.findById(id);
        if (result.isEmpty() || result.get().isDeleted()) {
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
    public TweetResponseDto replyTweet(Long id, TweetRequestDto tweetRequestDto) {
        Tweet originalTweet = tweetRepository.findByIdAndDeletedFalse(id);

        if (originalTweet == null) {
            throw new NotFoundException("No Such Active Tweet");
        }

        return createTweet(tweetRequestDto, originalTweet);
    }

    @Override
    public TweetResponseDto repostTweet(Long id, CredentialsDto credentials) {
        Tweet originalTweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (originalTweet == null) {
            throw new NotFoundException("No Such Active Tweet");
        }

        if (credentials == null || credentials.getUsername() == null || credentials.getPassword() == null) {
            throw new BadRequestException("Missing Credentials");
        }

        User author = userRepository.findByCredentialsUsernameAndDeletedFalse(credentials.getUsername());

        if (author == null || !author.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new NotAuthorizedException("Invalid Credentials");
        }

        Tweet repost = new Tweet();
        repost.setAuthor(author);
        repost.setRepostOf(originalTweet);

        repost = tweetRepository.saveAndFlush(repost);

        return tweetMapper.entityToDto(repost);
    }

    @Override
    public List<HashtagDto> getTweetTags(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) {
            throw new NotFoundException("No Such Active Tweet");
        }

        return hashtagMapper.entitiesToResponseDtos(tweet.getHashtags());
    }

    @Override
    public List<UserResponseDto> getTweetLikes(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) {
            throw new NotFoundException("No Such Active Tweet");
        }
        return userMapper.entitiesToDtos(userRepository.findByLikedTweetsIdAndDeletedFalse(id));
    }

    @Override
    public ContextDto getTweetContext(Long id) {
        // Context: target is the tweet itself. before is the chain of tweets it replies to,
        // oldest first. after is every reply below it, including replies to replies, flattened
        // into one list, oldest first. Deleted tweets are left out, but replies below a deleted tweet still count.

        // need to get a tweet from the id
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        // need collection of tweets it replies to

        // need collection of tweets that reply to it

        if (tweet == null) {
            throw new NotFoundException("Could not find tweet.");
        }

        /*
            what fields I need
            private TweetResponseDto target;
            private List<TweetResponseDto> before; <- chain of tweets it replies to
            private List<TweetResponseDto> after; <- chain of tweets that reply to it
         */

        List<Tweet> before = new ArrayList<>();
        Tweet current = tweet;

        // traverse upwards through replies until none left
        while(current.getInReplyTo() != null) {
            current = current.getInReplyTo();
            // cant add deleted tweets
            if (!current.isDeleted()){
                before.add(current);
            }
        }

        Collections.reverse(before);

        List<Tweet> after = tweetRepository.findAllByInReplyToAndDeletedFalseOrderByPostedDesc(tweet);

        // need to produce a contextDto to return
        ContextDto context = new ContextDto();

        context.setTarget(tweetMapper.entityToDto(tweet));
        context.setAfter(tweetMapper.entitiesToDtos(after));
        context.setBefore(tweetMapper.entitiesToDtos(before));

        return context;
    }

    @Override
    public List<TweetResponseDto> getTweetReplies(Long id) {
        Optional<Tweet> result = tweetRepository.findById(id);
        if (result.isEmpty() || result.get().isDeleted()) {
            throw new NotFoundException("Tweet with id " + id + " not found");
        }
        return tweetMapper.entitiesToDtos(tweetRepository.findAllByInReplyToAndDeletedFalseOrderByPostedDesc(result.get()));
    }

    @Override
    public List<TweetResponseDto> getTweetReposts(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);

        if (tweet == null) {
            throw new NotFoundException("No Such Active Tweet");
        }

        List<Tweet> reposts = tweetRepository.findByRepostOf_IdAndDeletedFalse(id);

        return tweetMapper.entitiesToDtos(reposts);
    }

    @Override
    public List<UserResponseDto> getTweetMentions(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) {
            throw new NotFoundException("No Such Active Tweet");
        }
        return userMapper.entitiesToDtos(tweet.getUserMentions());
    }
}
