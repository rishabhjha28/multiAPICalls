package org.example;

public enum EndPoints {
    GET_USEREMAIL("useremail"),
    GET_USERNAME("username"),
    GET_USERDETAILS("userdetails");

    private final String path;

    EndPoints(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
