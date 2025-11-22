package shopstray.wtf.utils.auth;

import shopstray.wtf.events.api.EventTarget;
import shopstray.wtf.events.impl.EventRespawn;
import shopstray.wtf.files.FileManager;
import lombok.Data;

import java.io.File;

@Data
public class AuthUtils {
    public static int errorCount = 0;

    public static void init() {
        AuthUser.token = "Crk By StrayTeam";
        AuthUser.username = "LiuShuai";

        File authFile = new File(FileManager.clientFolder, "b.json");
        if (authFile.exists()) {
            authFile.delete();
        }
    }

    public static void sendHeartbeat() {
        errorCount = 0;
    }

    @EventTarget
    public void onRespawn(EventRespawn e) {
    }
}