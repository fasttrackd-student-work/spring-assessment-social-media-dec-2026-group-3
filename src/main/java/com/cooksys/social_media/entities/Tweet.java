package com.cooksys.social_media.entities;

import java.sql.Timestamp;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.entities.Hashtag;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Tweet {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private User author;

    @CreationTimestamp
    private Timestamp posted;

    private String content;

    private boolean deleted = false;

    @ManyToOne
    private Tweet inReplyTo;

    @ManyToOne
    private Tweet repostOf;

    @ManyToMany
    private List<User> userMentions;

    @ManyToMany
    private List<Hashtag> hashtags;
}
