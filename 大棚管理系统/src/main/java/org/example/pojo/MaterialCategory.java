package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
@Getter
@Setter
@ToString
public class MaterialCategory {
    private Long id;
    private String categoryName;
    private Long parentId;
    private String description;
    private Integer sortOrder;
    private Date createTime;

}
