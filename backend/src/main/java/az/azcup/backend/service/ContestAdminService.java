package az.azcup.backend.service;

import az.azcup.backend.repository.ContestSubmissionRepository;
import az.azcup.backend.repository.ContestParticipantRepository;
import az.azcup.backend.exception.ConflictException;
import az.azcup.backend.dto.contest.ContestDto;
import az.azcup.backend.dto.contest.ContestManageDetailDto;
import az.azcup.backend.dto.contest.ContestProblemAdminDto;
import az.azcup.backend.dto.contest.ContestProblemUpsertRequest;
import az.azcup.backend.dto.contest.ContestTestCaseDto;
import az.azcup.backend.dto.contest.ContestTestCaseUpsertRequest;
import az.azcup.backend.dto.contest.ContestUpsertRequest;
import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestProblem;
import az.azcup.backend.entity.ContestTestCase;
import az.azcup.backend.entity.Role;
import az.azcup.backend.entity.User;
import az.azcup.backend.exception.ForbiddenException;
import az.azcup.backend.exception.NotFoundException;
import az.azcup.backend.repository.ContestProblemRepository;
import az.azcup.backend.repository.ContestRepository;
import az.azcup.backend.repository.ContestTestCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// Yarış idarəetmə panelinin (Müəllim + Admin) bütün biznes-məntiqi. Sahiblik: admin bütün yarışları,
// müəllim yalnız ÖZ yaratdığı yarışları idarə edir (bax: requireManage); sahibi qeyd olunmamış köhnə
// yarışlar əvvəlki kimi bütün müəllimlərə açıqdır. Məzmun: yarış/məsələ/test halı CRUD-u. AdminService-in
// Topic/Problem CRUD-u ilə eyni struktura görə qurulub (bax: createTopic
// və s.) — sadə "tap, sahələri təyin et, saxla" prinsipi.
@Service
public class ContestAdminService {

    // Yarışların CRUD əməliyyatları üçün.
    private final ContestRepository contestRepository;
    // Yarış məsələlərinin CRUD əməliyyatları üçün.
    private final ContestProblemRepository contestProblemRepository;
    // Test hallarının CRUD əməliyyatları üçün.
    private final ContestTestCaseRepository contestTestCaseRepository;
    // Silmədən əvvəl yarışda nəticə olub-olmadığını yoxlamaq üçün.
    private final ContestParticipantRepository contestParticipantRepository;
    private final ContestSubmissionRepository contestSubmissionRepository;

    // Spring tərəfindən inject olunan asılılıqları sahələrə təyin edir.
    public ContestAdminService(
        ContestRepository contestRepository,
        ContestProblemRepository contestProblemRepository,
        ContestTestCaseRepository contestTestCaseRepository,
        ContestParticipantRepository contestParticipantRepository,
        ContestSubmissionRepository contestSubmissionRepository
    ) {
        this.contestRepository = contestRepository;
        this.contestProblemRepository = contestProblemRepository;
        this.contestTestCaseRepository = contestTestCaseRepository;
        this.contestParticipantRepository = contestParticipantRepository;
        this.contestSubmissionRepository = contestSubmissionRepository;
    }

    // İdarəetmə panelində göstərmək üçün sorğu edənin idarə edə bildiyi yarışların siyahısı (status
    // fərq etmir — UPCOMING/ACTIVE/ENDED, hamısı görünür).
    @Transactional(readOnly = true)
    public List<ContestDto> listForManagement(User requester) {
        List<Contest> contests = contestRepository.findAllByOrderByStartTimeDesc();
        List<ContestDto> result = new ArrayList<>();
        for (Contest c : contests) {
            // Müəllim başqasının yarışını siyahıda da görmür (idarə edə bilmədiyi üçün).
            if (!canManage(c, requester)) {
                continue;
            }
            long problemCount = contestProblemRepository.countByContest(c);
            result.add(new ContestDto(
                c.getId(), c.getTitle(), c.getDescription(), c.getStartTime(), c.getEndTime(),
                ContestService.computeStatus(c), (int) problemCount
            ));
        }
        return result;
    }

    // Yeni yarış yaradır.
    @Transactional
    public ContestManageDetailDto createContest(ContestUpsertRequest req, User requester) {
        Contest contest = new Contest();
        contest.setCreatedBy(requester);
        applyUpsert(contest, req);
        contestRepository.save(contest);
        return toManageDetailDto(contest);
    }

    // Mövcud yarışın başlıq/təsvir/vaxtlarını yeniləyir.
    @Transactional
    public ContestManageDetailDto updateContest(Long contestId, ContestUpsertRequest req, User requester) {
        Contest contest = getContestEntity(contestId, requester);
        applyUpsert(contest, req);
        contestRepository.save(contest);
        return toManageDetailDto(contest);
    }

