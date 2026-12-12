package com.camelgames.doomsdayserver.antibot;

public class UnknownException extends RuntimeException {

    private static final long serialVersionUID = 1809445867383023750L;

    public UnknownException() {

    }

    public UnknownException(Exception e) {
        super(e);
    }

    public UnknownException(String message) {
        super(message);
    }

}
