package com.epam.edp.demo.config;

import de.flapdoodle.embed.mongo.config.Net;
import de.flapdoodle.embed.mongo.distribution.Version;
import de.flapdoodle.embed.mongo.transitions.Mongod;
import de.flapdoodle.embed.mongo.transitions.RunningMongodProcess;
import de.flapdoodle.embed.process.runtime.Network;
import de.flapdoodle.reverse.TransitionWalker;
import de.flapdoodle.reverse.transitions.Start;

import java.io.IOException;

final class LocalEmbeddedMongo {

    private static TransitionWalker.ReachedState<RunningMongodProcess> running;
    private static int port;

    private LocalEmbeddedMongo() {
    }

    static synchronized int ensureStarted() {
        if (running != null) {
            return port;
        }
        try {
            port = Network.getFreeServerPort();
            Net net = Net.of("localhost", port, Network.localhostIsIPv6());
            running = Mongod.instance()
                    .withNet(Start.to(Net.class).initializedWith(net))
                    .start(Version.Main.PRODUCTION);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (running != null) {
                    running.close();
                }
            }));
            return port;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start embedded MongoDB", e);
        }
    }
}
