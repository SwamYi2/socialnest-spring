package com.github.swamyi.socialnest.repository;

import com.github.swamyi.socialnest.dto.PostDTO;
import com.github.swamyi.socialnest.model.Post;
import com.github.swamyi.socialnest.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByUserOrderByCreatedAtDesc(User user);

    List<Post> findByIdLessThanOrderByIdDesc(Long id, Pageable pageable);

    List<Post> findAllByOrderByIdDesc(Pageable pageable);

    @Query("""
        SELECT new com.github.swamyi.socialnest.dto.PostDTO(
            p.id, p.content, 
            new com.github.swamyi.socialnest.dto.UserDTO(u.id, u.username, u.email, u.firstName, u.lastName, u.image_url, u.createdAt, u.updatedAt),
            p.likeCount, p.dislikeCount, p.commentCount, 
            p.createdAt, p.updatedAt,
            (CASE WHEN r.type = 'LIKE' THEN true ELSE false END),
            (CASE WHEN r.type = 'DISLIKE' THEN true ELSE false END)
        )
        FROM Post p
        JOIN p.user u
        LEFT JOIN Reaction r ON r.post = p AND r.user.id = :currentUserId
        WHERE (:cursor IS NULL OR p.id < :cursor)
        ORDER BY p.id DESC
    """)
    List<PostDTO> findPostsWithReaction(Long currentUserId, Long cursor, Pageable pageable);

    @Query("""
        SELECT new com.github.swamyi.socialnest.dto.PostDTO(
            p.id, p.content, 
            new com.github.swamyi.socialnest.dto.UserDTO(u.id, u.username, u.email, u.firstName, u.lastName, u.image_url, u.createdAt, u.updatedAt),
            p.likeCount, p.dislikeCount, p.commentCount, 
            p.createdAt, p.updatedAt,
            (CASE WHEN r.type = 'LIKE' THEN true ELSE false END),
            (CASE WHEN r.type = 'DISLIKE' THEN true ELSE false END)
        )
        FROM Post p
        JOIN p.user u
        LEFT JOIN Reaction r ON r.post = p AND r.user.id = :currentUserId
        WHERE p.id = :postId
    """)
    java.util.Optional<PostDTO> findPostWithReaction(Long currentUserId, Long postId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Post p SET p.likeCount = p.likeCount + 1 WHERE p.id = :id")
    void incrementLikeCount(Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Post p SET p.likeCount = p.likeCount - 1 WHERE p.id = :id")
    void decrementLikeCount(Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Post p SET p.dislikeCount = p.dislikeCount + 1 WHERE p.id = :id")
    void incrementDislikeCount(Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Post p SET p.dislikeCount = p.dislikeCount - 1 WHERE p.id = :id")
    void decrementDislikeCount(Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Post p SET p.commentCount = p.commentCount + 1 WHERE p.id = :id")
    void incrementCommentCount(Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Post p SET p.commentCount = p.commentCount - 1 WHERE p.id = :id")
    void decrementCommentCount(Long id);
}
