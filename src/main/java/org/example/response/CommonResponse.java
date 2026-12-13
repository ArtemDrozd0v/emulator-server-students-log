package org.example.response;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommonResponse<T> {
    private boolean success;
    private T data;
    private Integer errorCode;
    private String errorMessage;
    private List<String> details;

    public CommonResponse(T data) {
        success = true;
        this.data = data;
    }

    public CommonResponse(Integer errorCode, List<String> errors) {
        this(errorCode, null, errors);
    }

    public CommonResponse(Integer errorCode, String errorMessage, List<String> details) {
        success = false;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.details = details;
    }

    @JsonValue
    public Map<String, Object> toMap() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", success);
        if (success) {
            body.put("data", data);
        } else {
            body.put("errorCode", errorCode);
            body.put("errorMessage", errorMessage);
            body.put("details", details);
        }
        return body;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public List<String> getDetails() {
        return details;
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public Integer getErrorCode() {
        return errorCode;
    }

    public List<String> getErrors() {
        return details;
    }
}
