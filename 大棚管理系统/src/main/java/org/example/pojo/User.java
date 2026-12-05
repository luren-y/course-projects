package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class User {
    private Integer uid;
    private String username;
    private String password;
    private String email;
    private java.util.Date createTime;
}
