package com.cooksys.social_media.services;

public interface ValidateService {
    
    Boolean hashtagExists(String label);

    Boolean usernameExists(String username);

    Boolean usernameAvailable(String username);

}
