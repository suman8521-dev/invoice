package com.guzloo.invoice.Invoice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import java.io.ByteArrayInputStream;
import java.util.Objects;

@RestController
@RequiredArgsConstructor
@Slf4j
public class StreammingApi {

    public final Videos video;

    @GetMapping("/streaming/{id}")
    public ResponseEntity<Resource> streamVideo(@PathVariable String id,@RequestHeader HttpHeaders headers) {

        log.info("Stremming video id {}",id);
        ResponseEntity<byte[]> response = video.getFileById(id);
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(Objects.requireNonNull(response.getBody()));
        InputStreamResource resource = new InputStreamResource(byteArrayInputStream);
        // Handle range requests for video streaming
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("Content-Type", "video/mp4");
        responseHeaders.add("Accept-Ranges", "bytes");

        if (headers.containsKey(HttpHeaders.RANGE)) {
            String rangeHeader = headers.getFirst(HttpHeaders.RANGE);
            long contentLength = response.getBody().length;
            long start = Long.parseLong(rangeHeader.replace("bytes=", "").split("-")[0]);
            long end = contentLength - 1;

            responseHeaders.add("Content-Range", "bytes " + start + "-" + end + "/" + contentLength);
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                    .headers(responseHeaders)
                    .body(resource);
        }

        return ResponseEntity.ok()
                .headers(responseHeaders)
                .body(resource);
    }


    @GetMapping
    public String getServiceName(){
        return  "This is Invoice services";
    }
}
