package com.cooksys.social_media.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.entities.Tweet;
import com.cooksys.social_media.entities.User;

@Repository
public interface TweetRepository extends JpaRepository<Tweet, Long> {
    List<Tweet> findAllByDeletedFalseOrderByPostedDesc();
    List<Tweet> findAllByInReplyToAndDeletedFalseOrderByPostedDesc(Tweet parent);
    Tweet findByIdAndDeletedFalse(long id);
    List<Tweet> findByRepostOf_IdAndDeletedFalse(Long id);
    List<Tweet> findAllByAuthorInAndDeletedFalseOrderByPostedDesc(List<User> authors);
    List<Tweet> findAllByHashtagsAndDeletedFalseOrderByPostedDesc(Hashtag hashtag);
    public List<Tweet> findByUserMentionsAndDeletedFalseOrderByPostedDesc(String username);
}