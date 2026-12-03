package az.azcup.backend.seed;

import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestProblem;
import az.azcup.backend.entity.ContestTestCase;
import az.azcup.backend.repository.ContestProblemRepository;
import az.azcup.backend.repository.ContestRepository;
import az.azcup.backend.repository.ContestTestCaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * Tətbiq ilk dəfə (bu dəyişiklik deploy olunandan sonra) işə düşəndə, dövr
 * (for/while) və şərt (if/else) mövzularını hekayə formasında təqdim edən
 * HAZIR BİR NÜMUNƏ YARIŞ yaradır — 5 məsələ, hər birinin nümunə+gizli test
 * halları ilə birlikdə. Müəllim admin panelində bu yarışı dərhal "Canlı"
 * (ACTIVE) vəziyyətdə görür — başlama vaxtı seeder işə düşən anın özüdür,
 * bitmə vaxtı isə 90 gün sonrayadır — ona görə vaxt sahələrinə TOXUNMADAN da
 * yarış artıq başlamış olur. İstəsə, müəllim bütün sahələri (vaxt daxil)
 * sonradan admin paneldən sərbəst redaktə edə bilər — bax: ContestAdminService.
 *
 * ƏN VACİB: məsələ mətnləri şagirdə HANSI qurluşu (dövr/şərt) istifadə
 * etməli olduğunu demir — bu, şagirdin özünün tapmalı olduğu şeydir, ona görə
 * "dövr ilə oxu", "for/while istifadə et", "şərt (if) yoxla" kimi ifadələr
 * BİLƏRƏKDƏN mətndə YOXDUR, yalnız hekayə və tapşırığın NƏ olduğu izah olunur.
 *
 * Yarış adminOnly=true ilə yaradılır: onu YALNIZ admin görür və idarə edir —
 * şagird/müəllim siyahısında görünmür, birbaşa ID ilə açmağa çalışsa 404/403
 * alır (bax: ContestService.isVisibleTo, ContestAdminService.canManage).
 * createdBy null saxlanılır — konkret bir hesaba bağlı deyil.
 *
 * İdempotentdir: eyni başlıqlı yarış artıq varsa, YENİDƏN yaratmır — amma hər
 * boot-da fixLegacyStatements() ilə onun 5 məsələsinin mətnini (başlığına görə
 * uyğunlaşdıraraq) bu sinifdəki ƏN YENİ mətnlə sinxronlaşdırır. Bu, artıq
 * canlıda yaradılmış nümunə yarışın mətni (məs. bu düzəlişdən əvvəlki
 * "spoiler" versiyası) sonrakı deploy-larda köhnəlmiş qalmasının qarşısını
 * alır — admin/müəllimin ƏL İLƏ dəyişdiyi sahələrə (başlıq, vaxt, balı və s.)
 * TOXUNMUR, yalnız statement sahəsini bu sinifdəki mətnlə YENİLƏYİR.
 */
@Component
@Order(10)
public class SampleContestSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleContestSeeder.class);

    // Nümunə yarışın başlığı — idempotentlik yoxlaması da elə bununla aparılır.
    private static final String SAMPLE_TITLE = "Nümunə yarış — Dövrlər və şərt";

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
    private final TransactionTemplate transactionTemplate;

    public SampleContestSeeder(
        ContestRepository contestRepository,
        ContestProblemRepository contestProblemRepository,
        ContestTestCaseRepository contestTestCaseRepository,
        PlatformTransactionManager transactionManager
    ) {
        this.contestRepository = contestRepository;
        this.contestProblemRepository = contestProblemRepository;
        this.contestTestCaseRepository = contestTestCaseRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Override
    public void run(String... args) {
        if (contestRepository.existsByTitle(SAMPLE_TITLE)) {
            fixLegacyStatements();
            return;
        }

        transactionTemplate.executeWithoutResult(status -> {
            Contest contest = new Contest();
            contest.setTitle(SAMPLE_TITLE);
            contest.setDescription(
                "Dövr (for/while) və şərt (if/else) mövzularını hekayə şəklində tətbiq edən 5 hazır "
                    + "sual — başlama/bitmə vaxtını admin paneldən istədiyiniz kimi dəyişə bilərsiniz."
            );
            // Nümunə yarış yalnız adminə görünür (şagird və müəllim siyahısında yoxdur).
            contest.setAdminOnly(true);
            Instant start = Instant.now();
            contest.setStartTime(start);
            contest.setEndTime(start.plus(90, ChronoUnit.DAYS));
            contest = contestRepository.save(contest);

            List<ProblemSeed> problemSeeds = buildProblemSeeds(contest);
            for (ProblemSeed seed : problemSeeds) {
                ContestProblem savedProblem = contestProblemRepository.save(seed.problem);
                for (ContestTestCase testCase : seed.testCases) {
                    testCase.setContestProblem(savedProblem);
                    contestTestCaseRepository.save(testCase);
                }
            }

            log.info("Seeded sample contest '{}' with {} problems", SAMPLE_TITLE, problemSeeds.size());
        });
    }

    // Artıq yaradılmış nümunə yarışın məsələ mətnlərini bu sinifdəki ƏN YENİ
    // (spoiler-sız) mətnlə sinxronlaşdırır — bax: sinif-üstü şərh. Yalnız
    // statement sahəsinə toxunur, başqa heç nəyə (başlıq, vaxt, bal və s.).
    private void fixLegacyStatements() {
        Map<String, String> correctedByTitle = Map.of(
            "Çay dükanı", TEA_STATEMENT,
            "Avtobusdakı şagirdlər", BUS_STATEMENT,
            "Meyvə bazarında müqayisə", FRUIT_STATEMENT,
            "Zavodun qutuları", BOXES_STATEMENT,
            "Şəhərin ən hündür binası", BUILDINGS_STATEMENT
        );

        transactionTemplate.executeWithoutResult(status -> {
            Contest contest = contestRepository.findAll().stream()
                .filter(c -> SAMPLE_TITLE.equals(c.getTitle()))
                .findFirst()
                .orElse(null);
            if (contest == null) {
                return;
            }
            // Bu qaydadan əvvəl yaradılmış nümunə yarış hamıya görünürdü: adminOnly hələ təyin olunmayıbsa (null)
            // gizlədirik. Admin sonradan bunu açıq şəkildə false etsə, ona toxunulmur.
            if (contest.getAdminOnly() == null) {
                contest.setAdminOnly(true);
                contestRepository.save(contest);
                log.info("Sample contest '{}' is now visible to admins only", SAMPLE_TITLE);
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
                log.info("Fixed {} legacy sample-contest problem statement(s)", updated);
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
