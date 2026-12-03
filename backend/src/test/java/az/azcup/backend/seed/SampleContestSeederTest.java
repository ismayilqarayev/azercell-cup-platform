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
        assertThat(contest.isAdminOnly()).isTrue(); // yalnız admin görür
        assertThat(contest.getStartTime()).isBeforeOrEqualTo(java.time.Instant.now());
        assertThat(contest.getEndTime()).isAfter(contest.getStartTime());

        List<ContestProblem> problems = contestProblemRepository.findByContestOrderByOrderIndexAsc(contest);
        assertThat(problems).hasSize(5);
        for (ContestProblem problem : problems) {
            assertThat(problem.getPoints()).isEqualTo(100);
            // Mətn şagirdə həll üsulunu (dövr/şərt) ÖZÜ söyləməməli — bax: sinif-üstü şərh.
            assertThat(problem.getStatement()).doesNotContainIgnoringCase("dövr");
            assertThat(problem.getStatement()).doesNotContain("for", "while", "şərt (if", "%");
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

    // "Köhnə deploy" ssenarisi: yarış artıq var, amma onun bir məsələsinin mətni
    // hələ köhnə (spoiler) versiyadır — növbəti boot bunu YENİLƏMƏLİDİR, başqa
    // heç nəyə (başlıq, bal) toxunmadan.
    @Test
    void nextRunFixesALegacyStatementWithoutTouchingOtherFields() {
        Contest contest = contestRepository.findAll().stream()
            .filter(c -> SAMPLE_TITLE.equals(c.getTitle()))
            .findFirst()
            .orElseThrow();
        ContestProblem teaProblem = contestProblemRepository.findByContestOrderByOrderIndexAsc(contest).get(0);
        assertThat(teaProblem.getTitle()).isEqualTo("Çay dükanı");
        teaProblem.setStatement("Bu məsələni dövr (for və ya while) istifadə edərək həll et — köhnə spoiler mətn.");
        teaProblem.setPoints(55);
        contestProblemRepository.save(teaProblem);

        sampleContestSeeder.run();

        ContestProblem fixed = contestProblemRepository.findById(teaProblem.getId()).orElseThrow();
        assertThat(fixed.getStatement()).doesNotContainIgnoringCase("dövr");
        assertThat(fixed.getStatement()).contains("Rəşad yeni açdığı çay dükanında");
        assertThat(fixed.getPoints()).isEqualTo(55); // başqa sahəyə toxunulmayıb
    }

    // Bu qaydadan əvvəl yaradılmış nümunə yarışda adminOnly null-dur (hamıya görünürdü) —
    // növbəti boot onu gizlətməlidir; admin açıq şəkildə false edibsə, toxunmamalıdır.
    @Test
    void nextRunHidesALegacySampleContestButRespectsAnExplicitChoice() {
        Contest contest = contestRepository.findAll().stream()
            .filter(c -> SAMPLE_TITLE.equals(c.getTitle()))
            .findFirst()
            .orElseThrow();

        contest.setAdminOnly(null);
        contestRepository.save(contest);
        sampleContestSeeder.run();
        assertThat(contestRepository.findById(contest.getId()).orElseThrow().isAdminOnly()).isTrue();

        Contest reloaded = contestRepository.findById(contest.getId()).orElseThrow();
        reloaded.setAdminOnly(false);
        contestRepository.save(reloaded);
        sampleContestSeeder.run();
        assertThat(contestRepository.findById(contest.getId()).orElseThrow().getAdminOnly()).isFalse();

        reloaded = contestRepository.findById(contest.getId()).orElseThrow();
        reloaded.setAdminOnly(true); // digər testlər üçün ilkin vəziyyət
        contestRepository.save(reloaded);
    }
}
