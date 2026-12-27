package com.nancy.tracker.problem;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import com.nancy.tracker.user.UserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

    record ProblemRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 500) @Pattern(regexp = "https?://.+") String url,
        @NotNull Difficulty difficulty,
        LocalDate solvedOn) {
    }

    record ProblemResponse(Long id, String title, String url, Difficulty difficulty,
                           LocalDate solvedOn, int revisionStage, LocalDate nextRevisionOn) {

        static ProblemResponse from(Problem p) {
            return new ProblemResponse(p.getId(), p.getTitle(), p.getUrl(), p.getDifficulty(),
                p.getSolvedOn(), p.getRevisionStage(), p.getNextRevisionOn());
        }
    }

    private final ProblemRepository problems;
    private final UserRepository users;

    ProblemController(ProblemRepository problems, UserRepository users) {
        this.problems = problems;
        this.users = users;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProblemResponse add(@Valid @RequestBody ProblemRequest request, Authentication authentication) {
        LocalDate today = LocalDate.now(INDIA);
        LocalDate solvedOn = request.solvedOn() == null ? today : request.solvedOn();
        if (solvedOn.isAfter(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solved date is in the future");
        }
        Problem problem = new Problem(userId(authentication), request.title(), request.url(),
            request.difficulty(), solvedOn);
        return ProblemResponse.from(problems.save(problem));
    }

    @GetMapping
    List<ProblemResponse> all(Authentication authentication) {
        return problems.findByUserIdOrderByNextRevisionOn(userId(authentication))
            .stream().map(ProblemResponse::from).toList();
    }

    @GetMapping("/due")
    List<ProblemResponse> due(Authentication authentication) {
        return problems.findByUserIdAndNextRevisionOnLessThanEqualOrderByNextRevisionOn(
                userId(authentication), LocalDate.now(INDIA))
            .stream().map(ProblemResponse::from).toList();
    }

    @PostMapping("/{id}/revise")
    ProblemResponse revise(@PathVariable Long id, Authentication authentication) {
        Problem problem = problems.findByIdAndUserId(id, userId(authentication))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Problem not found"));
        LocalDate today = LocalDate.now(INDIA);
        if (problem.getNextRevisionOn().isAfter(today)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not due yet");
        }
        problem.markRevised(today);
        return ProblemResponse.from(problems.save(problem));
    }

    private Long userId(Authentication authentication) {
        return users.findByEmail(authentication.getName()).orElseThrow().getId();
    }
}
