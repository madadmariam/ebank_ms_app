package ma.mundiapolis.ebankbot.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ma.mundiapolis.ebankbot.agents.EbankAiAgent;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class EbankChatbotController {
    private final EbankAiAgent agent;

    public EbankChatbotController(EbankAiAgent agent) { this.agent = agent; }

    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> chat(@RequestParam("query") @Size(max = 2000) String query,
                                       @RequestParam("conversationId") @NotBlank String conversationId) {
        return answer(query, conversationId);
    }

    @PostMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> chat(@Valid @RequestBody ChatRequest request) {
        return answer(request.message(), request.conversationId());
    }

    private ResponseEntity<String> answer(String query, String conversationId) {
        try {
            return ResponseEntity.ok(agent.chat(query, conversationId));
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("Assistant indisponible. Vérifiez la configuration du modèle et des services MCP.");
        }
    }

    public record ChatRequest(@NotBlank @Size(max = 2000) String message,
                              @NotBlank @Size(max = 120) String conversationId) { }
}
