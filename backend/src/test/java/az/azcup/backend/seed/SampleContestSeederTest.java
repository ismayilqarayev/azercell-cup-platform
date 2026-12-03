package az.azcup.backend.seed;

import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestParticipant;
import az.azcup.backend.entity.ContestProblem;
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
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// SampleContestSeeder — bax: sinif-üstü şərh. @SpringBootTest konteksti açılarkən
// SampleContestSeeder.run() CommandLineRunner kimi ARTIQ İŞLƏYİB (ilk boot), ona görə
// testlər bu nəticəni yoxlayır, sonra təkrar run() çağırıb idempotentliyi təsdiqləyir.
@SpringBootTest
@ActiveProfiles("test")
class SampleContestSeederTest {

    @Autowired
    private SampleContestSeeder sampleContestSeeder;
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

    private Contest find(String title) {
        return contestRepository.findAll().stream()
            .filter(c -> title.equals(c.getTitle()))
            .findFirst()
            .orElse(null);
    }

    @Test
    void firstBootSeedsTheMainContestWithFiveProblemsEachWithThreeTestCases() {
        Contest contest = find(SampleContestSeeder.MAIN_TITLE);
        assertThat(contest).isNotNull();
        assertThat(find(SampleContestSeeder.LEGACY_SAMPLE_TITLE)).isNull();
        assertThat(contest.isAdminOnly()).isFalse(); // hamıya görünür
        // Admin hesabına bağlıdır (AdminBootstrapRunner seeder-dən əvvəl işləyir) — müəllimlər idarə edə bilmir.
        assertThat(contest.getCreatedBy()).isNotNull();
        assertThat(userRepository.findById(contest.getCreatedBy().getId()).orElseThrow().getRole()).isEqualTo(Role.ADMIN);
        assertThat(contest.getEndTime()).isAfter(contest.getStartTime());
        if (Instant.now().isBefore(SampleContestSeeder.SCHEDULED_END)) {
            // 5 dekabr 09:30–11:00 (Bakı, UTC+4)
            assertThat(contest.getStartTime()).isEqualTo(Instant.parse("2026-12-05T05:30:00Z"));
            assertThat(contest.getEndTime()).isEqualTo(Instant.parse("2026-12-05T07:00:00Z"));
        }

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
    void secondRunIsANoOpAndDoesNotDuplicateTheContest() {
        long countBefore = contestRepository.count();

        sampleContestSeeder.run();

        assertThat(contestRepository.count()).isEqualTo(countBefore);
    }

    // Əsas yarış artıq var, amma bir məsələsinin mətni köhnə (spoiler) versiyadır —
    // növbəti boot bunu YENİLƏMƏLİDİR, başqa heç nəyə (başlıq, bal) toxunmadan.
    @Test
    void nextRunFixesALegacyStatementWithoutTouchingOtherFields() {
        Contest contest = find(SampleContestSeeder.MAIN_TITLE);
        ContestProblem teaProblem = contestProblemRepository.findByContestOrderByOrderIndexAsc(contest).get(0);
        assertThat(teaProblem.getTitle()).isEqualTo("Çay dükanı");
        int originalPoints = teaProblem.getPoints();
        teaProblem.setStatement("Bu məsələni dövr (for və ya while) istifadə edərək həll et — köhnə spoiler mətn.");
        teaProblem.setPoints(55);
        contestProblemRepository.save(teaProblem);

        sampleContestSeeder.run();

        ContestProblem fixed = contestProblemRepository.findById(teaProblem.getId()).orElseThrow();
        assertThat(fixed.getStatement()).doesNotContainIgnoringCase("dövr");
        assertThat(fixed.getStatement()).contains("Rəşad yeni açdığı çay dükanında");
        assertThat(fixed.getPoints()).isEqualTo(55); // başqa sahəyə toxunulmayıb

        fixed.setPoints(originalPoints);
        contestProblemRepository.save(fixed);
    }

    // Canlıdakı köhnə "Nümunə yarış" (yalnız admin, 90 günlük) bir dəfəlik əsas yarışa çevrilir:
    // başlıq/vaxt/görünürlük yenilənir, nümunə dövründəki iştirakçılar silinir.
    @Test
    void legacySampleContestIsPromotedToTheMainContest() {
        Contest main = find(SampleContestSeeder.MAIN_TITLE);
        Instant start = Instant.parse("2026-12-03T07:00:00Z");
        main.setTitle(SampleContestSeeder.LEGACY_SAMPLE_TITLE);
        main.setAdminOnly(true);
        main.setCreatedBy(null);
        main.setStartTime(start);
        main.setEndTime(start.plus(90, ChronoUnit.DAYS));
        contestRepository.save(main);

        User student = new User();
        student.setFullName("Sınaq şagird");
        student.setEmail("seed-student-" + UUID.randomUUID() + "@example.com");
        student.setPasswordHash("x");
        student.setRole(Role.STUDENT);
        student.setApproved(true);
        student.setActive(true);
        student = userRepository.save(student);
        ContestParticipant participant = new ContestParticipant();
        participant.setContest(main);
        participant.setUser(student);
        contestParticipantRepository.save(participant);
        long countBefore = contestRepository.count();

        sampleContestSeeder.run();

        assertThat(contestRepository.count()).isEqualTo(countBefore); // yeni yarış yaradılmayıb
        assertThat(find(SampleContestSeeder.LEGACY_SAMPLE_TITLE)).isNull();
        Contest promoted = contestRepository.findById(main.getId()).orElseThrow();
        assertThat(promoted.getTitle()).isEqualTo(SampleContestSeeder.MAIN_TITLE);
        assertThat(promoted.isAdminOnly()).isFalse();
        assertThat(promoted.getCreatedBy()).isNotNull();
        assertThat(contestParticipantRepository.findByContest(promoted)).isEmpty();
        if (Instant.now().isBefore(SampleContestSeeder.SCHEDULED_END)) {
            assertThat(promoted.getStartTime()).isEqualTo(SampleContestSeeder.SCHEDULED_START);
            assertThat(promoted.getEndTime()).isEqualTo(SampleContestSeeder.SCHEDULED_END);
        }
    }
}
