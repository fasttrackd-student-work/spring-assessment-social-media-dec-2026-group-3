package com.cooksys.social_media.repositories;

import com.cooksys.social_media.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByCredentialsUsername(String username);

    public List<User> findAllByDeletedFalse();

    public User findByCredentialsUsernameAndDeletedFalse(String username);

    public List<User> findByLikedTweetsIdAndDeletedFalse(Long tweetId);


}

