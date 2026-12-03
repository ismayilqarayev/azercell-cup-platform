package az.azcup.backend.seed;

import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestProblem;
import az.azcup.backend.repository.ContestParticipantRepository;
import az.azcup.backend.repository.ContestProblemRepository;
import az.azcup.backend.repository.ContestRepository;
import az.azcup.backend.repository.ContestSubmissionRepository;
import az.azcup.backend.repository.ContestTestCaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * Əvvəlki deploy-ların avtomatik yaratdığı nümunə yarışı ("Nümunə yarış — Dövrlər və şərt",
 * sonra "Yarış — Dövrlər və şərt" adı ilə) SİLİR — əsas yarış admin paneldən əl ilə yaradılıb
 * (məs. "Azercell cup"), bu avtomatik yarışa ehtiyac qalmayıb və artıq yaradılmır.
 *
 * FK-lar ON DELETE CASCADE deyil (bax: ContestAdminService.deleteContest), ona görə əlaqəli
 * sətirlər əl ilə, düzgün sırada silinir: göndərişlər → iştirakçılar → test halları → məsələlər → yarış.
 *
 * Təhlükəsizlik: yalnız bu iki başlıqlı VƏ CUTOFF-dan əvvəl yaradılmış yarışlar silinir — admin
 * gələcəkdə eyni adla yeni yarış yaratsa, ona toxunulmur. Silinəcək yarış yoxdursa, heç nə etmir.
 */
@Component
@Order(10)
public class SampleContestCleanup implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleContestCleanup.class);

    static final Set<String> TITLES = Set.of("Nümunə yarış — Dövrlər və şərt", "Yarış — Dövrlər və şərt");
    // Avtomatik yarış bu tarixdən əvvəl yaradılıb; bundan sonra yaradılan eyniadlı yarış adminindir.
    static final Instant CUTOFF = Instant.parse("2026-12-04T00:00:00Z");

    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final ContestTestCaseRepository contestTestCaseRepository;
    private final ContestParticipantRepository contestParticipantRepository;
    private final ContestSubmissionRepository contestSubmissionRepository;
    private final TransactionTemplate transactionTemplate;

    public SampleContestCleanup(
        ContestRepository contestRepository,
        ContestProblemRepository contestProblemRepository,
        ContestTestCaseRepository contestTestCaseRepository,
        ContestParticipantRepository contestParticipantRepository,
        ContestSubmissionRepository contestSubmissionRepository,
        PlatformTransactionManager transactionManager
    ) {
        this.contestRepository = contestRepository;
        this.contestProblemRepository = contestProblemRepository;
        this.contestTestCaseRepository = contestTestCaseRepository;
        this.contestParticipantRepository = contestParticipantRepository;
        this.contestSubmissionRepository = contestSubmissionRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public void run(String... args) {
        transactionTemplate.executeWithoutResult(status -> {
            List<Contest> targets = contestRepository.findAll().stream()
                .filter(c -> TITLES.contains(c.getTitle()))
                .filter(c -> c.getCreatedAt() != null && c.getCreatedAt().isBefore(CUTOFF))
                .toList();
            for (Contest contest : targets) {
                delete(contest);
            }
            fixMainContestTime();
        });
    }

    // "Azercell cup" admin paneldən 05.12.2026 09:22–11:07 kimi daxil edilib; nəzərdə tutulan vaxt
    // 09:30–11:00 (Bakı) idi. Yalnız məhz 09:22-də başlayan nüsxə düzəldilir — düzəldiləndən sonra
    // (və ya admin vaxtı başqa cür dəyişsə) bu şərt bir daha ödənmir.
    static final Instant MAIN_WRONG_START_FROM = Instant.parse("2026-12-05T05:22:00Z");
    static final Instant MAIN_START = Instant.parse("2026-12-05T05:30:00Z");
    static final Instant MAIN_END = Instant.parse("2026-12-05T07:00:00Z");

    private void fixMainContestTime() {
        for (Contest contest : contestRepository.findAll()) {
            Instant start = contest.getStartTime();
            if ("azercell cup".equalsIgnoreCase(contest.getTitle().trim())
                && !start.isBefore(MAIN_WRONG_START_FROM)
                && start.isBefore(MAIN_WRONG_START_FROM.plusSeconds(60))) {
                contest.setStartTime(MAIN_START);
                contest.setEndTime(MAIN_END);
                contestRepository.save(contest);
                log.info("Rescheduled contest '{}' (id={}) to {} – {}", contest.getTitle(), contest.getId(), MAIN_START, MAIN_END);
            }
        }
    }

    private void delete(Contest contest) {
        var submissions = contestSubmissionRepository.findByContestOrderBySubmittedAtAsc(contest);
        contestSubmissionRepository.deleteAll(submissions);
        var participants = contestParticipantRepository.findByContest(contest);
        contestParticipantRepository.deleteAll(participants);
        List<ContestProblem> problems = contestProblemRepository.findByContestOrderByOrderIndexAsc(contest);
        for (ContestProblem problem : problems) {
            contestTestCaseRepository.deleteAll(contestTestCaseRepository.findByContestProblemOrderByOrderIndexAsc(problem));
        }
        contestProblemRepository.deleteAll(problems);
        contestRepository.delete(contest);
        log.info("Deleted auto-created contest '{}' (id={}): {} problem(s), {} participant(s), {} submission(s)",
            contest.getTitle(), contest.getId(), problems.size(), participants.size(), submissions.size());
    }
}
