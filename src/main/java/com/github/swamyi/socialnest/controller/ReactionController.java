package com.github.swamyi.socialnest.controller;

import com.github.swamyi.socialnest.dto.ReactionDTO;
import com.github.swamyi.socialnest.dto.ReactionRequest;
import com.github.swamyi.socialnest.service.ReactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reactions")
@RequiredArgsConstructor
public class ReactionController {

    private final ReactionService reactionService;

    @PostMapping
    public ResponseEntity<ReactionDTO> react(@Valid @RequestBody ReactionRequest request) {
        ReactionDTO result = reactionService.react(request);
        if (result == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(result);
    }
}
