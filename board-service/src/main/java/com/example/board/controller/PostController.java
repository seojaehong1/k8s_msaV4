package com.example.board.controller;

import com.example.board.entity.Post;
import com.example.board.service.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @GetMapping
    public ResponseEntity<Page<Post>> findAll(@RequestParam(defaultValue = "0") int page) {
        log.info("게시글 목록 조회 요청: page={}", page);
        return ResponseEntity.ok(postService.findAll(page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Post> findById(@PathVariable Long id) {
        try {
            log.info("게시글 조회 요청: ID={}", id);
            return ResponseEntity.ok(postService.findById(id));
        } catch (RuntimeException e) {
            log.warn("게시글 조회 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Post> save(@RequestBody Post post) {
        log.info("게시글 생성 요청: title={}", post != null ? post.getTitle() : null);
        Post saved = postService.save(post);
        log.info("게시글 생성 성공: ID={}, title={}", saved.getId(), saved.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Post> update(@PathVariable Long id, @RequestBody Post post) {
        try {
            log.info("게시글 수정 요청: ID={}, title={}", id, post != null ? post.getTitle() : null);
            Post updated = postService.update(id, post);
            log.info("게시글 수정 성공: ID={}", id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.warn("게시글 수정 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            log.info("게시글 삭제 요청: ID={}", id);
            postService.delete(id);
            log.info("게시글 삭제 성공: ID={}", id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            log.warn("게시글 삭제 실패: ID={}, 오류={}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
} 