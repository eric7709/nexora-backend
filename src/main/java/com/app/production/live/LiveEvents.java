package com.app.production.live;

import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Tells open browsers that data changed. It sends no data: they refetch with their own permissions. */
@RestController
public class LiveEvents {
    private final Set<SseEmitter> emitters = ConcurrentHashMap.newKeySet();
    // One thread does all the sending, so a slow browser never delays a save.
    private final ScheduledExecutorService sender = Executors.newSingleThreadScheduledExecutor();

    public LiveEvents() {
        sender.scheduleAtFixedRate(() -> broadcast(SseEmitter.event().comment("ping")), 25, 25, TimeUnit.SECONDS);
    }

    @GetMapping(value = "/api/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(emitter::complete);
        emitter.onError(error -> emitters.remove(emitter));
        emitters.add(emitter);
        sender.execute(() -> send(emitter, SseEmitter.event().name("ready").data("ok")));
        return emitter;
    }

    public void changed() {
        sender.execute(() -> broadcast(SseEmitter.event().name("change").data("ok")));
    }

    private void broadcast(SseEmitter.SseEventBuilder event) {
        emitters.forEach(emitter -> send(emitter, event));
    }

    private void send(SseEmitter emitter, SseEmitter.SseEventBuilder event) {
        try {
            emitter.send(event);
        } catch (IOException | IllegalStateException gone) {
            emitters.remove(emitter);
        }
    }

    @PreDestroy
    void close() {
        sender.shutdownNow();
        emitters.forEach(SseEmitter::complete);
    }
}
