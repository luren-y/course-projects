
package org.example.util;

import lombok.Data;

import java.util.List;

@Data
public class DeepSeekRequest {
    private String model;
    private Boolean stream;
    private List<Message> messages;

    @Data
    public static class Message {
        private String role;
        private String content;

        // 构造函数
        public Message() {
        }

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}