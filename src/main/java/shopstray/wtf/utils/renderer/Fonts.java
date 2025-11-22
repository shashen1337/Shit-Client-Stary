package shopstray.wtf.utils.renderer;

import shopstray.wtf.utils.renderer.text.CustomTextRenderer;
import java.awt.FontFormatException;
import java.io.IOException;

public class Fonts {
    public static CustomTextRenderer bold;
    public static CustomTextRenderer opensans;
    public static CustomTextRenderer harmony;
    public static CustomTextRenderer boldharmony;
    public static CustomTextRenderer icons;
    public static CustomTextRenderer ico;
    public static CustomTextRenderer borel;

    public static void loadFonts() throws IOException, FontFormatException {
        bold = new CustomTextRenderer("bold", 32, 0, 255, 512);
        opensans = new CustomTextRenderer("opensans", 32, 0, 255, 512);
        harmony = new CustomTextRenderer("harmony", 32, 0, 65535, 16384);
        boldharmony = new CustomTextRenderer("boldharmony", 32, 0, 65535, 16384);
        icons = new CustomTextRenderer("icon", 32, 59648, 59652, 512);
        borel = new CustomTextRenderer("borel", 32, 0, 255, 512);
        ico = new CustomTextRenderer("ico", 32, 0, 255, 512);
    }
}
