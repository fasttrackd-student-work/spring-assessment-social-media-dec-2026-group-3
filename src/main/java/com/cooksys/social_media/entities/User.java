package com.cooksys.social_media.entities;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@NoArgsConstructor
@Getter
@Setter

// as per the ERD and to prevent the use of a postgres reserved keyword
@Table(name = "user_table")

public class User {

    @Id
    @GeneratedValue
    private Long id;

    /**
     * Aside from concepts:
     * Q: What happens to column names when an entity embeds two of them?
     * A: it's just a copy/paste, so class field: firstName becomes table
     * column: first_name, ignoring the original embedded class name. This
     * becomes a problem when two embedded objects appear in a class and
     * have fields with the same name because it results in a table with
     * identical column names and so fails to create.
     */

    // should be an embeddable obj with: username, password
    @Embedded
    private Credentials credentials;

    // should be embeddable obj with: firstName, lastName, email, phone
    @Embedded
    private Profile profile;

    @CreationTimestamp
    private Timestamp joined;

    private boolean deleted;

    // relationships: tweets, followers, following, likes, mentions

    // One user has many tweets
    @OneToMany(mappedBy = "author")
    // each tweet has a single author, no dupes, so list is fine
    private List<Tweet> tweets = new ArrayList<>();

    // Many users follow many other users
    // example use: user1.getFollowing() -> gives set of users who this user follows
    @ManyToMany
    @JoinTable(
            name = "followers_following",
            joinColumns = @JoinColumn(name = "follower_id"),
            inverseJoinColumns = @JoinColumn(name = "following_id")
    )
    // It doesn't make sense for a user to follow the same user multiple times so a set makes sense here
    // **When modifying followers/following for a user, do it on this side of the relationship!**
    private Set<User> following = new HashSet<>();

    // Many users can follow many other users
    // example use: user1.getFollowers() -> gives set of users that follow this user
    // TODO: Enforce read only on this side of the relationship somehow in a future refactor
    @ManyToMany(mappedBy = "following")
    private Set<User> followers = new HashSet<>();

    // many users can like many tweets
    @ManyToMany
    @JoinTable(
            name = "user_likes",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "tweet_id")
    )
    private Set<Tweet> likedTweets = new HashSet<>();

    // many users can be mentioned by many tweets
    @ManyToMany(mappedBy = "userMentions")
    // the field on the other side in Tweet should be called userMentions
    private Set<Tweet> tweetMentions = new HashSet<>();


}
