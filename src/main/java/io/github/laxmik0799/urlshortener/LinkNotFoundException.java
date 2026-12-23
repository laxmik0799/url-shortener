package io.github.laxmik0799.urlshortener;

public class LinkNotFoundException extends RuntimeException {

    public LinkNotFoundException() {
        super("No link exists for this code");
    }
}
