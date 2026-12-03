package az.azcup.backend.seed;

import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestParticipant;
import az.azcup.backend.entity.ContestProblem;
import az.azcup.backend.entity.ContestSubmission;
import az.azcup.backend.entity.ContestTestCase;
import az.azcup.backend.entity.Role;
import az.azcup.backend.repository.ContestParticipantRepository;
import az.azcup.backend.repository.ContestProblemRepository;
import az.azcup.backend.repository.ContestRepository;
import az.azcup.backend.repository.ContestSubmissionRepository;
import az.azcup.backend.repository.ContestTestCaseRepository;
import az.azcup.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * Əsas yarışı yaradır: dövr (for/while) və şərt (if/else) mövzularında 5
 * hekayəli məsələ, hər birinin nümunə+gizli test halları ilə birlikdə.
 * Vaxt: 5 dekabr 2026, 09:30–11:00 Bakı vaxtı (SCHEDULED_START/END); o gün
 * keçibsə (məs. yeni quraşdırma) — dərhal başlayan 90 günlük yarış.
 *
 * Yarış hamıya görünür (şagird, müəllim, admin siyahıda görür), amma başlamamış
 * məsələləri YALNIZ admin görür və yoxlaya bilir; şagird qoşula bilmir, müəllim
 * məsələləri görmür (bax: ContestService.getDetail/join). createdBy = admin,
 * ona görə müəllimlər onu idarəetmə panelində görmür/dəyişə bilmir.
 *
 * ƏN VACİB: məsələ mətnləri şagirdə HANSI qurluşu (dövr/şərt) istifadə
 * etməli olduğunu demir — bu, şagirdin özünün tapmalı olduğu şeydir, ona görə
 * "dövr ilə oxu", "for/while istifadə et", "şərt (if) yoxla" kimi ifadələr
 * BİLƏRƏKDƏN mətndə YOXDUR, yalnız hekayə və tapşırığın NƏ olduğu izah olunur.
 *
 * Köhnə "Nümunə yarış — Dövrlər və şərt" (yalnız admin, sınaq üçün) canlıda
 * artıq varsa, bir dəfəlik ƏSAS yarışa çevrilir: başlıq/təsvir/vaxt yenilənir,
 * hamıya açılır, nümunə dövründəki qoşulma və göndərişlər SİLİNİR (əsas
 * reytinq sıfırdan başlasın). Köhnə başlıq dəyişdiyi üçün bu yalnız bir dəfə işləyir.
 *
 * İdempotentdir: əsas yarış artıq varsa, YENİDƏN yaratmır — yalnız 5 məsələnin
 * mətnini bu sinifdəki ƏN YENİ (spoiler-sız) mətnlə sinxronlaşdırır; adminin
 * ƏL İLƏ dəyişdiyi başqa sahələrə (başlıq, vaxt, bal və s.) TOXUNMUR.
 */
