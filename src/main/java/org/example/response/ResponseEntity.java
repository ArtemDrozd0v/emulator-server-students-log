package org.example.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ResponseEntity<T> {
    private HttpStatus status;
    private T body;

    public ResponseEntity(HttpStatus status, T body) {
        this.status = status;
        this.body = body;
    }

    @JsonProperty("httpStatusCode")
    public HttpStatus getStatus() {
        return status;
    }

    public T getBody() {
        return body;
    }
}
