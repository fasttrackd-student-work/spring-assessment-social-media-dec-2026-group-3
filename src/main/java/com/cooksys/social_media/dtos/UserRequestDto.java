package com.cooksys.social_media.dtos;

import com.cooksys.social_media.entities.Profile;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserRequestDto {
    private CredentialsDto credentials;
    private ProfileDto profile;
}
