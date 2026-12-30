package com.cooksys.social_media.repositories;

import com.cooksys.social_media.entities.Hashtag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HashtagRepository extends JpaRepository<Hashtag, Long> {
    public boolean existsByLabelIgnoreCase(String label);

    public Hashtag findByLabelIgnoreCase(String label);
}
