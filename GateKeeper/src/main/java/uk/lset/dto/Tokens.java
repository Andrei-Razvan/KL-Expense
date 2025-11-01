package uk.lset.dto;

import lombok.*;

@Getter @Setter
@Builder
public class Tokens {
    private String idToken;
    private String accessToken;
    private String refreshToken;
}
