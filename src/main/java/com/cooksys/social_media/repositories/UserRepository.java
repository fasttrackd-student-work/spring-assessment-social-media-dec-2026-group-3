package com.cooksys.social_media.repositories;

import com.cooksys.social_media.entities.User;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    public List<User> findAllByDeletedFalse();
    public User findByCredentialsUsernameAndDeletedFalse(String username);
    public User findByCredentialsUsername(String username);
    public List<User> findByLikedTweetsIdAndDeletedFalse(Long tweetId);
}