    // Yarışı məsələləri və test halları ilə birlikdə silir. Şagird qoşulubsa və ya kod göndəribsə SİLİNMİR (409 və aydın
    // səbəb): nəticələr geri qaytarılmaz itməsin. FK-larda ON DELETE CASCADE yoxdur, ona görə sətirlər əl ilə silinir.
    @Transactional
    public void deleteContest(Long contestId, User requester) {
        Contest contest = getContestEntity(contestId, requester);
        long participants = contestParticipantRepository.countByContest(contest);
        long submissions = contestSubmissionRepository.countByContest(contest);
        if (participants > 0 || submissions > 0) {
            throw new ConflictException("Bu yarış silinə bilməz: " + participants + " şagird qoşulub, "
                + submissions + " kod göndərilib. Silinsə nəticələr itərdi.");
        }
        for (ContestProblem problem : contestProblemRepository.findByContestOrderByOrderIndexAsc(contest)) {
            deleteProblemWithTests(problem);
        }
        contestRepository.delete(contest);
    }

    // İdarəetmə panelində bir yarışın tam detalları — BÜTÜN test halları
    // (gizli daxil) ilə birlikdə.
    @Transactional(readOnly = true)
    public ContestManageDetailDto getManageDetail(Long contestId, User requester) {
        Contest contest = getContestEntity(contestId, requester);
        return toManageDetailDto(contest);
    }

    // Yarışa yeni məsələ əlavə edir.
    @Transactional
    public ContestProblemAdminDto addProblem(Long contestId, ContestProblemUpsertRequest req, User requester) {
        Contest contest = getContestEntity(contestId, requester);
        ContestProblem problem = new ContestProblem();
        problem.setContest(contest);
        applyProblemUpsert(problem, req);
        contestProblemRepository.save(problem);
        return toProblemAdminDto(problem);
    }

    // Mövcud yarış məsələsini yeniləyir.
    @Transactional
    public ContestProblemAdminDto updateProblem(Long contestId, Long problemId, ContestProblemUpsertRequest req, User requester) {
        ContestProblem problem = getProblemEntity(contestId, problemId, requester);
        applyProblemUpsert(problem, req);
        contestProblemRepository.save(problem);
        return toProblemAdminDto(problem);
    }

    // Bir yarış məsələsini test halları ilə birlikdə silir. Məsələyə kod göndərilibsə silinmir (409): şagirdlərin balı itərdi.
    @Transactional
    public void deleteProblem(Long contestId, Long problemId, User requester) {
        ContestProblem problem = getProblemEntity(contestId, problemId, requester);
        long submissions = contestSubmissionRepository.countByContestProblem(problem);
        if (submissions > 0) {
            throw new ConflictException("Bu məsələ silinə bilməz: şagirdlər ona " + submissions
                + " kod göndərib. Silinsə nəticələr itərdi.");
        }
        deleteProblemWithTests(problem);
    }

    private void deleteProblemWithTests(ContestProblem problem) {
        contestTestCaseRepository.deleteAll(contestTestCaseRepository.findByContestProblemOrderByOrderIndexAsc(problem));
        contestProblemRepository.delete(problem);
    }

    // Bir məsələyə yeni test halı əlavə edir.
    @Transactional
    public ContestTestCaseDto addTestCase(Long contestId, Long problemId, ContestTestCaseUpsertRequest req, User requester) {
        ContestProblem problem = getProblemEntity(contestId, problemId, requester);
        ContestTestCase testCase = new ContestTestCase();
        testCase.setContestProblem(problem);
        applyTestCaseUpsert(testCase, req);
        contestTestCaseRepository.save(testCase);
        return toTestCaseDto(testCase);
    }

    // Mövcud test halını yeniləyir.
    @Transactional
    public ContestTestCaseDto updateTestCase(Long contestId, Long problemId, Long testCaseId, ContestTestCaseUpsertRequest req, User requester) {
        ContestProblem problem = getProblemEntity(contestId, problemId, requester);
        ContestTestCase testCase = contestTestCaseRepository.findById(testCaseId)
            .filter(tc -> tc.getContestProblem().getId().equals(problem.getId()))
            .orElseThrow(() -> new NotFoundException("Test halı tapılmadı: " + testCaseId));
        applyTestCaseUpsert(testCase, req);
        contestTestCaseRepository.save(testCase);
        return toTestCaseDto(testCase);
    }

    // Bir test halını silir.
    @Transactional
    public void deleteTestCase(Long contestId, Long problemId, Long testCaseId, User requester) {
        ContestProblem problem = getProblemEntity(contestId, problemId, requester);
        ContestTestCase testCase = contestTestCaseRepository.findById(testCaseId)
            .filter(tc -> tc.getContestProblem().getId().equals(problem.getId()))
            .orElseThrow(() -> new NotFoundException("Test halı tapılmadı: " + testCaseId));
        contestTestCaseRepository.delete(testCase);
    }

    // ID ilə xam Contest entity-sini tapır (tapılmazsa 404) və sorğu edənin onu idarə edə bildiyini yoxlayır (əks halda 403).
    private Contest getContestEntity(Long contestId, User requester) {
        Contest contest = contestRepository.findById(contestId)
            .orElseThrow(() -> new NotFoundException("Yarış tapılmadı: " + contestId));
        requireManage(contest, requester);
        return contest;
    }

