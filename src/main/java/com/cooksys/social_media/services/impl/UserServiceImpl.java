package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.dtos.CredentialsDto;
import com.cooksys.social_media.dtos.TweetResponseDto;
import com.cooksys.social_media.dtos.UserRequestDto;
import com.cooksys.social_media.dtos.UserResponseDto;
import com.cooksys.social_media.entities.Tweet;
import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.exceptions.BadRequestException;
import com.cooksys.social_media.exceptions.NotAuthorizedException;
import com.cooksys.social_media.exceptions.NotFoundException;
import com.cooksys.social_media.mappers.TweetMapper;
import com.cooksys.social_media.mappers.UserMapper;
import com.cooksys.social_media.repositories.TweetRepository;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.UserService;
import com.cooksys.social_media.services.ValidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ValidateService validateService;
    private final TweetRepository tweetRepository;
    private final TweetMapper tweetMapper;

    @Override
    public UserResponseDto postUser(UserRequestDto userReqDto) {

        // check for req body (credentials/profile) empty
        if (userReqDto.getCredentials() == null || userReqDto.getProfile() == null) {
            throw new BadRequestException("Empty body in user request.");
        }

        // save some typing
        String reqUsername = userReqDto.getCredentials().getUsername();
        String reqPassword = userReqDto.getCredentials().getPassword();
        String reqEmail = userReqDto.getProfile().getEmail();

        // check username, password or email missing
        if (reqUsername == null || reqUsername.isBlank()) {
            throw new BadRequestException("User provided has no username.");
        }
        if (reqPassword == null || reqPassword.isBlank()) {
            throw new BadRequestException("User provided has no password.");
        }
        if (reqEmail == null || reqEmail.isBlank()) {
            throw new BadRequestException("User provided has no email");
        }

        // attempt to lookup by username
        Optional<User> potentialUser = userRepository.findByCredentialsUsername(reqUsername);

        if (potentialUser.isPresent()) {

            User user = potentialUser.get();

            // if user already exists and is not deleted, throw
            if (!user.isDeleted()) {
                throw new BadRequestException("Active user already exists.");
            }
            // if user already exists and the password is the same, flip flag
            else if (user.getCredentials().getPassword().equals(reqPassword)) {
                user.setDeleted(false);
                return userMapper.entityToDto(userRepository.saveAndFlush(user));
            }
            // otherwise throw, passwords should match
            else {
                throw new NotAuthorizedException("Password of another user must match.");
            }

        }
        // if user not found, post a new user
        else {
            User newUser = userMapper.requestToEntity(userReqDto);
            return userMapper.entityToDto(userRepository.saveAndFlush(newUser));
        }

    }

    @Override
    public UserResponseDto deleteUser(String username, CredentialsDto credDto) {
        // validate that the userName exists in the database
        if (!validateService.usernameExists(username)) {
            // throw if it doesnt
            throw new NotFoundException("Supplied username does not exist.");
        } else {
            Optional<User> potentialUser = userRepository.findByCredentialsUsername(username);
            if (potentialUser.isPresent()) {
                User user = potentialUser.get();

                String queriedUsername = user.getCredentials().getUsername();
                String queriedPass = user.getCredentials().getPassword();

                // make sure that username/pass is the same as what was given in cred
                if (queriedUsername.equals(credDto.getUsername()) && queriedPass.equals(credDto.getPassword())) {
                    user.setDeleted(true);
                    return userMapper.entityToDto(userRepository.saveAndFlush(user));
                } else {
                    throw new NotAuthorizedException("Supplied credentials don't match credentials derived from username.");
                }

            } else {
                throw new NotFoundException("Supplied username does not exist.");
            }
        }
    }

    @Override
    public UserResponseDto patchUser(String username, UserRequestDto userReqDto) {
        /*
        Does: Updates the profile (body: UserRequestDto).
        Only the profile fields sent are changed: an empty profile changes nothing
        Returns: the updated UserResponseDto
        Error when: no such active user; credentials missing or don't match; profile missing
         */

        // try to find user
        Optional<User> potentialUser = userRepository.findByCredentialsUsername(username);

        if (potentialUser.isPresent()) {
            User user = potentialUser.get();

            // determine if active, profiles and credentials exist, and match username in call
            if (!user.isDeleted()
                    // pretty sure the readme wants different error codes, possible refactor
                    && userReqDto.getCredentials() != null
                    && userReqDto.getProfile() != null
                    && user.getCredentials().getUsername().equals(userReqDto.getCredentials().getUsername())
                    && user.getCredentials().getPassword().equals(userReqDto.getCredentials().getPassword())
            ) {
                // update only the fields that are changed
                // I don't think email can be "", correct me if wrong
                if (userReqDto.getProfile().getEmail() != null && !userReqDto.getProfile().getEmail().isBlank()) {
                    user.getProfile().setEmail(userReqDto.getProfile().getEmail());
                }
                if (userReqDto.getProfile().getFirstName() != null) {
                    user.getProfile().setFirstName(userReqDto.getProfile().getFirstName());
                }
                if (userReqDto.getProfile().getLastName() != null) {
                    user.getProfile().setLastName(userReqDto.getProfile().getLastName());
                }
                if (userReqDto.getProfile().getPhone() != null) {
                    user.getProfile().setPhone(userReqDto.getProfile().getPhone());
                }

                return userMapper.entityToDto(userRepository.saveAndFlush(user));
            } else {
                throw new NotAuthorizedException("Username supplied doesn't match credentials");
            }

        } else {
            throw new NotFoundException("Username supplied does not exist");
        }

    }

    @Override
    public void followUser(String username, CredentialsDto credDto) {
        /*
        Does: The user in the body follows {username} (body: CredentialsDto)
        Returns: nothing (any 2xx)
        Error when: no such active user to follow; credentials missing or don't match; already following
         */

        // check that the user exists to follow
        User userToFollow = userRepository.findByCredentialsUsernameAndDeletedFalse(username);

        if (userToFollow != null) {
            // check that you don't follow them already and
            User user = userRepository.findByCredentialsUsernameAndDeletedFalse(credDto.getUsername());

            if (credDto.getPassword() != null &&
                    user != null &&
                    credDto.getPassword().equals(user.getCredentials().getPassword())) {
                // user already following
                if (user.getFollowing().contains(userToFollow)) {
                    throw new BadRequestException("User already follows other user.");
                } else {
                    // follow the other user
                    user.getFollowing().add(userToFollow);
                    userRepository.saveAndFlush(user);
                }

            } else {
                // user with those credentials cound not be found
                throw new NotAuthorizedException("Problem resolving user doing the following");
            }

        }
        // that user does not exist or has been deleted
        else {
            throw new NotFoundException("User that you requested to follow does not exist or has been deleted.");
        }

    }

    // This one is just the inverse of the other one
    @Override
    public void unfollowUser(String username, CredentialsDto credDto) {
        User userToUnfollow = userRepository.findByCredentialsUsernameAndDeletedFalse(username);

        if (userToUnfollow != null) {
            // check that you don't follow them already and
            User user = userRepository.findByCredentialsUsernameAndDeletedFalse(credDto.getUsername());

            if (credDto.getPassword() != null &&
                    user != null &&
                    credDto.getPassword().equals(user.getCredentials().getPassword())) {
                // user already following
                if (!user.getFollowing().contains(userToUnfollow)) {
                    throw new BadRequestException("User does not already follow other user.");
                } else {
                    // follow the other user
                    user.getFollowing().remove(userToUnfollow);
                    userRepository.saveAndFlush(user);
                }

            } else {
                // user with those credentials cound not be found
                throw new NotAuthorizedException("Problem resolving user doing the unfollowing");
            }

        }
        // that user does not exist or has been deleted
        else {
            throw new NotFoundException("User that you requested to follow does not exist or has been deleted.");
        }

    }

    public List<UserResponseDto> getFollowers(String username) {

        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(username);

        // check to see if something got returned
        if (user == null) {
            throw new NotFoundException("Supplied user could not be found");
        }
        List<UserResponseDto> followers = new ArrayList<>();

        // iterate through followers and remove the ones that are flagged as deleted
        for (User follower : user.getFollowers()) {
            if (!follower.isDeleted()) {
                followers.add(userMapper.entityToDto(follower));
            }
        }

        return followers;

    }

    public List<UserResponseDto> getFollowing(String username) {

        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(username);

        // check to see if something got returned
        if (user == null) {
            throw new NotFoundException("Supplied user could not be found");
        }
        List<UserResponseDto> following = new ArrayList<>();

        // iterate through followers and remove the ones that are flagged as deleted
        for (User followed : user.getFollowing()) {
            if (!followed.isDeleted()) {
                following.add(userMapper.entityToDto(followed));
            }
        }

        return following;
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userMapper.entitiesToDtos(userRepository.findAllByDeletedFalse());
    }

    @Override
    public UserResponseDto getUserByUsername(String username) {
        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(username);
        if (user == null) {
            throw new NotFoundException("User not found");
        }
        return userMapper.entityToDto(user);
    }

    @Override
    public boolean validateCredentials(CredentialsDto credentials) {

        if (credentials == null || credentials.getUsername() == null || credentials.getPassword() == null) {
            throw new NotAuthorizedException("Null Credential");
        }

        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(credentials.getUsername());

        if (user == null) {
            throw new NotAuthorizedException("Username Not Found");

        }

        if (!user.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new NotAuthorizedException("Wrong Password");
        }

        return true;
    }

    @Override
    public List<TweetResponseDto> getUsernameMentions(String username) {
        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(username);

        if (user == null) {
            throw new NotFoundException("Could not find any mentions for this username");
        }

        List<Tweet> mentionedTweets = tweetRepository.findByUserMentionsAndDeletedFalseOrderByPostedDesc(user);
        return tweetMapper.entitiesToDtos(mentionedTweets);
    }

    @Override
    public List<TweetResponseDto> getTweets(String username) {
        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(username);
        if (user == null) {
            throw new NotFoundException("Could not find any mentions for this username");
        }

        List<Tweet> userTweets = tweetRepository.findByAuthorAndDeletedFalseOrderByPostedDesc(user);
        return tweetMapper.entitiesToDtos(userTweets);

    }


    @Override
    public List<TweetResponseDto> getFeed(String username) {
        User user = userRepository.findByCredentialsUsernameAndDeletedFalse(username);
        if (user == null) {
            throw new NotFoundException("User not found");
        }

        List<User> authors = new ArrayList<>();

        authors.add(user);

        for (User followed : user.getFollowing()) {
            if (!followed.isDeleted()) {
                authors.add(followed);
            }
        }

        return tweetMapper.entitiesToDtos(tweetRepository.findAllByAuthorInAndDeletedFalseOrderByPostedDesc(authors));

    }
}
