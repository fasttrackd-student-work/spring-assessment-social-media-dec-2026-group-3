package com.cooksys.social_media.services.impl;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import com.cooksys.social_media.repositories.HashtagRepository;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.ValidateService;

@Service
@RequiredArgsConstructor
public class ValidateServiceImpl implements ValidateService {
    private final HashtagRepository hashtagRepository;
    private final UserRepository userRepository;
    

    @Override
    public Boolean hashtagExists(String label){
        return hashtagRepository.existsByLabelIgnoreCase(label);
    }

    @Override
    public Boolean usernameExists(String username){
        return userRepository.findByCredentialsUsernameAndDeletedFalse(username) != null;
    }

    @Override
    public Boolean usernameAvailable(String username){
        return userRepository.findByCredentialsUsername(username).isEmpty();
    }
    
}
