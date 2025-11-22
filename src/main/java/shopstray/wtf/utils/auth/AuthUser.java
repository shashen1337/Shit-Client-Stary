package shopstray.wtf.utils.auth;

import lombok.Data;

@Data
public class AuthUser {
    public static String token;
    public static String username;


    public AuthUser(String token, String username) {
        AuthUser.token = "Crk By StrayTeam";
        AuthUser.username = "LiuShuai";
    }
}
