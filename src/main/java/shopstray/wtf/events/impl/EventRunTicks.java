package shopstray.wtf.events.impl;

import shopstray.wtf.events.api.events.Event;
import shopstray.wtf.events.api.types.EventType;

public class EventRunTicks implements Event {
   private final EventType type;

   public EventType getType() {
      return this.type;
   }

   public EventRunTicks(EventType type) {
      this.type = type;
   }
}
