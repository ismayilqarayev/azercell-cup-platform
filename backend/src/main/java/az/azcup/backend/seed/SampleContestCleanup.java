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
            removeSolutionHints();
        });
    }

    // Hekayə məsələlərinin köhnə şablonlarında şagirdə hansı qurluşdan istifadə etməli olduğunu deyən abzaslar var idi.
    // Şablonlar təmizlənib, amma o vaxt admin paneldən yaradılmış məsələlərin mətnində (bazada) qalıblar.
    static final List<String> SOLUTION_HINTS = List.of(
        "Bu məsələni dövr (for və ya while) istifadə edərək həll et: hər müştərinin sifarişini növbə ilə oxu və cəmə əlavə et.",
        "Hər sərnişinin yaşını dövr ilə oxu, şərt (if) yoxla və 18-dən kiçik olanların sayını hesabla.",
        "Bu məsələ şərt (if / else if / else) qurluşunun klassik nümunəsidir — dövrə ehtiyac yoxdur.",
        "Hər qutunun nömrəsini dövr ilə oxu, şərt ilə cüt olub-olmadığını yoxla (% əməliyyatından istifadə et) və cüt olanların sayını hesabla.",
        "Hər binanın hündürlüyünü dövr ilə oxu, şərt ilə indiyədək tapılan ən böyük qiymətlə müqayisə et və lazım gəldikdə yenilə."
    );

    // Yalnız məhz bu abzaslar silinir; mətnin qalanına (admin dəyişiklikləri daxil) toxunulmur.
    private void removeSolutionHints() {
        for (ContestProblem problem : contestProblemRepository.findAll()) {
            String statement = problem.getStatement();
            if (statement == null) {
                continue;
            }
            String cleaned = statement;
            for (String hint : SOLUTION_HINTS) {
                cleaned = cleaned.replace(hint, "");
            }
            if (!cleaned.equals(statement)) {
                problem.setStatement(cleaned.replaceAll("(\r?\n){3,}", "\n\n").strip());
                contestProblemRepository.save(problem);
                log.info("Removed solution hint from contest problem '{}' (id={})", problem.getTitle(), problem.getId());
            }
        }
    }

    // "Azercell cup" 05.12.2026 tarixində 10:00–12:00 (Bakı), yəni 2 saat olmalıdır. Admin paneldən
    // əvvəl 09:22 kimi daxil edilmişdi, sonra 09:30-a, sonra 10:00–11:00-a düzəldilmişdi. Yalnız məhz bu
    // köhnə vaxtları olan nüsxə dəyişdirilir — dəyişdiriləndən sonra (və ya admin vaxtı başqa cür qursa)
    // bu şərt bir daha ödənmir.
    static final Instant MAIN_WRONG_START_FROM = Instant.parse("2026-12-05T05:22:00Z");
    static final Instant MAIN_OLD_START = Instant.parse("2026-12-05T05:30:00Z");
    static final Instant MAIN_START = Instant.parse("2026-12-05T06:00:00Z");
    static final Instant MAIN_OLD_END = Instant.parse("2026-12-05T07:00:00Z");
    static final Instant MAIN_END = Instant.parse("2026-12-05T08:00:00Z");

    private void fixMainContestTime() {
        for (Contest contest : contestRepository.findAll()) {
            Instant start = contest.getStartTime();
            boolean oldStart = isWithinMinute(start, MAIN_WRONG_START_FROM) || isWithinMinute(start, MAIN_OLD_START);
            boolean oneHour = isWithinMinute(start, MAIN_START) && isWithinMinute(contest.getEndTime(), MAIN_OLD_END);
            if ("azercell cup".equalsIgnoreCase(contest.getTitle().trim()) && (oldStart || oneHour)) {
                contest.setStartTime(MAIN_START);
                contest.setEndTime(MAIN_END);
                contestRepository.save(contest);
                log.info("Rescheduled contest '{}' (id={}) to {} – {}", contest.getTitle(), contest.getId(), MAIN_START, MAIN_END);
            }
        }
    }

    private static boolean isWithinMinute(Instant time, Instant from) {
        return !time.isBefore(from) && time.isBefore(from.plusSeconds(60));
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
