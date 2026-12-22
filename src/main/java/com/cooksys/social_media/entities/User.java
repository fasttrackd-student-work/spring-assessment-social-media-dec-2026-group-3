package com.cooksys.social_media.entities;

import java.sql.Timestamp;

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
     * A: If I understand correctly it's just a copy/paste, so,
     * class field: firstName becomes table column: first_name, ignoring the
     * original embedded class name. This becomes a problem when two embedded
     * objects appear in a class and have fields with the same name because it
     * results in a table with identical column names.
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
    // One user has many followers
    // One user follows many users
    // one user likes many tweets
    // one user has many mentions


}
