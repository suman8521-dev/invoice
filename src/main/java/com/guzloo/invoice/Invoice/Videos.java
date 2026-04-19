package com.guzloo.invoice.Invoice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedList;

@Service
@RequiredArgsConstructor
@Slf4j
public class Videos {

    private final RestTemplate restTemplate;

//    @Value("${}")
//    private  String url;

    /*in case of loadbalancing (multiple instancse in same services) if we use container name for addressing then it will fail
    therefore it is batter for use host.docker.internal for dns resoluation.
     */
    String url = "http://host.docker.internal:8088/api/v1/get/";

    //String url="http://localhost/api/v1/get/";
    public ResponseEntity<byte[]> getFileById(String id) {
        String fullurls = url + id;
        try
        {

            ResponseEntity<byte[]> response = restTemplate.getForEntity(fullurls, byte[].class);
            log.info("Response in video service {}",response);
            return response;
        }
        catch (HttpClientErrorException.NotFound e)
        {
            log.error("Error: Video file not found at URL: {} - {}", fullurls, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(("File with ID " + id + " not found").getBytes());
        } catch (Exception e)
        {
            log.error("Error connecting to video service at URL: {} - {}", fullurls, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Error retrieving file: " + e.getMessage()).getBytes());
        }
    }
}
