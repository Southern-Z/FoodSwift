package com.njust.foodswift.entity;

import lombok.Data;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class Comment {
    private Integer id;
    private Integer customerId;
    private String customerName;
    private Integer rating;
    private LocalDateTime time;
    private String content;
    private Integer likes = 0;
    private Integer dislikes = 0;
    private List<CommentImage> images;
    private Set<Integer> likedUsers = new HashSet<>();  // 点赞用户ID集合
    private Set<Integer> dislikedUsers = new HashSet<>(); // 点踩用户ID集合
}
