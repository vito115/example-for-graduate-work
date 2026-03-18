package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.CommentService;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    @Override
    public Comments getCommentsByAdId(Integer adId) {
        log.info("Получение комментариев к объявлению id: {}", adId);

        if (!adRepository.existsById(adId)) {
            throw new RuntimeException("Объявление не найдено");
        }

        List<CommentEntity> entities = commentRepository.findByAdPk(adId);

        List<Comment> commentDtos = entities.stream()
                .map(commentMapper::toDto)
                .collect(Collectors.toList());

        Comments comments = new Comments();
        comments.setCount(commentDtos.size());
        comments.setResults(commentDtos);

        return comments;
    }

    @Override
    @Transactional
    public Comment addComment(Integer adId, String email, CreateOrUpdateComment commentDto) {
        log.info("Добавление комментария к объявлению {} от пользователя {}", adId, email);

        AdEntity ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        UserEntity author = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        CommentEntity entity = new CommentEntity();
        entity.setAd(ad);
        entity.setAuthor(author);
        entity.setText(commentDto.getText());

        CommentEntity savedEntity = commentRepository.save(entity);

        return commentMapper.toDto(savedEntity);
    }

    @Override
    @Transactional
    public Comment updateComment(Integer adId, Integer commentId, String email, CreateOrUpdateComment commentDto) {
        log.info("Обновление комментария id: {}", commentId);

        CommentEntity entity = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Комментарий не найден"));

        if (!entity.getAd().getPk().equals(adId)) {
            throw new RuntimeException("Комментарий не относится к этому объявлению");
        }

        // Проверка ПРАВ: только автор комментария
        if (!entity.getAuthor().getEmail().equals(email)) {
            throw new RuntimeException("Нет прав на редактирование этого комментария");
        }

        entity.setText(commentDto.getText());

        CommentEntity updateEntity = commentRepository.save(entity);

        return commentMapper.toDto(updateEntity);
    }

    @Override
    @Transactional
    public void deleteComment(Integer adId, Integer commentId, String email) {
        log.info("Удаление комментария id: {}", commentId);

        CommentEntity entity = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Комментарий не найден"));

        if (!entity.getAd().getPk().equals(adId)) {
            throw new RuntimeException("Комментарий не относится к этому объявлению");
        }

        UserEntity currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // Проверка ПРАВ: автор комментария, автор объявления или админ
        boolean isCommentAuthor = entity.getAuthor().getEmail().equals(email);
        boolean isAdAuthor = entity.getAd().getAuthor().getEmail().equals(email);
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        log.info("Автор комментария: {}", entity.getAuthor().getEmail());
        log.info("Автор объявления: {}", entity.getAd().getAuthor().getEmail());
        log.info("Текущий пользователь: {}, роль: {}", email, currentUser.getRole());
        log.info("isCommentAuthor: {}, isAdAuthor: {}, isAdmin: {}",
                isCommentAuthor, isAdAuthor, isAdmin);

        if (!isCommentAuthor && !isAdAuthor && !isAdmin) {
            throw new RuntimeException("Нет прав на удаление этого комментария");
        }

        commentRepository.deleteById(commentId);
        log.info("Комментарий {} удален", commentId);
    }
}
