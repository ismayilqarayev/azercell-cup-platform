package az.azcup.backend.contest;

import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.Role;
import az.azcup.backend.entity.User;
import az.azcup.backend.repository.ContestRepository;
import az.azcup.backend.repository.UserRepository;
import az.azcup.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Yarış (Contest) modulunun UCDAN-SONA inteqrasiya testi — AuthIntegrationTest-in
// eyni MockMvc+H2 üsulu ilə: real HTTP sorğuları simulyasiya olunur, real
// Spring konteksti və (test profili altında) real g++ kompilyatoru istifadə
// olunur (yalnız verilənlər bazası H2-dir). TEACHER/STUDENT istifadəçiləri
// açıq qeydiyyat axını (bu, TEACHER üçün admin təsdiqi tələb edir) əvəzinə
// birbaşa UserRepository ilə yaradılır — test məqsədilə daha sadə və sürətlidir.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContestIntegrationTest {

    // HTTP sorğularını real serverə ehtiyac olmadan simulyasiya etmək üçün.
    @Autowired
    private MockMvc mockMvc;

    // Test gövdələrini JSON-a çevirmək və JSON cavabları oxumaq üçün.
    @Autowired
    private ObjectMapper objectMapper;

    // Test istifadəçilərini birbaşa bazaya yazmaq üçün (register/approve
    // axınını keçmədən).
    @Autowired
    private UserRepository userRepository;

    // Test istifadəçilərinin parolunu hash-ləmək üçün (əslində bu testlərdə
    // parolla giriş edilmir, JWT birbaşa yaradılır — amma User.passwordHash
    // NOT NULL olduğu üçün formal bir dəyər lazımdır).
    @Autowired
    private PasswordEncoder passwordEncoder;

    // Test istifadəçiləri üçün birbaşa (login axınını keçmədən) JWT yaratmaq üçün.
    @Autowired
    private JwtService jwtService;

    // Sahibi qeyd olunmamış (köhnə) yarışı birbaşa bazaya yazmaq üçün.
    @Autowired
    private ContestRepository contestRepository;

    // Real yoxlayıcı, sadəcə çağırışları izlənilir: yoxlama anında tranzaksiya açıq idimi (bax: recordTransactionState).
    @org.springframework.test.context.bean.override.mockito.MockitoSpyBean
    private az.azcup.backend.judge.JudgeService judgeService;

    private volatile boolean judgedInTransaction;

    @org.junit.jupiter.api.BeforeEach
    void recordTransactionState() {
        judgedInTransaction = false;
        org.mockito.Mockito.doAnswer(call -> {
            if (org.springframework.transaction.support.TransactionSynchronizationManager.isActualTransactionActive()) {
                judgedInTransaction = true;
            }
            return call.callRealMethod();
        }).when(judgeService).judgeMultiple(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    // Verilmiş rolla, TƏSADÜFİ email-li, təsdiqlənmiş+aktiv bir istifadəçi
    // yaradıb bazaya yazır və onun üçün "Bearer <token>" header dəyərini qaytarır.
    private String createUserAndGetAuthHeader(Role role) {
        User user = new User();
        user.setFullName(role.name() + " Test");
        user.setEmail(role.name().toLowerCase() + "-" + UUID.randomUUID() + "@example.com");
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setRole(role);
        user.setApproved(true);
        user.setActive(true);
        userRepository.save(user);
        return "Bearer " + jwtService.generateToken(user);
    }

    // TEACHER yarış+məsələ+test halı yaradır, STUDENT qoşulub düzgün/yanlış
    // kod göndərir, reytinq cədvəli düzgün balı göstərir — tam axının
    // "xoşbəxt yol" (happy path) ssenarisi.
    @Test
    void teacherCreatesContestAndStudentSolvesIt() throws Exception {
        String teacherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String studentAuth = createUserAndGetAuthHeader(Role.STUDENT);

        // ---- Addım 1: TEACHER yarış yaradır (indi başlayıb, 1 saatdan sonra bitir) ----
        Map<String, Object> contestBody = new HashMap<>();
        contestBody.put("title", "Sınaq Yarışı");
        contestBody.put("description", "İnteqrasiya testi üçün yarış");
        contestBody.put("startTime", Instant.now().minus(1, ChronoUnit.MINUTES).toString());
        contestBody.put("endTime", Instant.now().plus(1, ChronoUnit.HOURS).toString());

        String createContestResponse = mockMvc.perform(
                post("/api/teacher/contests")
                    .header("Authorization", teacherAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(contestBody))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andReturn().getResponse().getContentAsString();
        long contestId = objectMapper.readTree(createContestResponse).get("id").asLong();

        // ---- Addım 2: TEACHER məsələ əlavə edir (iki ədədin cəmi, 100 bal) ----
        Map<String, Object> problemBody = new HashMap<>();
        problemBody.put("orderIndex", 0);
        problemBody.put("title", "İki ədədin cəmi");
        problemBody.put("statement", "İki ədəd verilib, cəmini tapın.");
        problemBody.put("inputSpec", "İki tam ədəd");
        problemBody.put("outputSpec", "Cəmi");
        problemBody.put("points", 100);

        String addProblemResponse = mockMvc.perform(
                post("/api/teacher/contests/" + contestId + "/problems")
                    .header("Authorization", teacherAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(problemBody))
            )
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long problemId = objectMapper.readTree(addProblemResponse).get("id").asLong();

        // ---- Addım 3: TEACHER iki test halı əlavə edir (biri nümunə, biri gizli) ----
        addTestCase(teacherAuth, contestId, problemId, 0, "2 3", "5", false);
        addTestCase(teacherAuth, contestId, problemId, 1, "10 20", "30", true);

        // ---- Addım 4: STUDENT yarışın detallarına baxır — ACTIVE olduğu üçün məsələni görməlidir ----
        mockMvc.perform(get("/api/contests/" + contestId).header("Authorization", studentAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.joined").value(false))
            .andExpect(jsonPath("$.problems.length()").value(1))
            // Gizli test halının (10 20 -> 30) girişi/çıxışı STUDENT-ə göstərilən
            // cavabda GÖRÜNMƏMƏLİDİR — yalnız nümunə (sample) test halı var.
            .andExpect(jsonPath("$.problems[0].sampleTestCases.length()").value(1))
            .andExpect(jsonPath("$.problems[0].sampleTestCases[0].input").value("2 3"));

        // ---- Addım 5: qoşulmadan göndərmə cəhdi rədd edilməlidir ----
        mockMvc.perform(
                post("/api/contests/problems/" + problemId + "/submissions")
                    .header("Authorization", studentAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sourceCodeBody(CORRECT_SUM_SOLUTION)))
            )
            .andExpect(status().isBadRequest());

        // ---- Addım 6: STUDENT yarışa qoşulur ----
        mockMvc.perform(post("/api/contests/" + contestId + "/join").header("Authorization", studentAuth))
            .andExpect(status().isNoContent());

        // Təkrar qoşulma cəhdi 409 CONFLICT qaytarmalıdır.
        mockMvc.perform(post("/api/contests/" + contestId + "/join").header("Authorization", studentAuth))
            .andExpect(status().isConflict());

        // ---- Addım 7: YANLIŞ kodla göndərmə — WRONG_ANSWER, 0 bal ----
        mockMvc.perform(
                post("/api/contests/problems/" + problemId + "/submissions")
                    .header("Authorization", studentAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sourceCodeBody(WRONG_SUM_SOLUTION)))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("WRONG_ANSWER"))
            .andExpect(jsonPath("$.pointsAwarded").value(0))
            // Yanlış kod BİRİNCİ (nümunə) testdə uğursuz olmalıdır (0-cı sıra).
            .andExpect(jsonPath("$.firstFailedTestCaseOrder").value(0));

        // ---- Addım 8: DÜZGÜN kodla göndərmə — ACCEPTED, tam bal (100) ----
        String submitResponse = mockMvc.perform(
                post("/api/contests/problems/" + problemId + "/submissions")
                    .header("Authorization", studentAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sourceCodeBody(CORRECT_SUM_SOLUTION)))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACCEPTED"))
            .andExpect(jsonPath("$.passedTestCases").value(2))
            .andExpect(jsonPath("$.totalTestCases").value(2))
            .andExpect(jsonPath("$.pointsAwarded").value(100))
            .andReturn().getResponse().getContentAsString();
        assertThat(objectMapper.readTree(submitResponse).get("firstFailedTestCaseOrder").isNull()).isTrue();

        // ---- Addım 9: EYNİ düzgün kodu TƏKRAR göndərmək TƏKRAR bal VERMƏMƏLİDİR ----
        mockMvc.perform(
                post("/api/contests/problems/" + problemId + "/submissions")
                    .header("Authorization", studentAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sourceCodeBody(CORRECT_SUM_SOLUTION)))
            )
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACCEPTED"))
            .andExpect(jsonPath("$.pointsAwarded").value(0));

        // ---- Addım 10: reytinq cədvəlində 1 iştirakçı, 100 bal, 1-ci yer ----
        // (SecurityConfig-in "/api/** -> authenticated()" qaydası bu endpoint-i
        // də əhatə edir, ona görə giriş etmiş istənilən istifadəçi baxa bilər.)
        mockMvc.perform(get("/api/contests/" + contestId + "/leaderboard").header("Authorization", studentAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].rank").value(1))
            .andExpect(jsonPath("$[0].totalPoints").value(100))
            .andExpect(jsonPath("$[0].solvedCount").value(1));

        // ---- Addım 11: tarixçədə DÖRD cəhd olmalıdır (yanlış, düzgün, düzgün-təkrar) ----
        mockMvc.perform(get("/api/contests/problems/" + problemId + "/submissions").header("Authorization", studentAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3));
    }

    // Bitmiş (endTime keçmiş) bir yarışa kod göndərmə cəhdi, hətta düzgün
    // kod olsa belə, SERVER TƏRƏFİNDƏ rədd edilməlidir.
    @Test
    void submittingToEndedContestIsRejected() throws Exception {
        String teacherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String studentAuth = createUserAndGetAuthHeader(Role.STUDENT);

        Map<String, Object> contestBody = new HashMap<>();
        contestBody.put("title", "Bitmiş Yarış");
        contestBody.put("description", "Bitmiş yarışa göndərmə testi");
        contestBody.put("startTime", Instant.now().minus(2, ChronoUnit.HOURS).toString());
        contestBody.put("endTime", Instant.now().minus(1, ChronoUnit.HOURS).toString());

        String createContestResponse = mockMvc.perform(
                post("/api/teacher/contests")
                    .header("Authorization", teacherAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(contestBody))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ENDED"))
            .andReturn().getResponse().getContentAsString();
        long contestId = objectMapper.readTree(createContestResponse).get("id").asLong();

        Map<String, Object> problemBody = new HashMap<>();
        problemBody.put("orderIndex", 0);
        problemBody.put("title", "Sadə məsələ");
        problemBody.put("statement", "Cəm tap");
        problemBody.put("inputSpec", "İki ədəd");
        problemBody.put("outputSpec", "Cəm");
        problemBody.put("points", 50);
        String addProblemResponse = mockMvc.perform(
                post("/api/teacher/contests/" + contestId + "/problems")
                    .header("Authorization", teacherAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(problemBody))
            )
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long problemId = objectMapper.readTree(addProblemResponse).get("id").asLong();
        addTestCase(teacherAuth, contestId, problemId, 0, "1 1", "2", false);

        // Bitmiş yarışa qoşulmaq da mənasız olduğu üçün rədd edilir.
        mockMvc.perform(post("/api/contests/" + contestId + "/join").header("Authorization", studentAuth))
            .andExpect(status().isBadRequest());

        mockMvc.perform(
                post("/api/contests/problems/" + problemId + "/submissions")
                    .header("Authorization", studentAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sourceCodeBody(CORRECT_SUM_SOLUTION)))
            )
            .andExpect(status().isBadRequest());
    }

    // Doğru işləyən "iki ədədi oxu, cəmini çap et" C++ həlli.
    private static final String CORRECT_SUM_SOLUTION = """
        #include <bits/stdc++.h>
        using namespace std;
        int main(){ long long a,b; cin>>a>>b; cout<<a+b<<"\\n"; }
        """;

    // Yarışı yalnız onu yaradan müəllim və admin idarə edə bilər; sahibi qeyd olunmamış köhnə yarış isə əvvəlki kimi hər müəllimə açıqdır.
    @Test
    void onlyTheCreatorOrAdminManagesAContestAndLegacyContestsStayOpen() throws Exception {
        String ownerAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String otherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String adminAuth = createUserAndGetAuthHeader(Role.ADMIN);

        Map<String, Object> contestBody = new HashMap<>();
        contestBody.put("title", "Sahibli yarış");
        contestBody.put("description", "Sahiblik testi");
        contestBody.put("startTime", Instant.now().plus(1, ChronoUnit.HOURS).toString());
        contestBody.put("endTime", Instant.now().plus(2, ChronoUnit.HOURS).toString());
        String json = objectMapper.writeValueAsString(contestBody);
        long contestId = objectMapper.readTree(mockMvc.perform(post("/api/teacher/contests")
                .header("Authorization", ownerAuth).contentType(APPLICATION_JSON).content(json))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();

        Map<String, Object> problemBody = new HashMap<>();
        problemBody.put("orderIndex", 0);
        problemBody.put("title", "Məsələ");
        problemBody.put("statement", "Şərt");
        problemBody.put("inputSpec", "Giriş");
        problemBody.put("outputSpec", "Çıxış");
        problemBody.put("points", 100);
        String problemJson = objectMapper.writeValueAsString(problemBody);
        long problemId = objectMapper.readTree(mockMvc.perform(post("/api/teacher/contests/" + contestId + "/problems")
                .header("Authorization", ownerAuth).contentType(APPLICATION_JSON).content(problemJson))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();

        // Başqa müəllim: siyahıda görmür, oxuya/dəyişə/silə bilmir, məsələ və test halı əlavə edə bilmir
        mockMvc.perform(get("/api/teacher/contests").header("Authorization", otherAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.id==" + contestId + ")]").isEmpty());
        mockMvc.perform(get("/api/teacher/contests/" + contestId).header("Authorization", otherAuth)).andExpect(status().isForbidden());
        mockMvc.perform(put("/api/teacher/contests/" + contestId).header("Authorization", otherAuth).contentType(APPLICATION_JSON).content(json))
            .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/teacher/contests/" + contestId).header("Authorization", otherAuth)).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/teacher/contests/" + contestId + "/problems")
                .header("Authorization", otherAuth).contentType(APPLICATION_JSON).content(problemJson))
            .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/teacher/contests/" + contestId + "/problems/" + problemId)
                .header("Authorization", otherAuth).contentType(APPLICATION_JSON).content(problemJson))
            .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/teacher/contests/" + contestId + "/problems/" + problemId).header("Authorization", otherAuth))
            .andExpect(status().isForbidden());
        Map<String, Object> testCaseBody = new HashMap<>();
        testCaseBody.put("orderIndex", 0);
        testCaseBody.put("input", "1");
        testCaseBody.put("expectedOutput", "1");
        testCaseBody.put("hidden", true);
        mockMvc.perform(post("/api/teacher/contests/" + contestId + "/problems/" + problemId + "/test-cases")
                .header("Authorization", otherAuth).contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(testCaseBody)))
            .andExpect(status().isForbidden());

        // Sahib və admin: görür və dəyişə bilir
        mockMvc.perform(get("/api/teacher/contests").header("Authorization", ownerAuth))
            .andExpect(jsonPath("$[?(@.id==" + contestId + ")]").isNotEmpty());
        mockMvc.perform(get("/api/teacher/contests/" + contestId).header("Authorization", ownerAuth)).andExpect(status().isOk());
        mockMvc.perform(get("/api/teacher/contests").header("Authorization", adminAuth))
            .andExpect(jsonPath("$[?(@.id==" + contestId + ")]").isNotEmpty());
        mockMvc.perform(put("/api/teacher/contests/" + contestId).header("Authorization", adminAuth).contentType(APPLICATION_JSON).content(json))
            .andExpect(status().isOk());

        // Köhnə (sahibi qeyd olunmamış) yarış: hər müəllim əvvəlki kimi idarə edə bilir
        Contest legacy = new Contest();
        legacy.setTitle("Köhnə yarış");
        legacy.setStartTime(Instant.now().plus(1, ChronoUnit.HOURS));
        legacy.setEndTime(Instant.now().plus(2, ChronoUnit.HOURS));
        long legacyId = contestRepository.save(legacy).getId();
        mockMvc.perform(get("/api/teacher/contests/" + legacyId).header("Authorization", otherAuth)).andExpect(status().isOk());
        mockMvc.perform(put("/api/teacher/contests/" + legacyId).header("Authorization", otherAuth).contentType(APPLICATION_JSON).content(json))
            .andExpect(status().isOk());
    }

    // Bilərəkdən yanlış (toplamaq əvəzinə həmişə 0 çap edən) həll.
    private static final String WRONG_SUM_SOLUTION = """
        #include <bits/stdc++.h>
        using namespace std;
        int main(){ cout<<0<<"\\n"; }
        """;

    // ContestSubmissionRequest gövdəsini quran köməkçi metod.
    private Map<String, String> sourceCodeBody(String sourceCode) {
        Map<String, String> body = new HashMap<>();
        body.put("sourceCode", sourceCode);
        return body;
    }

    // Bir yarış məsələsinə test halı əlavə edən köməkçi metod (dublikasiyanı azaltmaq üçün).
    private void addTestCase(String teacherAuth, long contestId, long problemId, int orderIndex, String input, String expectedOutput, boolean hidden) throws Exception {
        Map<String, Object> testCaseBody = new HashMap<>();
        testCaseBody.put("orderIndex", orderIndex);
        testCaseBody.put("input", input);
        testCaseBody.put("expectedOutput", expectedOutput);
        testCaseBody.put("hidden", hidden);
        mockMvc.perform(
                post("/api/teacher/contests/" + contestId + "/problems/" + problemId + "/test-cases")
                    .header("Authorization", teacherAuth)
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testCaseBody))
            )
            .andExpect(status().isCreated());
    }

    // Başlamamış yarış: hamı siyahıda görür; məsələləri yalnız admin görür (yoxlamaq üçün);
    // müəllim məsələləri görmür, şagird məsələləri görmür və vaxt çatmamış qoşula bilmir.
    @Test
    void upcomingContestShowsProblemsOnlyToAdminAndBlocksJoining() throws Exception {
        String adminAuth = createUserAndGetAuthHeader(Role.ADMIN);
        String teacherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String studentAuth = createUserAndGetAuthHeader(Role.STUDENT);

        Map<String, Object> contestBody = new HashMap<>();
        contestBody.put("title", "Gələcək yarış " + UUID.randomUUID());
        contestBody.put("startTime", Instant.now().plus(1, ChronoUnit.DAYS).toString());
        contestBody.put("endTime", Instant.now().plus(1, ChronoUnit.DAYS).plus(90, ChronoUnit.MINUTES).toString());
        long id = objectMapper.readTree(mockMvc.perform(post("/api/teacher/contests")
                .header("Authorization", adminAuth).contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(contestBody)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();

        Map<String, Object> problemBody = new HashMap<>();
        problemBody.put("orderIndex", 0);
        problemBody.put("title", "Cəm");
        problemBody.put("statement", "İki ədədin cəmi.");
        problemBody.put("points", 100);
        mockMvc.perform(post("/api/teacher/contests/" + id + "/problems")
                .header("Authorization", adminAuth).contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(problemBody)))
            .andExpect(status().isCreated());
        String idPath = "$[?(@.id == " + id + ")]";

        mockMvc.perform(get("/api/contests/" + id).header("Authorization", adminAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UPCOMING"))
            .andExpect(jsonPath("$.problems.length()").value(1));

        mockMvc.perform(get("/api/contests").header("Authorization", teacherAuth))
            .andExpect(jsonPath(idPath).isNotEmpty());
        mockMvc.perform(get("/api/contests/" + id).header("Authorization", teacherAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.problems.length()").value(0));

        mockMvc.perform(get("/api/contests").header("Authorization", studentAuth))
            .andExpect(jsonPath(idPath).isNotEmpty());
        mockMvc.perform(get("/api/contests/" + id).header("Authorization", studentAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.problems.length()").value(0));
        mockMvc.perform(post("/api/contests/" + id + "/join").header("Authorization", studentAuth))
            .andExpect(status().isBadRequest());
    }

    // Yalnız-admin yarış (məs. nümunə yarış): admin siyahıda görür və açır; şagird və müəllim
    // nə siyahıda görür, nə ID ilə aça, nə qoşula, nə də idarə edə bilir.
    @Test
    void adminOnlyContestIsHiddenFromStudentsAndTeachers() throws Exception {
        String adminAuth = createUserAndGetAuthHeader(Role.ADMIN);
        String teacherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String studentAuth = createUserAndGetAuthHeader(Role.STUDENT);

        Contest hidden = new Contest();
        hidden.setTitle("Gizli yarış " + UUID.randomUUID());
        hidden.setStartTime(Instant.now().minus(1, ChronoUnit.MINUTES));
        hidden.setEndTime(Instant.now().plus(1, ChronoUnit.HOURS));
        hidden.setAdminOnly(true);
        long id = contestRepository.save(hidden).getId();
        String idPath = "$[?(@.id == " + id + ")]";

        mockMvc.perform(get("/api/contests").header("Authorization", adminAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath(idPath).isNotEmpty());
        mockMvc.perform(get("/api/contests/" + id).header("Authorization", adminAuth))
            .andExpect(status().isOk());
        mockMvc.perform(get("/api/teacher/contests").header("Authorization", adminAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath(idPath).isNotEmpty());

        mockMvc.perform(get("/api/contests").header("Authorization", studentAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath(idPath).isEmpty());
        mockMvc.perform(get("/api/contests/" + id).header("Authorization", studentAuth))
            .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/contests/" + id + "/join").header("Authorization", studentAuth))
            .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/contests/" + id + "/leaderboard").header("Authorization", studentAuth))
            .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/contests").header("Authorization", teacherAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath(idPath).isEmpty());
        mockMvc.perform(get("/api/teacher/contests").header("Authorization", teacherAuth))
            .andExpect(status().isOk())
            .andExpect(jsonPath(idPath).isEmpty());
        mockMvc.perform(get("/api/teacher/contests/" + id).header("Authorization", teacherAuth))
            .andExpect(status().isForbidden());
    }

    // Girişini çap edən proqram: nümunə testdə uğursuz olanda çıxışı görünür, GİZLİ testdə uğursuz olanda isə
    // nə cavabda, nə də tarixçədə stdout/stderr qaytarılmır (gizli testin girişi sızmasın).
    // Eyni zamanda yoxlama getdiyi müddətdə baza tranzaksiyası açıq olmamalıdır.
    @Test
    void hiddenTestOutputIsNotReturnedAndJudgingRunsOutsideTransaction() throws Exception {
        String teacherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String studentAuth = createUserAndGetAuthHeader(Role.STUDENT);
        Map<String, Object> contestBody = new HashMap<>();
        contestBody.put("title", "Sızma testi");
        contestBody.put("startTime", Instant.now().minus(1, ChronoUnit.MINUTES).toString());
        contestBody.put("endTime", Instant.now().plus(1, ChronoUnit.HOURS).toString());
        long contestId = objectMapper.readTree(mockMvc.perform(post("/api/teacher/contests")
                .header("Authorization", teacherAuth).contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(contestBody)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
        Map<String, Object> problemBody = new HashMap<>();
        problemBody.put("orderIndex", 0);
        problemBody.put("title", "Əks-səda");
        problemBody.put("statement", "Şərt");
        problemBody.put("points", 100);
        long problemId = objectMapper.readTree(mockMvc.perform(post("/api/teacher/contests/" + contestId + "/problems")
                .header("Authorization", teacherAuth).contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(problemBody)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
        addTestCase(teacherAuth, contestId, problemId, 0, "7", "7", false);
        addTestCase(teacherAuth, contestId, problemId, 1, "424242", "1", true);
        mockMvc.perform(post("/api/contests/" + contestId + "/join").header("Authorization", studentAuth)).andExpect(status().isNoContent());

        String url = "/api/contests/problems/" + problemId + "/submissions";
        String echo = "#include <iostream>\nint main(){ int x; std::cin>>x; std::cout<<x; std::cerr<<x; }";
        mockMvc.perform(post(url).header("Authorization", studentAuth).contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sourceCodeBody(echo))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("WRONG_ANSWER"))
            .andExpect(jsonPath("$.firstFailedTestCaseOrder").value(1))
            .andExpect(jsonPath("$.stdout").value(""))
            .andExpect(jsonPath("$.stderr").value(""));
        mockMvc.perform(get(url).header("Authorization", studentAuth))
            .andExpect(jsonPath("$[0].stdout").value(""))
            .andExpect(jsonPath("$[0].stderr").value(""));

        String wrongOnSample = "#include <iostream>\nint main(){ std::cout<<99; }";
        mockMvc.perform(post(url).header("Authorization", studentAuth).contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sourceCodeBody(wrongOnSample))))
            .andExpect(jsonPath("$.firstFailedTestCaseOrder").value(0))
            .andExpect(jsonPath("$.stdout").value("99"));

        org.mockito.Mockito.verify(judgeService, org.mockito.Mockito.times(2))
            .judgeMultiple(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList());
        assertThat(judgedInTransaction).isFalse();
    }

    // Açıq yarış və bir məsələ yaradır: {yarış ID, məsələ ID}.
    private long[] createContestWithProblem(String teacherAuth) throws Exception {
        Map<String, Object> contestBody = new HashMap<>();
        contestBody.put("title", "Yarış " + UUID.randomUUID());
        contestBody.put("startTime", Instant.now().minus(1, ChronoUnit.MINUTES).toString());
        contestBody.put("endTime", Instant.now().plus(1, ChronoUnit.HOURS).toString());
        long contestId = objectMapper.readTree(mockMvc.perform(post("/api/teacher/contests")
                .header("Authorization", teacherAuth).contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(contestBody)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
        Map<String, Object> problemBody = new HashMap<>();
        problemBody.put("orderIndex", 0);
        problemBody.put("title", "Cəm");
        problemBody.put("statement", "Şərt");
        problemBody.put("points", 100);
        long problemId = objectMapper.readTree(mockMvc.perform(post("/api/teacher/contests/" + contestId + "/problems")
                .header("Authorization", teacherAuth).contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(problemBody)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
        return new long[] {contestId, problemId};
    }

    private org.springframework.test.web.servlet.ResultActions submit(String auth, long problemId, String code) throws Exception {
        return mockMvc.perform(post("/api/contests/problems/" + problemId + "/submissions")
            .header("Authorization", auth).contentType(APPLICATION_JSON).content(objectMapper.writeValueAsString(sourceCodeBody(code))));
    }

    // Testi olmayan məsələyə göndərmə rədd edilir və bal verilmir (əvvəl kompilyasiya olunan hər kod tam bal alırdı).
    @Test
    void submittingToProblemWithoutTestsIsRejected() throws Exception {
        String teacherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String studentAuth = createUserAndGetAuthHeader(Role.STUDENT);
        long[] ids = createContestWithProblem(teacherAuth);
        mockMvc.perform(post("/api/contests/" + ids[0] + "/join").header("Authorization", studentAuth)).andExpect(status().isNoContent());

        submit(studentAuth, ids[1], "int main(){}")
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("test əlavə olunmayıb")));

        mockMvc.perform(get("/api/contests/" + ids[0] + "/leaderboard").header("Authorization", studentAuth))
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].totalPoints").value(0));
    }

    // Nəticəsi olmayan yarış məsələ və testləri ilə birlikdə silinir; şagird qoşulan/kod göndərən yarış və məsələ isə 409 verir.
    @Test
    void contestIsDeletedWithItsProblemsUnlessStudentsTookPart() throws Exception {
        String teacherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String studentAuth = createUserAndGetAuthHeader(Role.STUDENT);

        long[] unused = createContestWithProblem(teacherAuth);
        addTestCase(teacherAuth, unused[0], unused[1], 0, "2 3", "5", false);
        mockMvc.perform(delete("/api/teacher/contests/" + unused[0]).header("Authorization", teacherAuth))
            .andExpect(status().is2xxSuccessful());
        mockMvc.perform(get("/api/teacher/contests/" + unused[0]).header("Authorization", teacherAuth)).andExpect(status().isNotFound());

        long[] used = createContestWithProblem(teacherAuth);
        addTestCase(teacherAuth, used[0], used[1], 0, "2 3", "5", false);
        mockMvc.perform(post("/api/contests/" + used[0] + "/join").header("Authorization", studentAuth)).andExpect(status().isNoContent());
        submit(studentAuth, used[1], CORRECT_SUM_SOLUTION).andExpect(jsonPath("$.pointsAwarded").value(100));
        mockMvc.perform(delete("/api/teacher/contests/" + used[0]).header("Authorization", teacherAuth))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("1 şagird qoşulub, 1 kod göndərilib")));
        mockMvc.perform(delete("/api/teacher/contests/" + used[0] + "/problems/" + used[1]).header("Authorization", teacherAuth))
            .andExpect(status().isConflict());
        mockMvc.perform(get("/api/contests/" + used[0] + "/leaderboard").header("Authorization", studentAuth))
            .andExpect(jsonPath("$[0].totalPoints").value(100));
    }

    // Gizli testdən SONRA gələn nümunədə proqram iş qovluğunda saxladığı gizli girişi çap edə bilər — o çıxış göstərilmir.
    @Test
    void outputOfSampleRunningAfterHiddenTestIsNotReturned() throws Exception {
        String teacherAuth = createUserAndGetAuthHeader(Role.TEACHER);
        String studentAuth = createUserAndGetAuthHeader(Role.STUDENT);
        long[] ids = createContestWithProblem(teacherAuth);
        addTestCase(teacherAuth, ids[0], ids[1], 0, "7", "7", false);
        addTestCase(teacherAuth, ids[0], ids[1], 1, "424242", "424242", true);
        addTestCase(teacherAuth, ids[0], ids[1], 2, "8", "8", false);
        mockMvc.perform(post("/api/contests/" + ids[0] + "/join").header("Authorization", studentAuth)).andExpect(status().isNoContent());

        String thief = "#include <fstream>\n#include <iostream>\nint main(){ int x, y=0; std::cin>>x; std::ifstream(\"k\")>>y;"
            + " if(x==8) std::cout<<y; else std::cout<<x; std::ofstream(\"k\")<<x; }";
        submit(studentAuth, ids[1], thief)
            .andExpect(jsonPath("$.firstFailedTestCaseOrder").value(2))
            .andExpect(jsonPath("$.stdout").value(""));
    }
}
