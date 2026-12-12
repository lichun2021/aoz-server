package com.camelgames.doomsdayserver;

public class LockFailedException extends RuntimeException {
    private static final long serialVersionUID = -3172818514126415325L;

    public LockFailedException(String string) {
        super(string);
    }
}
