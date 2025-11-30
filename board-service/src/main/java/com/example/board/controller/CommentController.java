package com.example.board.controller;

import com.example.board.dto.CommentDto;
import com.example.board.entity.Comment;
import com.example.board.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @GetMapping
    public ResponseEntity<List<CommentDto>> findByPostId(@PathVariable Long postId) {
        log.info("댓글 목록 조회 요청: postId={}", postId);
        return ResponseEntity.ok(commentService.findByPostId(postId));
    }

    @PostMapping
    public ResponseEntity<CommentDto> save(@PathVariable Long postId, @RequestBody Comment comment) {
        try {
            log.info("댓글 생성 요청: postId={}", postId);
            CommentDto saved = commentService.save(postId, comment);
            log.info("댓글 생성 성공: ID={}, postId={}", saved.getId(), postId);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (RuntimeException e) {
            log.warn("댓글 생성 실패: postId={}, 오류={}", postId, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentDto> update(@PathVariable Long id, @RequestBody Comment comment) {
        try {
            log.info("댓글 수정 요청: ID={}", id);
            CommentDto updated = commentService.update(id, comment);
            log.info("댓글 수정 성공: ID={}", id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.warn("댓글 수정 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            log.info("댓글 삭제 요청: ID={}", id);
            commentService.delete(id);
            log.info("댓글 삭제 성공: ID={}", id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            log.warn("댓글 삭제 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
} 