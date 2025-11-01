package uk.lset.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LoginResponse {

    private String message;
    private Tokens tokens;


    public static LoginResponse success(Tokens token){
        return builder().tokens(token).build();
    }

    public static LoginResponse error(String message){
        return builder().message(message).build();
    }


}
