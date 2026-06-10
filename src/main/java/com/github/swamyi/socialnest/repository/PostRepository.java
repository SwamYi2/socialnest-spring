package com.github.swamyi.socialnest.repository;

import com.github.swamyi.socialnest.model.Post;
import com.github.swamyi.socialnest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByUserOrderByCreatedAtDesc(User user);
}
