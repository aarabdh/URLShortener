package org.aarabdh.urlshortener.endpoint;

import org.aarabdh.urlshortener.service.URLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class Controller {

    @Autowired
    private URLService service;

    @PostMapping("/shorten")
    public String shorten(@RequestBody String url) {
        return service.saveAndReturnShortCode(url);
    }

    @GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String response = service.getOriginalUrlFromShortCode(code);
        if (response == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.status(302)
                .location(URI.create(response))
                .build();
        }
    }

    @GetMapping("/test")
    public String test() {
        return "working\n";
    }
}
