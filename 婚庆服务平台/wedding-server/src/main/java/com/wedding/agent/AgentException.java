package com.wedding.agent;

/**
 * Agent 调用异常(触发降级的信号)
 */
public class AgentException extends RuntimeException {

    public AgentException(String message) {
        super(message);
    }

    public AgentException(String message, Throwable cause) {
        super(message, cause);
    }
}