@Component
@Order(10)
public class SampleContestSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleContestSeeder.class);

    // Əsas yarışın başlığı — idempotentlik yoxlaması da elə bununla aparılır.
    static final String MAIN_TITLE = "Yarış — Dövrlər və şərt";
    // Əvvəlki deploy-ların yaratdığı nümunə yarışın başlığı (bir dəfəlik çevirmə üçün).
    static final String LEGACY_SAMPLE_TITLE = "Nümunə yarış — Dövrlər və şərt";

    private static final String DESCRIPTION =
        "5 hekayəli məsələ, 1 saat 30 dəqiqə. Hər məsələ 100 bal: bütün testləri (gizlilər də daxil) "
            + "keçən həll balı qazanır. Bərabər balda kim tez çatıbsa, o öndədir.";

    // Azercell Cup kimi 09:30-da başlayır (Bakı vaxtı, UTC+4). Müddət 1 saat 30 dəqiqədir, 3 saat yox:
    // 5 məsələ dövr/şərt mövzusunda başlanğıc səviyyədir (cəm, say, müqayisə, cüt say, maksimum),
    // hər birinə oxuma + yazma + sınaq ilə ~10–20 dəq (cəmi ~60–75 dəq) + kompilyasiya səhvləri və
    // təkrar göndəriş üçün ehtiyat. 3 saat bu səviyyə üçün çox uzundur. Nəticə: 09:30–11:00.
    static final Instant SCHEDULED_START =
        ZonedDateTime.of(2026, 12, 5, 9, 30, 0, 0, ZoneId.of("Asia/Baku")).toInstant();
    static final Instant SCHEDULED_END = SCHEDULED_START.plus(90, ChronoUnit.MINUTES);

    private static final String TEA_STATEMENT =
        "Rəşad yeni açdığı çay dükanında işləyir. Gün ərzində dükana N nəfər müştəri gəlir və "
            + "hər bir müştəri bir neçə stəkan çay sifariş edir.\n\n"
            + "Sənin tapşırığın — gün ərzində sifariş olunan bütün stəkanların ümumi sayını "
            + "hesablamaqdır.";

    private static final String BUS_STATEMENT =
        "Şəhər avtobusunda N sərnişin gedir. Sürücü sərnişinlərin yaşını bir-bir elan edir və "
            + "bilmək istəyir ki, onların arasında neçəsi 18 yaşından kiçikdir (yəni şagirddir).\n\n"
            + "Sənin tapşırığın — yaşı 18-dən kiçik olan sərnişinlərin sayını tapmaqdır.";

    private static final String FRUIT_STATEMENT =
        "Bazarda iki meyvə satıcısı var. Birinci satıcının səbətində A ədəd alma, ikinci "
            + "satıcının səbətində isə B ədəd alma var.\n\n"
            + "Hansı satıcının səbətində daha çox alma olduğunu müəyyən et. Əgər iki səbətdə "
            + "bərabər sayda alma varsa, bunu da bildir.";

    private static final String BOXES_STATEMENT =
        "Zavoda N qutu paylanıb, hər qutunun üzərində bir nömrə yazılıb. Anbar müdiri bilmək "
            + "istəyir ki, bu qutulardan neçəsinin nömrəsi cütdür (2-yə qalıqsız bölünür).\n\n"
            + "Sənin tapşırığın — nömrəsi cüt olan qutuların sayını tapmaqdır.";

    private static final String BUILDINGS_STATEMENT =
        "Şəhərdə N bina tikilib və hər binanın hündürlüyü (metrlə) məlumdur. Memarlar bilmək "
            + "istəyir ki, bu binalardan ən hündür olanının hündürlüyü neçə metrdir.\n\n"
            + "Sənin tapşırığın — ən hündür binanın hündürlüyünü tapmaqdır.";

    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final ContestTestCaseRepository contestTestCaseRepository;
    private final ContestParticipantRepository contestParticipantRepository;
    private final ContestSubmissionRepository contestSubmissionRepository;
    private final UserRepository userRepository;
    private final TransactionTemplate transactionTemplate;

    public SampleContestSeeder(
        ContestRepository contestRepository,
        ContestProblemRepository contestProblemRepository,
        ContestTestCaseRepository contestTestCaseRepository,
        ContestParticipantRepository contestParticipantRepository,
        ContestSubmissionRepository contestSubmissionRepository,
        UserRepository userRepository,
        PlatformTransactionManager transactionManager
    ) {
        this.contestRepository = contestRepository;
        this.contestProblemRepository = contestProblemRepository;
        this.contestTestCaseRepository = contestTestCaseRepository;
        this.contestParticipantRepository = contestParticipantRepository;
        this.contestSubmissionRepository = contestSubmissionRepository;
        this.userRepository = userRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public void run(String... args) {
        transactionTemplate.executeWithoutResult(status -> {
            Contest legacy = findByTitle(LEGACY_SAMPLE_TITLE);
            if (legacy != null && !contestRepository.existsByTitle(MAIN_TITLE)) {
                promoteLegacySample(legacy);
            }
        });

        if (contestRepository.existsByTitle(MAIN_TITLE)) {
            fixLegacyStatements();
            return;
        }

        transactionTemplate.executeWithoutResult(status -> {
            Contest contest = new Contest();
            applyMainSettings(contest);
            contest = contestRepository.save(contest);

            List<ProblemSeed> problemSeeds = buildProblemSeeds(contest);
            for (ProblemSeed seed : problemSeeds) {
                ContestProblem savedProblem = contestProblemRepository.save(seed.problem);
                for (ContestTestCase testCase : seed.testCases) {
                    testCase.setContestProblem(savedProblem);
                    contestTestCaseRepository.save(testCase);
                }
            }

            log.info("Seeded contest '{}' with {} problems", MAIN_TITLE, problemSeeds.size());
        });
    }

    // Başlıq, təsvir, görünürlük, sahib (admin) və vaxt — həm yeni yaradılanda, həm köhnə nümunədən çevriləndə.
    private void applyMainSettings(Contest contest) {
        contest.setTitle(MAIN_TITLE);
        contest.setDescription(DESCRIPTION);
        contest.setAdminOnly(false);
        contest.setCreatedBy(userRepository.findAllByRole(Role.ADMIN).stream().findFirst().orElse(null));
        if (Instant.now().isBefore(SCHEDULED_END)) {
            contest.setStartTime(SCHEDULED_START);
            contest.setEndTime(SCHEDULED_END);
        } else {
            // Planlaşdırılmış gün artıq keçibsə (məs. yeni quraşdırma) — dərhal başlayan uzun yarış.
            Instant start = Instant.now();
            contest.setStartTime(start);
            contest.setEndTime(start.plus(90, ChronoUnit.DAYS));
        }
    }

    // Köhnə nümunə yarışı əsas yarışa çevirir və nümunə dövründəki qoşulma/göndərişləri silir.
    private void promoteLegacySample(Contest contest) {
        List<ContestSubmission> submissions = contestSubmissionRepository.findByContestOrderBySubmittedAtAsc(contest);
        List<ContestParticipant> participants = contestParticipantRepository.findByContest(contest);
        contestSubmissionRepository.deleteAll(submissions);
        contestParticipantRepository.deleteAll(participants);
        applyMainSettings(contest);
        contestRepository.save(contest);
        log.info("Promoted sample contest to '{}' ({} – {}); removed {} submission(s) and {} participant(s) from the sample period",
            MAIN_TITLE, contest.getStartTime(), contest.getEndTime(), submissions.size(), participants.size());
    }

    private Contest findByTitle(String title) {
        return contestRepository.findAll().stream()
            .filter(c -> title.equals(c.getTitle()))
            .findFirst()
            .orElse(null);
    }

    // Əsas yarışın məsələ mətnlərini bu sinifdəki ƏN YENİ (spoiler-sız) mətnlə
    // sinxronlaşdırır. Yalnız statement sahəsinə toxunur.
    private void fixLegacyStatements() {
        Map<String, String> correctedByTitle = Map.of(
            "Çay dükanı", TEA_STATEMENT,
            "Avtobusdakı şagirdlər", BUS_STATEMENT,
            "Meyvə bazarında müqayisə", FRUIT_STATEMENT,
            "Zavodun qutuları", BOXES_STATEMENT,
            "Şəhərin ən hündür binası", BUILDINGS_STATEMENT
        );

        transactionTemplate.executeWithoutResult(status -> {
            Contest contest = findByTitle(MAIN_TITLE);
            if (contest == null) {
                return;
            }
            List<ContestProblem> problems = contestProblemRepository.findByContestOrderByOrderIndexAsc(contest);
            int updated = 0;
            for (ContestProblem problem : problems) {
                String corrected = correctedByTitle.get(problem.getTitle());
                if (corrected != null && !corrected.equals(problem.getStatement())) {
                    problem.setStatement(corrected);
                    contestProblemRepository.save(problem);
                    updated++;
                }
            }
            if (updated > 0) {
                log.info("Fixed {} legacy contest problem statement(s)", updated);
            }
        });
    }

    // Bir ContestProblem-i onun (hələ DB-yə yazılmamış) ContestTestCase
    // siyahısı ilə birgə daşıyan müvəqqəti cüt — entity-ni özünü seeder-ə
    // xas bir "gözləyən test halları" sahəsi ilə çirkləndirməmək üçün.
    private record ProblemSeed(ContestProblem problem, List<ContestTestCase> testCases) {
    }

    private static List<ProblemSeed> buildProblemSeeds(Contest contest) {
        return List.of(
            problemSeed(
                contest, 0, "Çay dükanı", TEA_STATEMENT,
                "Birinci sətirdə müştərilərin sayı N (1 ≤ N ≤ 1000) verilir. İkinci sətirdə N ədəd "
                    + "tam ədəd — hər müştərinin sifariş etdiyi stəkan sayı verilir.",
                "Bütün müştərilərin sifariş etdiyi stəkanların ümumi sayını çap et.",
                tc("4\n2 1 3 2", "8", false),
                tc("5\n1 1 1 1 1", "5", true),
                tc("6\n4 2 5 1 3 6", "21", true)
            ),
            problemSeed(
                contest, 1, "Avtobusdakı şagirdlər", BUS_STATEMENT,
                "Birinci sətirdə sərnişinlərin sayı N (1 ≤ N ≤ 1000) verilir. İkinci sətirdə N ədəd "
                    + "tam ədəd — hər sərnişinin yaşı verilir.",
                "Yaşı 18-dən kiçik olan sərnişinlərin sayını çap et.",
                tc("5\n20 15 30 12 17", "3", false),
                tc("4\n25 30 40 50", "0", true),
                tc("6\n10 11 12 13 14 15", "6", true)
            ),
            problemSeed(
                contest, 2, "Meyvə bazarında müqayisə", FRUIT_STATEMENT,
                "Bir sətirdə ara boşluğu ilə ayrılmış iki tam ədəd A və B (0 ≤ A, B ≤ 10000) verilir.",
                "A böyükdürsə \"Birinci\", B böyükdürsə \"Ikinci\", bərabərdirsə \"Beraber\" sözünü çap et.",
                tc("5 3", "Birinci", false),
                tc("2 7", "Ikinci", true),
                tc("4 4", "Beraber", true)
            ),
            problemSeed(
                contest, 3, "Zavodun qutuları", BOXES_STATEMENT,
                "Birinci sətirdə qutuların sayı N (1 ≤ N ≤ 1000) verilir. İkinci sətirdə N ədəd tam "
                    + "ədəd — hər qutunun nömrəsi verilir.",
                "Nömrəsi cüt olan qutuların sayını çap et.",
                tc("5\n2 3 4 5 6", "3", false),
                tc("4\n1 3 5 7", "0", true),
                tc("6\n10 11 12 13 14 15", "3", true)
            ),
            problemSeed(
                contest, 4, "Şəhərin ən hündür binası", BUILDINGS_STATEMENT,
                "Birinci sətirdə binaların sayı N (1 ≤ N ≤ 1000) verilir. İkinci sətirdə N ədəd tam "
                    + "ədəd — hər binanın hündürlüyü verilir.",
                "Ən hündür binanın hündürlüyünü çap et.",
                tc("5\n12 45 30 8 50", "50", false),
                tc("3\n5 5 5", "5", true),
                tc("6\n100 20 99 150 149 1", "150", true)
            )
        );
    }

    private static ProblemSeed problemSeed(
        Contest contest, int orderIndex, String title, String statement,
        String inputSpec, String outputSpec, ContestTestCase... testCases
    ) {
        ContestProblem p = new ContestProblem();
        p.setContest(contest);
        p.setOrderIndex(orderIndex);
        p.setTitle(title);
        p.setStatement(statement);
        p.setInputSpec(inputSpec);
        p.setOutputSpec(outputSpec);
        p.setPoints(100);
        for (int i = 0; i < testCases.length; i++) {
            testCases[i].setOrderIndex(i);
        }
        return new ProblemSeed(p, List.of(testCases));
    }

    private static ContestTestCase tc(String input, String expectedOutput, boolean hidden) {
        ContestTestCase t = new ContestTestCase();
        t.setInput(input);
        t.setExpectedOutput(expectedOutput);
        t.setHidden(hidden);
        return t;
    }
}
