package com.njust.foodswift.service;

import com.njust.foodswift.mapper.CommentImageDao;
import com.njust.foodswift.entity.CommentImage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CommentImageService {

    @Autowired
    private CommentImageDao commentImageDao;
    public void insertImage(CommentImage image) {
        commentImageDao.insertCommentImage(image);
    }
}
