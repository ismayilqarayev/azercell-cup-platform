package az.azcup.backend.seed;

import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestParticipant;
import az.azcup.backend.entity.ContestProblem;
import az.azcup.backend.entity.ContestTestCase;
import az.azcup.backend.entity.Role;
import az.azcup.backend.entity.User;
import az.azcup.backend.repository.ContestParticipantRepository;
import az.azcup.backend.repository.ContestProblemRepository;
import az.azcup.backend.repository.ContestRepository;
import az.azcup.backend.repository.ContestTestCaseRepository;
import az.azcup.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SampleContestCleanupTest {

    @Autowired
    private SampleContestCleanup cleanup;
    @Autowired
    private ContestRepository contestRepository;
    @Autowired
    private ContestProblemRepository contestProblemRepository;
    @Autowired
    private ContestTestCaseRepository contestTestCaseRepository;
    @Autowired
    private ContestParticipantRepository contestParticipantRepository;
    @Autowired
    private UserRepository userRepository;

    private Contest contest(String title, Instant createdAt) {
        Contest c = new Contest();
        c.setTitle(title);
        c.setStartTime(Instant.parse("2026-12-05T05:30:00Z"));
        c.setEndTime(Instant.parse("2026-12-05T07:00:00Z"));
        c.setCreatedAt(createdAt);
        c = contestRepository.save(c);
        ContestProblem p = new ContestProblem();
        p.setContest(c);
        p.setTitle("Çay dükanı");
        p.setStatement("...");
        p.setPoints(100);
        p = contestProblemRepository.save(p);
        ContestTestCase tc = new ContestTestCase();
        tc.setContestProblem(p);
        tc.setInput("1");
        tc.setExpectedOutput("1");
        contestTestCaseRepository.save(tc);
        return c;
    }

    @Test
    void deletesTheAutoCreatedContestWithAllRowsButKeepsOthers() {
        Contest old = contest("Yarış — Dövrlər və şərt", Instant.parse("2026-12-02T10:00:00Z"));
        Contest legacy = contest("Nümunə yarış — Dövrlər və şərt", Instant.parse("2026-12-01T10:00:00Z"));
        Contest main = contest("Azercell cup", Instant.parse("2026-12-03T08:00:00Z"));
        Contest newSameName = contest("Yarış — Dövrlər və şərt", SampleContestCleanup.CUTOFF.plus(1, ChronoUnit.DAYS));

        User student = new User();
        student.setFullName("S");
        student.setEmail("cleanup-" + UUID.randomUUID() + "@example.com");
        student.setPasswordHash("x");
        student.setRole(Role.STUDENT);
        student.setApproved(true);
        student.setActive(true);
        student = userRepository.save(student);
        ContestParticipant participant = new ContestParticipant();
        participant.setContest(old);
        participant.setUser(student);
        contestParticipantRepository.save(participant);

        cleanup.run();

        assertThat(contestRepository.findById(old.getId())).isEmpty();
        assertThat(contestRepository.findById(legacy.getId())).isEmpty();
        assertThat(contestRepository.findById(main.getId())).isPresent();
        assertThat(contestRepository.findById(newSameName.getId())).isPresent();
        assertThat(contestProblemRepository.findByContestOrderByOrderIndexAsc(main)).hasSize(1);

        cleanup.run(); // təkrar işləmək zərərsizdir
        assertThat(contestRepository.findById(main.getId())).isPresent();
    }

    // "Azercell cup"-un köhnə vaxtları (09:22, 09:30, 10:00–11:00) → 10:00–12:00 olur; başqa vaxtlı nüsxəyə toxunulmur.
    @Test
    void movesTheAzercellCupTo1000To1200OnlyFromItsOldTimes() {
        Contest previous = contest("Azercell cup", Instant.parse("2026-12-03T08:00:00Z")); // 09:30
        Contest wrong = contest("Azercell cup", Instant.parse("2026-12-03T08:00:00Z"));
        wrong.setStartTime(Instant.parse("2026-12-05T05:22:00Z"));
        wrong.setEndTime(Instant.parse("2026-12-05T07:07:00Z"));
        contestRepository.save(wrong);
        Contest other = contest("Azercell cup", Instant.parse("2026-12-03T08:00:00Z"));
        other.setStartTime(Instant.parse("2026-12-06T05:00:00Z"));
        other.setEndTime(Instant.parse("2026-12-06T07:00:00Z"));
        contestRepository.save(other);
        Contest oneHour = contest("Azercell cup", Instant.parse("2026-12-03T08:00:00Z")); // 10:00–11:00
        oneHour.setStartTime(Instant.parse("2026-12-05T06:00:00Z"));
        contestRepository.save(oneHour);

        cleanup.run();

        for (Contest moved : new Contest[] {wrong, previous, oneHour}) {
            Contest fixed = contestRepository.findById(moved.getId()).orElseThrow();
            assertThat(fixed.getStartTime()).isEqualTo(Instant.parse("2026-12-05T06:00:00Z"));
            assertThat(fixed.getEndTime()).isEqualTo(Instant.parse("2026-12-05T08:00:00Z"));
        }
        assertThat(contestRepository.findById(other.getId()).orElseThrow().getStartTime())
            .isEqualTo(Instant.parse("2026-12-06T05:00:00Z"));
    }

    // Bazada qalmış köməkçi abzas silinir, mətnin qalanı dəyişmir.
    @Test
    void removesSolutionHintsFromContestProblems() {
        Contest main = contest("Azercell cup", Instant.parse("2026-12-03T08:00:00Z"));
        ContestProblem problem = contestProblemRepository.findByContestOrderByOrderIndexAsc(main).get(0);
        problem.setStatement("Hekayə.\n\nTapşırıq.\n\n" + SampleContestCleanup.SOLUTION_HINTS.get(0));
        contestProblemRepository.save(problem);

        cleanup.run();

        assertThat(contestProblemRepository.findById(problem.getId()).orElseThrow().getStatement())
            .isEqualTo("Hekayə.\n\nTapşırıq.");
    }
}
