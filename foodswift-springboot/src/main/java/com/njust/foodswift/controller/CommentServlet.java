package com.njust.foodswift.controller;

import com.njust.foodswift.Utils.TokenUtils;
import com.njust.foodswift.entity.Comment;
import com.njust.foodswift.entity.CommentImage;
import com.njust.foodswift.entity.User;
import com.njust.foodswift.service.CommentImageService;
import com.njust.foodswift.service.CommentService;
import com.njust.foodswift.service.FileStorageService;
import com.njust.foodswift.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.naming.AuthenticationException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
public class CommentServlet {

    @Autowired
    private  TokenUtils tokenUtils;
    @Autowired
    private  UserService userService;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private CommentImageService commentImageService;


    @PostMapping("/current")
    public ResponseEntity<Map<String, Object>> info(HttpServletRequest request){

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("token_")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("code", 401, "message", "未提供有效的 Token")
            );
        }

        // 解析 Token 获取用户 ID
        Integer id = tokenUtils.getUserIdFromToken(token);
        User user = userService.findById(id);
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", user.getUserType());
        responseBody.put("id", user.getId());
        responseBody.put("success", true);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/comments")
    public ResponseEntity<Map<String, Object>> comments(HttpServletRequest request){

        List<Comment> comments = commentService.selectAll();
        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", comments);
        responseBody.put("success", true);
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadAvatar(
            @RequestParam("rating") Integer rating,           // 评分
            @RequestParam("content") String content,         // 评论内容
            @RequestParam(value = "images", required = false) MultipartFile[] images,  // 图片数组
            HttpServletRequest request) {

        try {
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("token_")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        Map.of("code", 401, "message", "未提供有效的 Token")
                );
            }

            // 解析 Token 获取用户 ID
            Integer customerId = tokenUtils.getUserIdFromToken(token);
            User user = userService.findById(customerId);
            Comment comment = new Comment();
            comment.setCustomerId(customerId);
            comment.setContent(content);
            comment.setLikes(0);
            comment.setDislikes(0);
            comment.setRating(rating);
            comment.setCustomerName(user.getName());
            comment.setTime(LocalDateTime.now());
            commentService.insert(comment);
            int d=0;
            for(MultipartFile file : images){
                String avatarUrl = fileStorageService.updateAvatar(file);
                String fullAvatarUrl = "http://localhost:8080" + avatarUrl;
                CommentImage commentImage = new CommentImage();
                commentImage.setSortOrder(++d);
                commentImage.setCommentId(comment.getId());
                commentImage.setImageUrl(fullAvatarUrl);
                commentImageService.insertImage(commentImage);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "评论上传成功");
            response.put("data", comment);

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "评论上传失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 修改点赞接口
    @PostMapping("/{id}/like")
    public ResponseEntity<Map<String, Object>> like(
            @PathVariable("id") Integer commentId,
            HttpServletRequest request
    ){
        Comment comment = commentService.getById(commentId);

        // 获取当前用户ID
        String token = request.getHeader("Authorization");
        Integer userId = tokenUtils.getUserIdFromToken(token);

        // 检查用户是否已点踩
        if(comment.getDislikedUsers().contains(userId)) {
            comment.setDislikes(comment.getDislikes() - 1);
            comment.getDislikedUsers().remove(userId);
        }

        // 切换点赞状态
        if(comment.getLikedUsers().contains(userId)) {
            comment.setLikes(comment.getLikes() - 1);
            comment.getLikedUsers().remove(userId);
        } else {
            comment.setLikes(comment.getLikes() + 1);
            comment.getLikedUsers().add(userId);
        }

        commentService.update(comment);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", comment);
        responseBody.put("success", true);
        return ResponseEntity.ok(responseBody);
    }

    // 修改点踩接口
    @PostMapping("/{id}/dislike")
    public ResponseEntity<Map<String, Object>> dislike(
            @PathVariable("id") Integer commentId,
            HttpServletRequest request
    ){
        Comment comment = commentService.getById(commentId);

        // 获取当前用户ID
        String token = request.getHeader("Authorization");
        Integer userId = tokenUtils.getUserIdFromToken(token);

        // 检查用户是否已点赞
        if(comment.getLikedUsers().contains(userId)) {
            comment.setLikes(comment.getLikes() - 1);
            comment.getLikedUsers().remove(userId);
        }

        // 切换点踩状态
        if(comment.getDislikedUsers().contains(userId)) {
            comment.setDislikes(comment.getDislikes() - 1);
            comment.getDislikedUsers().remove(userId);
        } else {
            comment.setDislikes(comment.getDislikes() + 1);
            comment.getDislikedUsers().add(userId);
        }

        commentService.update(comment);

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("code", 200);
        responseBody.put("data", comment);
        responseBody.put("success", true);
        return ResponseEntity.ok(responseBody);
    }
}
