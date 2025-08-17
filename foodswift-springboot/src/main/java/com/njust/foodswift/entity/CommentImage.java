package com.njust.foodswift.entity;

import lombok.Data;

@Data
public class CommentImage {
    private Integer id;
    private Integer commentId;
    private String imageUrl;
    private Integer sortOrder = 0;
}