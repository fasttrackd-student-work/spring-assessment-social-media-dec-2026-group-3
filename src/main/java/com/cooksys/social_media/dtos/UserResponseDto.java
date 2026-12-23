package com.cooksys.social_media.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserResponseDto {
    private CredentialsDto credentials;
    private ProfileDto profileDto;
}
