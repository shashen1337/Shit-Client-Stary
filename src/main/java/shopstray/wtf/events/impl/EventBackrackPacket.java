package shopstray.wtf.events.impl;

import shopstray.wtf.events.api.events.callables.EventCancellable;
import net.minecraft.network.protocol.Packet;

public class EventBackrackPacket extends EventCancellable {
    private Packet<?> packet;

    public Packet<?> getPacket() {
        return this.packet;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }

    public EventBackrackPacket(Packet<?> packet) {
        this.packet = packet;
    }
}
