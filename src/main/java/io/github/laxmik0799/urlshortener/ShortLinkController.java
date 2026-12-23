package io.github.laxmik0799.urlshortener;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShortLinkController {

    private final ShortLinkService service;
    private final String baseUrl;

    public ShortLinkController(ShortLinkService service, @Value("${app.base-url}") String baseUrl) {
        this.service = service;
        this.baseUrl = baseUrl;
    }

    public record CreateRequest(String url) {
    }

    public record CreateResponse(String code, String shortUrl) {
    }

    @PostMapping("/api/links")
    public ResponseEntity<CreateResponse> create(@RequestBody CreateRequest request) {
        String code = service.shorten(request.url());
        String shortUrl = baseUrl + "/" + code;
        return ResponseEntity.created(URI.create(shortUrl)).body(new CreateResponse(code, shortUrl));
    }

    @GetMapping("/{code:[0-9A-Za-z]+}")
    public ResponseEntity<Void> redirect(@PathVariable("code") String code) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(service.resolve(code)))
                .build();
    }
}
