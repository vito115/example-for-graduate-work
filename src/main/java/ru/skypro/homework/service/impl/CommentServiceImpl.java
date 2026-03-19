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

/**
 * Реализация сервиса для работы с комментариями.
 * Управляет комментариями к объявлениям с проверкой прав доступа.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    /**
     * Получает все комментарии к объявлению.
     *
     * @param adId идентификатор объявления
     * @return список комментариев
     */
    @Override
    public Comments getCommentsByAdId(Integer adId) {
        log.info("Получение комментариев к объявлению id: {}", adId);

        // 1. Проверяем, существует ли объявление
        if (!adRepository.existsById(adId)) {
            throw new RuntimeException("Объявление не найдено");
        }

        // 2. Получаем все комментарии к этому объявлению
        List<CommentEntity> entities = commentRepository.findByAdPk(adId);

        // 3. Преобразуем в DTO и возвращаем
        List<Comment> commentDtos = entities.stream()
                .map(commentMapper::toDto)
                .collect(Collectors.toList());

        Comments comments = new Comments();
        comments.setCount(commentDtos.size());
        comments.setResults(commentDtos);

        return comments;
    }

    /**
     * Добавляет новый комментарий к объявлению.
     *
     * @param adId идентификатор объявления
     * @param email email автора
     * @param commentDto текст комментария
     * @return созданный комментарий
     */
    @Override
    @Transactional
    public Comment addComment(Integer adId, String email, CreateOrUpdateComment commentDto) {
        log.info("Добавление комментария к объявлению {} от пользователя {}", adId, email);

        // 1. Находим объявление, к которому добавляется комментарий
        AdEntity ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        // 2. Находим автора комментария
        UserEntity author = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // 3. Создаем новый комментарий
        CommentEntity entity = new CommentEntity();
        entity.setAd(ad);
        entity.setAuthor(author);
        entity.setText(commentDto.getText());
        // createdAt проставится автоматически через @CreationTimestamp

        // 4. Сохраняем в БД и возвращаем DTO
        CommentEntity savedEntity = commentRepository.save(entity);

        return commentMapper.toDto(savedEntity);
    }

    /**
     * Обновляет существующий комментарий.
     *
     * @param adId идентификатор объявления
     * @param commentId идентификатор комментария
     * @param email email пользователя
     * @param commentDto новый текст комментария
     * @return обновленный комментарий
     */
    @Override
    @Transactional
    public Comment updateComment(Integer adId, Integer commentId, String email, CreateOrUpdateComment commentDto) {
        log.info("Обновление комментария id: {}", commentId);

        // 1. Находим комментарий по ID
        CommentEntity entity = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Комментарий не найден"));

        // 2. Проверяем, что комментарий относится к указанному объявлению
        if (!entity.getAd().getPk().equals(adId)) {
            throw new RuntimeException("Комментарий не относится к этому объявлению");
        }

        // 3. Проверяем, что текущий пользователь является автором комментария
        if (!entity.getAuthor().getEmail().equals(email)) {
            throw new RuntimeException("Нет прав на редактирование этого комментария");
        }

        // 4. Обновляем текст и сохраняем
        entity.setText(commentDto.getText());
        CommentEntity updateEntity = commentRepository.save(entity);

        return commentMapper.toDto(updateEntity);
    }

    /**
     * Удаляет комментарий.
     *
     * @param adId идентификатор объявления
     * @param commentId идентификатор комментария
     * @param email email пользователя
     */
    @Override
    @Transactional
    public void deleteComment(Integer adId, Integer commentId, String email) {
        log.info("Удаление комментария id: {}", commentId);

        // 1. Находим комментарий по ID
        CommentEntity entity = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Комментарий не найден"));

        // 2. Проверяем, что комментарий относится к указанному объявлению
        if (!entity.getAd().getPk().equals(adId)) {
            throw new RuntimeException("Комментарий не относится к этому объявлению");
        }

        // 3. Находим текущего пользователя для проверки прав
        UserEntity currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // 4. Проверяем права: автор комментария, автор объявления или админ могут удалять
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

        // 5. Удаляем комментарий
        commentRepository.deleteById(commentId);
        log.info("Комментарий {} удален", commentId);
    }
}
