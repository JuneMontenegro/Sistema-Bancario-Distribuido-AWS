package com.banco.server;

import java.util.concurrent.atomic.AtomicInteger;

public class ServerMetrics {

    private static final AtomicInteger ACTIVE_CONNECTIONS =
            new AtomicInteger(0);

    private ServerMetrics() {
    }

    public static void connectionOpened() {
        ACTIVE_CONNECTIONS.incrementAndGet();
    }

    public static void connectionClosed() {
        ACTIVE_CONNECTIONS.updateAndGet(
                current -> Math.max(0, current - 1)
        );
    }

    public static int getActiveConnections() {
        return ACTIVE_CONNECTIONS.get();
    }
}
