package org.lld.api;


import lombok.Getter;

@Getter
public class APIResponse <T>{

    private final boolean success;
    private final String message;
    private final T data;

    public APIResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

}
