package com.aneesh.realtime;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;

import reactor.core.publisher.Mono;

/** Sends every seat event; accepts "HOLD A1" from the client. */
@Component
public class SeatSocketHandler implements WebSocketHandler {

    private final SeatFeed feed;

    public SeatSocketHandler(SeatFeed feed) {
        this.feed = feed;
    }

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        var outbound = feed.events()
                .map(e -> e.seat() + " " + e.status())
                .map(session::textMessage);

        var inbound = session.receive()
                .map(WebSocketMessage::getPayloadAsText)
                .filter(text -> text.startsWith("HOLD "))
                .doOnNext(text -> feed.publish(
                        new SeatEvent(text.substring(5), "HELD")))
                .then();

        return session.send(outbound).and(inbound);
    }
}
