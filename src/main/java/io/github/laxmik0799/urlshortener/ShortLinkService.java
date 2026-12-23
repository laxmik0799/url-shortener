package io.github.laxmik0799.urlshortener;

import java.net.URI;
import java.net.URISyntaxException;
import org.springframework.stereotype.Service;

@Service
public class ShortLinkService {

    private final ShortLinkRepository repository;

    public ShortLinkService(ShortLinkRepository repository) {
        this.repository = repository;
    }

    /** Stores the URL and returns its short code. */
    public String shorten(String url) {
        ShortLink saved = repository.save(new ShortLink(validate(url)));
        return Base62.encode(saved.getId());
    }

    /** Returns the original URL for a short code. */
    public String resolve(String code) {
        long id = Base62.decode(code).orElseThrow(LinkNotFoundException::new);
        return repository.findById(id)
                .map(ShortLink::getOriginalUrl)
                .orElseThrow(LinkNotFoundException::new);
    }

    private static String validate(String url) {
        if (url == null || url.isBlank()) {
            throw new InvalidUrlException("url is required");
        }
        try {
            URI uri = new URI(url.trim());
            // Only web links: this blocks schemes such as javascript: and file:
            boolean web = "http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme());
            if (!web || uri.getHost() == null) {
                throw new InvalidUrlException("url must be a full http or https address");
            }
            String cleaned = uri.toASCIIString(); // redirect headers must be plain ASCII
            if (cleaned.length() > ShortLink.MAX_URL_LENGTH) {
                throw new InvalidUrlException("url is too long");
            }
            return cleaned;
        } catch (URISyntaxException e) {
            throw new InvalidUrlException("url is not valid");
        }
    }
}
