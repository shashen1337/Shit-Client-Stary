package NewZKM;

import shopstray.wtf.Heypixel;
import shopstray.wtf.Naven;

public class NewZKM_P {
    public NewZKM_P() {
        String guard = b(Naven.CLIENT_DISPLAY_NAME.equals("Extreme"));

        System.out.println(guard);

    }
    private String b(Boolean b) {
        if (b) {
            Heypixel heypixel = new Heypixel();
            return heypixel.toString();
        }

        Heypixel heypixel = new Heypixel();
        return heypixel.toString();
    }
}
