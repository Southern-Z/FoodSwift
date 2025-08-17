package com.njust.foodswift.service;

import com.njust.foodswift.mapper.CommentDao;
import com.njust.foodswift.entity.Comment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class CommentService {

    @Autowired
    private CommentDao commentDao;
    public List<Comment> selectAll(){
        return commentDao.selectAll();
    }

    public void update(Comment comment) {
        commentDao.update(comment);
    }
    public void insert(Comment comment) {
        commentDao.insert(comment);
    }
    public Comment getById(Integer id) {
        return commentDao.getById(id);
    }
}
