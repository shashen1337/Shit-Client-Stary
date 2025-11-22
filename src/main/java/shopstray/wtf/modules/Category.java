package shopstray.wtf.modules;

import shopstray.wtf.utils.FontIcons;

public enum Category {
   COMBAT("Combat", FontIcons.SWORD),
   MOVEMENT("Movement", FontIcons.RUNNING),
   PLAYER("Player", FontIcons.RUNNING),
   RENDER("Render", FontIcons.EYE),
   MISC("Misc", FontIcons.OTHER),
   HUD("HUD", FontIcons.OTHER);

   private final String displayName;
   private final String icon;

   private Category(final String displayName, final String icon) {
      this.displayName = displayName;
      this.icon = icon;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getIcon() {
      return this.icon;
   }
}
