package az.azcup.backend.seed;

import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestProblem;
import az.azcup.backend.repository.ContestProblemRepository;
import az.azcup.backend.repository.ContestRepository;
import az.azcup.backend.repository.ContestTestCaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// SampleContestSeeder — bax: sinif-üstü şərh. @SpringBootTest konteksti açılarkən
// SampleContestSeeder.run() CommandLineRunner kimi ARTIQ İŞLƏYİB (ilk boot), ona görə
// testlər bu nəticəni yoxlayır, sonra təkrar run() çağırıb idempotentliyi təsdiqləyir.
@SpringBootTest
@ActiveProfiles("test")
class SampleContestSeederTest {

    private static final String SAMPLE_TITLE = "Nümunə yarış — Dövrlər və şərt";

    @Autowired
    private SampleContestSeeder sampleContestSeeder;
    @Autowired
    private ContestRepository contestRepository;
    @Autowired
    private ContestProblemRepository contestProblemRepository;
    @Autowired
    private ContestTestCaseRepository contestTestCaseRepository;

    @Test
    void firstBootSeedsFiveProblemsEachWithThreeTestCases() {
        assertThat(contestRepository.existsByTitle(SAMPLE_TITLE)).isTrue();

        Contest contest = contestRepository.findAll().stream()
            .filter(c -> SAMPLE_TITLE.equals(c.getTitle()))
            .findFirst()
            .orElseThrow();
        assertThat(contest.getCreatedBy()).isNull();
        assertThat(contest.getStartTime()).isBeforeOrEqualTo(java.time.Instant.now());
        assertThat(contest.getEndTime()).isAfter(contest.getStartTime());

        List<ContestProblem> problems = contestProblemRepository.findByContestOrderByOrderIndexAsc(contest);
        assertThat(problems).hasSize(5);
        for (ContestProblem problem : problems) {
            assertThat(problem.getPoints()).isEqualTo(100);
            var testCases = contestTestCaseRepository.findByContestProblemOrderByOrderIndexAsc(problem);
            assertThat(testCases).hasSize(3);
            assertThat(testCases.stream().filter(tc -> !tc.isHidden()).count()).isEqualTo(1);
            assertThat(testCases.stream().filter(tc -> tc.isHidden()).count()).isEqualTo(2);
        }
    }

    @Test
    void secondRunIsANoOpAndDoesNotDuplicateTheSampleContest() {
        long countBefore = contestRepository.count();

        sampleContestSeeder.run();

        assertThat(contestRepository.count()).isEqualTo(countBefore);
    }
}
