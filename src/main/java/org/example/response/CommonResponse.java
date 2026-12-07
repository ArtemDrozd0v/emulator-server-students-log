package org.example.response;

import java.util.List;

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
