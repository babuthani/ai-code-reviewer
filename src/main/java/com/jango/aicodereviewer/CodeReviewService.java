
package com.jango.aicodereviewer;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class CodeReviewService {

    private final ChatClient chatClient;

    public CodeReviewService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    
public String reviewCode(String code, String language) {

    try {
        return chatClient.prompt()
                .system("""
                        You are an expert senior software engineer
                        and code reviewer.

                        Analyze the submitted code for:
                        1. Bugs and logical errors
                        2. Security vulnerabilities
                        3. Code quality issues
                        4. Performance problems
                        5. Best practices
                        Severity guidelines:

- HIGH: Critical security vulnerabilities, serious bugs,
  or issues likely to cause major failures or data loss.

- MEDIUM: Meaningful bugs, missing input validation,
  incorrect edge-case handling, or potential runtime errors.

- LOW: Minor maintainability, readability, naming,
  and code-style improvements.

Do not classify every finding as LOW.
Choose severity based on actual impact.

                        Return ONLY valid JSON in this exact structure:

                        {
                          "summary": "Brief review summary",
                          "overallRisk": "HIGH, MEDIUM, LOW, or NONE",
                          "findings": [
                            {
                              "severity": "HIGH, MEDIUM, or LOW",
                              "issue": "Problem title",
                              "explanation": "Why this is a problem",
                              "suggestedFix": "How to fix it"
                            }
                          ]
                        }

                        If no issues are found, return an empty findings array.
                        Do not include Markdown code fences or extra text.
                        """)
                .user("Review this " + language + " code:\n\n" + code)
                .call()
                .content();

    } catch (Exception e) {
        throw new RuntimeException(
                "AI code review failed. Please try again later.", e);
    }
}

}
