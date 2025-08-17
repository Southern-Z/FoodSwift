package com.njust.foodswift.mapper;

import com.njust.foodswift.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommentDao {
    List<Comment> selectAll();
    void update(Comment comment);
    void insert(Comment comment);
    Comment getById(Integer id);
}
