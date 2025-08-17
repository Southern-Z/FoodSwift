package com.njust.foodswift.mapper;

import com.njust.foodswift.entity.CommentImage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentImageDao {
    void insertCommentImage(CommentImage commentImage);
}
