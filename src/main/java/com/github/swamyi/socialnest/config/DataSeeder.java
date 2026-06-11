package com.github.swamyi.socialnest.config;

import com.github.swamyi.socialnest.model.Comment;
import com.github.swamyi.socialnest.model.Post;
import com.github.swamyi.socialnest.model.Reaction;
import com.github.swamyi.socialnest.model.User;
import com.github.swamyi.socialnest.repository.CommentRepository;
import com.github.swamyi.socialnest.repository.PostRepository;
import com.github.swamyi.socialnest.repository.ReactionRepository;
import com.github.swamyi.socialnest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ReactionRepository reactionRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            System.out.println("Seeding rich sample data for DEV environment...");

            // 1. Create Users
            User john = createUser("john@example.com", "John", "Doe", "https://i.pravatar.cc/150?u=john");
            User jane = createUser("jane@example.com", "Jane", "Smith", "https://i.pravatar.cc/150?u=jane");
            User alex = createUser("alex@example.com", "Alex", "Johnson", "https://i.pravatar.cc/150?u=alex");
            User sarah = createUser("sarah@example.com", "Sarah", "Wilson", "https://i.pravatar.cc/150?u=sarah");

            userRepository.saveAll(List.of(john, jane, alex, sarah));

            // 2. Create Posts
            Post post1 = createPost(john, "Hello SocialNest! Excited to be here. 🚀");
            Post post2 = createPost(jane, "Just finished a great workout! Feeling energized. 💪");
            Post post3 = createPost(alex, "Does anyone have recommendations for a good React 19 tutorial?");
            Post post4 = createPost(sarah, "Look at this beautiful sunset I caught today! 🌅");
            Post post5 = createPost(john, "Coding late into the night. Java 21 is awesome!");

            postRepository.saveAll(List.of(post1, post2, post3, post4, post5));

            // 3. Create Comments
            Comment c1 = createComment(jane, post1, "Welcome, John! Happy to see you here.");
            Comment c2 = createComment(alex, post1, "Glad you joined, mate!");
            Comment c3 = createComment(john, post2, "Keep it up, Jane! Consistency is key.");
            Comment c4 = createComment(sarah, post3, "I highly recommend the official React docs, they are much better now.");
            Comment c5 = createComment(jane, post4, "Wow, that's absolutely stunning!");

            commentRepository.saveAll(List.of(c1, c2, c3, c4, c5));

            // 4. Create Reactions
            reactionRepository.save(createPostReaction(jane, post1, Reaction.ReactionType.LIKE));
            reactionRepository.save(createPostReaction(alex, post1, Reaction.ReactionType.LIKE));
            reactionRepository.save(createPostReaction(john, post2, Reaction.ReactionType.LIKE));
            reactionRepository.save(createPostReaction(jane, post3, Reaction.ReactionType.LIKE));
            reactionRepository.save(createPostReaction(john, post4, Reaction.ReactionType.LIKE));
            reactionRepository.save(createCommentReaction(john, c1, Reaction.ReactionType.LIKE));

            System.out.println("Rich sample data seeding completed.");
        }
    }

    private User createUser(String email, String firstName, String lastName, String imageUrl) {
        User user = new User();
        user.setUsername(email);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setImage_url(imageUrl);
        return user;
    }

    private Post createPost(User user, String content) {
        Post post = new Post();
        post.setUser(user);
        post.setContent(content);
        return post;
    }

    private Comment createComment(User user, Post post, String content) {
        Comment comment = new Comment();
        comment.setUser(user);
        comment.setPost(post);
        comment.setContent(content);
        return comment;
    }

    private Reaction createPostReaction(User user, Post post, Reaction.ReactionType type) {
        Reaction reaction = new Reaction();
        reaction.setUser(user);
        reaction.setPost(post);
        reaction.setType(type);
        return reaction;
    }

    private Reaction createCommentReaction(User user, Comment comment, Reaction.ReactionType type) {
        Reaction reaction = new Reaction();
        reaction.setUser(user);
        reaction.setComment(comment);
        reaction.setType(type);
        return reaction;
    }
}
