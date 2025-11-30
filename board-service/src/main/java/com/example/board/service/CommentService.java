package com.example.board.service;

import com.example.board.dto.CommentDto;
import com.example.board.entity.Comment;
import com.example.board.entity.Post;
import com.example.board.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostService postService;

    public List<CommentDto> findByPostId(Long postId) {
        log.debug("댓글 목록 조회: postId={}", postId);
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public CommentDto save(Long postId, Comment comment) {
        log.debug("댓글 생성: postId={}", postId);
        Post post = postService.findById(postId);
        comment.setPost(post);
        Comment saved = commentRepository.save(comment);
        log.info("댓글 생성 완료: ID={}, postId={}", saved.getId(), postId);
        return convertToDto(saved);
    }

    @Transactional
    public CommentDto update(Long id, Comment comment) {
        log.debug("댓글 수정: ID={}", id);
        Comment existingComment = commentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("댓글을 찾을 수 없음: ID={}", id);
                    return new RuntimeException("댓글을 찾을 수 없습니다.");
                });
        existingComment.setContent(comment.getContent());
        Comment saved = commentRepository.save(existingComment);
        log.info("댓글 수정 완료: ID={}", id);
        return convertToDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        log.debug("댓글 삭제: ID={}", id);
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("댓글을 찾을 수 없음: ID={}", id);
                    return new RuntimeException("댓글을 찾을 수 없습니다. ID: " + id);
                });
        commentRepository.delete(comment);
        log.info("댓글 삭제 완료: ID={}", id);
    }

    private CommentDto convertToDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());
        return dto;
    }
} 