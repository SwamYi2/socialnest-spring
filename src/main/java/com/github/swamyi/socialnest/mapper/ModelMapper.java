package com.github.swamyi.socialnest.mapper;

import com.github.swamyi.socialnest.dto.*;
import com.github.swamyi.socialnest.model.*;
import org.springframework.stereotype.Component;

@Component
public class ModelMapper {

    public UserDTO toUserDTO(User user) {
        if (user == null) return null;
        return new UserDTO(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getImage_url(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }

    public PostDTO toPostDTO(Post post) {
        if (post == null) return null;
        return new PostDTO(
            post.getId(),
            post.getContent(),
            toUserDTO(post.getUser()),
            post.getLikeCount(),
            post.getDislikeCount(),
            post.getCommentCount(),
            post.getCreatedAt(),
            post.getUpdatedAt(),
            false,
            false
        );
    }

    public CommentDTO toCommentDTO(Comment comment) {
        if (comment == null) return null;
        return new CommentDTO(
            comment.getId(),
            comment.getContent(),
            toUserDTO(comment.getUser()),
            comment.getPost().getId(),
            comment.getCreatedAt(),
            comment.getUpdatedAt()
        );
    }

    public ReactionDTO toReactionDTO(Reaction reaction) {
        if (reaction == null) return null;
        return new ReactionDTO(
            reaction.getId(),
            reaction.getType(),
            reaction.getUser().getId(),
            reaction.getPost() != null ? reaction.getPost().getId() : null,
            reaction.getComment() != null ? reaction.getComment().getId() : null,
            reaction.getCreatedAt()
        );
    }
}
