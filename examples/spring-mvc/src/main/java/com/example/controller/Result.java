package com.example.controller;

public class Result {
    private int code;
    private String message;
    private Object data;

    public static Result success(String message) {
        Result r = new Result();
        r.code = 200;
        r.message = message;
        return r;
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
    public Object getData() { return data; }
}