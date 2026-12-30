package com.cooksys.social_media.controllers;

import com.cooksys.social_media.dtos.HashtagDto;
import com.cooksys.social_media.dtos.TweetResponseDto;
import com.cooksys.social_media.services.HashtagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("tags")

public class HashtagController {
    private final HashtagService hashtagService;

    @GetMapping
    public List<HashtagDto> listhashtags() {
        return hashtagService.getAllHashtag();
    }

    @GetMapping("/{label}")
    public List<TweetResponseDto> tweetsForLabel(@PathVariable String label) {
        return hashtagService.getTweetsByLabel(label);
    }

}


