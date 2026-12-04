
package com.jango.aicodereviewer;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class CodeReviewController {

    private final CodeReviewService codeReviewService;

    public CodeReviewController(CodeReviewService codeReviewService) {
        this.codeReviewService = codeReviewService;
    }

    @PostMapping("/review")
    public Map<String, String> reviewCode(
            @RequestBody CodeReviewRequest request) {

        if (request.getCode() == null || request.getCode().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Code cannot be empty"
            );
        }

        if (request.getLanguage() == null ||
                request.getLanguage().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Language cannot be empty"
            );
        }

        String review = codeReviewService.reviewCode(
                request.getCode(),
                request.getLanguage()
        );

        return Map.of(
                "language", request.getLanguage(),
                "review", review
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleAIError(
            RuntimeException e) {

        if (e instanceof ResponseStatusException) {
            ResponseStatusException validationError =
                    (ResponseStatusException) e;

            return ResponseEntity
                    .status(validationError.getStatusCode())
                    .body(Map.of(
                            "error", "VALIDATION_ERROR",
                            "message", validationError.getReason()
                    ));
        }

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "error", "AI_REVIEW_FAILED",
                        "message", "AI code review failed. Please try again later."
                ));
    }
}
