package com.github.swamyi.socialnest.repository;

import com.github.swamyi.socialnest.model.Comment;
import com.github.swamyi.socialnest.model.Post;
import com.github.swamyi.socialnest.model.Reaction;
import com.github.swamyi.socialnest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReactionRepository extends JpaRepository<Reaction, Long> {
    Optional<Reaction> findByUserAndPost(User user, Post post);
    Optional<Reaction> findByUserAndComment(User user, Comment comment);
    long countByPostAndType(Post post, Reaction.ReactionType type);
    long countByCommentAndType(Comment comment, Reaction.ReactionType type);
}
