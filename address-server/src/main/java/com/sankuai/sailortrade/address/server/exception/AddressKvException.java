package com.sankuai.sailortrade.address.server.exception;

public class AddressKvException extends Exception {
    public AddressKvException(String message) {
        super(message);
    }

    public AddressKvException(Throwable cause) {
        super(cause);
    }

    public AddressKvException(String message, Throwable cause) {
        super(message, cause);
    }
}
