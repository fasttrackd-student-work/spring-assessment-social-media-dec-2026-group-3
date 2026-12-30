package com.cooksys.social_media.repositories;

import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.entities.Tweet;
import com.cooksys.social_media.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TweetRepository extends JpaRepository<Tweet, Long> {
    List<Tweet> findAllByDeletedFalseOrderByPostedDesc();

    List<Tweet> findAllByInReplyToAndDeletedFalseOrderByPostedDesc(Tweet parent);

    Tweet findByIdAndDeletedFalse(long id);

    List<Tweet> findByRepostOf_IdAndDeletedFalse(Long id);

    List<Tweet> findAllByAuthorInAndDeletedFalseOrderByPostedDesc(List<User> authors);

    List<Tweet> findAllByHashtagsAndDeletedFalseOrderByPostedDesc(Hashtag hashtag);

    List<Tweet> findByUserMentionsAndDeletedFalseOrderByPostedDesc(User user);

    List<Tweet> findByAuthorAndDeletedFalseOrderByPostedDesc(User user);
}