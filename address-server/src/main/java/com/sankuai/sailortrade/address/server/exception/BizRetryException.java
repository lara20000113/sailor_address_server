package com.sankuai.sailortrade.address.server.exception;
public class BizRetryException extends RuntimeException{
    public BizRetryException() {
    }

    public BizRetryException(String message) {
        super(message);
    }

    public BizRetryException(String message, Throwable cause) {
        super(message, cause);
    }
}