    // Admin hər yarışı idarə edir; müəllim öz yaratdığını və sahibi qeyd olunmamış (bu qayda əlavə olunmazdan əvvəl yaradılmış) yarışı.
    // Yalnız-admin yarış (məs. nümunə yarış) müəllimə nə siyahıda görünür, nə də idarə olunur.
    private static boolean canManage(Contest contest, User requester) {
        if (requester.getRole() == Role.ADMIN) {
            return true;
        }
        if (contest.isAdminOnly()) {
            return false;
        }
        return contest.getCreatedBy() == null
            || contest.getCreatedBy().getId().equals(requester.getId());
    }

    private static void requireManage(Contest contest, User requester) {
        if (!canManage(contest, requester)) {
            throw new ForbiddenException("Bu yarış sizə aid deyil");
        }
    }

    // ID ilə xam ContestProblem entity-sini tapır, HƏM DƏ onun DOĞRUDAN
    // bu yarışa aid olduğunu yoxlayır — əks halda başqa yarışın məsələ
    // ID-sini bu yarışın URL-inə yazaraq yanlış qovluqda redaktə etmək
    // mümkün olardı.
    private ContestProblem getProblemEntity(Long contestId, Long problemId, User requester) {
        ContestProblem problem = contestProblemRepository.findById(problemId)
            .orElseThrow(() -> new NotFoundException("Yarış məsələsi tapılmadı: " + problemId));
        if (!problem.getContest().getId().equals(contestId)) {
            throw new NotFoundException("Yarış məsələsi tapılmadı: " + problemId);
        }
        requireManage(problem.getContest(), requester);
        return problem;
    }

    // ContestUpsertRequest-dəki sahələri Contest entity-sinə köçürür.
    private void applyUpsert(Contest contest, ContestUpsertRequest req) {
        contest.setTitle(req.getTitle());
        contest.setDescription(req.getDescription());
        contest.setStartTime(req.getStartTime());
        contest.setEndTime(req.getEndTime());
    }

    // ContestProblemUpsertRequest-dəki sahələri ContestProblem entity-sinə köçürür.
    private void applyProblemUpsert(ContestProblem problem, ContestProblemUpsertRequest req) {
        problem.setOrderIndex(req.getOrderIndex());
        problem.setTitle(req.getTitle());
        problem.setStatement(req.getStatement());
        problem.setInputSpec(req.getInputSpec());
        problem.setOutputSpec(req.getOutputSpec());
        problem.setPoints(req.getPoints());
    }

    // ContestTestCaseUpsertRequest-dəki sahələri ContestTestCase entity-sinə köçürür.
    private void applyTestCaseUpsert(ContestTestCase testCase, ContestTestCaseUpsertRequest req) {
        testCase.setOrderIndex(req.getOrderIndex());
        // input boş göndərilə bilər (bəzi məsələlərdə giriş yoxdur) — null-u boş sətirə çeviririk.
        if (req.getInput() != null) {
            testCase.setInput(req.getInput());
        } else {
            testCase.setInput("");
        }
        testCase.setExpectedOutput(req.getExpectedOutput());
        testCase.setHidden(req.getHidden());
    }

    // Contest entity-sini (bütün məsələləri, hər məsələnin bütün test
    // halları ilə birlikdə) ContestManageDetailDto-ya çevirir.
    private ContestManageDetailDto toManageDetailDto(Contest contest) {
        List<ContestProblemAdminDto> problems = new ArrayList<>();
        for (ContestProblem cp : contestProblemRepository.findByContestOrderByOrderIndexAsc(contest)) {
            problems.add(toProblemAdminDto(cp));
        }
        return new ContestManageDetailDto(
            contest.getId(), contest.getTitle(), contest.getDescription(),
            contest.getStartTime(), contest.getEndTime(), ContestService.computeStatus(contest), problems
        );
    }

    // ContestProblem entity-sini, BÜTÜN test halları ilə birlikdə,
    // ContestProblemAdminDto-ya çevirir.
    private ContestProblemAdminDto toProblemAdminDto(ContestProblem problem) {
        List<ContestTestCaseDto> testCases = new ArrayList<>();
        for (ContestTestCase tc : contestTestCaseRepository.findByContestProblemOrderByOrderIndexAsc(problem)) {
            testCases.add(toTestCaseDto(tc));
        }
        return new ContestProblemAdminDto(
            problem.getId(), problem.getOrderIndex(), problem.getTitle(), problem.getStatement(),
            problem.getInputSpec(), problem.getOutputSpec(), problem.getPoints(), testCases
        );
    }

    // ContestTestCase entity-sini ContestTestCaseDto-ya çevirir.
    private ContestTestCaseDto toTestCaseDto(ContestTestCase testCase) {
        return new ContestTestCaseDto(
            testCase.getId(), testCase.getOrderIndex(), testCase.getInput(), testCase.getExpectedOutput(), testCase.isHidden()
        );
    }
}
