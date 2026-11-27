package com.deepclient.event.events;

/** 每个 client tick 结束后广播的简单事件。 */
public class ClientTickEvent {

    private final long nrofPhase;
    private final long ticks;

    public ClientTickEvent(long ticks) {
        this.ticks = ticks;
        this.nrofPhase = 0;
    }

    public long getTicks() {
        return ticks;
    }
}
