package ru.skypro.homework.service;

import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;

/**
 * Сервис для работы с комментариями.
 */
public interface CommentService {

    Comments getCommentsByAdId(Integer adId);

    Comment addComment(Integer adId, String email, CreateOrUpdateComment comment);

    Comment updateComment(Integer adId, Integer commentId, String email, CreateOrUpdateComment comment);

    void deleteComment(Integer adId, Integer commentId, String email);
}
