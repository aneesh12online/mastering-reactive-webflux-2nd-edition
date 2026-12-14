package com.aneesh.web;

import java.nio.charset.StandardCharsets;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class SeatPlanController {

    public record Upload(String file, long seats) { }

    /** A CSV seat plan: one "label,price" line per seat. */
    @PostMapping(path = "/api/seat-plans",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<Upload> upload(@RequestPart("file") FilePart file) {
        return DataBufferUtils.join(file.content(), 64 * 1024)
                .map(this::read)
                .map(text -> new Upload(file.filename(),
                        text.lines()
                                .filter(line -> !line.isBlank())
                                .count()));
    }

    private String read(DataBuffer buffer) {
        try {
            return buffer.toString(StandardCharsets.UTF_8);
        } finally {
            DataBufferUtils.release(buffer);
        }
    }
}
