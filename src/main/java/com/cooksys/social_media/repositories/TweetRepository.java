package com.cooksys.social_media.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.entities.Tweet;
import java.util.List;

@Repository
public interface TweetRepository extends JpaRepository<Tweet, Long> {
    List<Tweet> findAllByDeletedFalseOrderByPostedDesc();
    List<Tweet> findAllByInReplyToAndDeletedFalseOrderByPostedDesc(Tweet parent);
    List<Tweet> findAllByHashtagsAndDeletedFalseOrderByPostedDesc(Hashtag hashtag);
    public Tweet findByIdAndDeletedFalse(long id);
    public List<Tweet> findByRepostOf_IdAndDeletedFalse(Long id);
}