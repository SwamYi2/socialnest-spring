package com.github.swamyi.socialnest.repository;

import com.github.swamyi.socialnest.model.Comment;
import com.github.swamyi.socialnest.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostOrderByCreatedAtAsc(Post post);
    List<Comment> findByPostIdOrderByCreatedAtAsc(Long postId);
}
