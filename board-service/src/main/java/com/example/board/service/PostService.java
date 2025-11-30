package com.example.board.service;

import com.example.board.entity.Post;
import com.example.board.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {
    private final PostRepository postRepository;

    public Page<Post> findAll(int page) {
        log.debug("게시글 목록 조회: page={}", page);
        return postRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    public Post findById(Long id) {
        log.debug("게시글 조회: ID={}", id);
        return postRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("게시글을 찾을 수 없음: ID={}", id);
                    return new RuntimeException("게시글을 찾을 수 없습니다.");
                });
    }

    @Transactional
    public Post save(Post post) {
        log.debug("게시글 생성: title={}", post != null ? post.getTitle() : null);
        Post saved = postRepository.save(post);
        log.info("게시글 생성 완료: ID={}, title={}", saved.getId(), saved.getTitle());
        return saved;
    }

    @Transactional
    public Post update(Long id, Post post) {
        log.debug("게시글 수정: ID={}, title={}", id, post != null ? post.getTitle() : null);
        Post existingPost = findById(id);
        existingPost.setTitle(post.getTitle());
        existingPost.setContent(post.getContent());
        Post saved = postRepository.save(existingPost);
        log.info("게시글 수정 완료: ID={}", id);
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        log.debug("게시글 삭제: ID={}", id);
        Post post = postRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("게시글을 찾을 수 없음: ID={}", id);
                    return new RuntimeException("게시글을 찾을 수 없습니다. ID: " + id);
                });
        postRepository.delete(post);
        log.info("게시글 삭제 완료: ID={}", id);
    }
} 