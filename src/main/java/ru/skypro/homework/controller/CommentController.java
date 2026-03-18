package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.service.CommentService;

@Slf4j
@CrossOrigin(value = "http://localhost:3000")
@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/{adId}/comments")
    public ResponseEntity<Comments> getComments(@PathVariable Integer adId) {
        log.info("Запрос комментариев для объявления id: {}", adId);

        Comments comments = commentService.getCommentsByAdId(adId);
        return ResponseEntity.ok(comments);
    }

    @PostMapping("/{adId}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Integer adId,
            @RequestBody CreateOrUpdateComment comment,
            Authentication authentication) {
        String email = authentication.getName();
        log.info("Добавление комментария к объявлению {} от пользователя {}", adId, email);

        Comment newComment = commentService.addComment(adId, email, comment);
        return ResponseEntity.ok(newComment);
    }

    @DeleteMapping("/{adId}/comments/{commentId}")
    public ResponseEntity<?> deleteComment(
            @PathVariable Integer adId,
            @PathVariable Integer commentId,
            Authentication authentication) {
        String email = authentication.getName();
        log.info("Удаление комментария id: {} пользователем: {}", commentId, email);

        commentService.deleteComment(adId, commentId, email);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{adId}/comments/{commentId}")
    public ResponseEntity<Comment> updateComment(
            @PathVariable Integer adId,
            @PathVariable Integer commentId,
            @RequestBody CreateOrUpdateComment comment,
            Authentication authentication) {
        String email = authentication.getName();
        log.info("Обновление комментария id: {} пользователем: {}", commentId, email);

        Comment updatedComment = commentService.updateComment(adId, commentId, email, comment);
        return ResponseEntity.ok(updatedComment);
    }
}
