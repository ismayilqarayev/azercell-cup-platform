package az.azcup.backend.repository;

import java.time.Instant;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestProblem;
import az.azcup.backend.entity.ContestSubmission;
import az.azcup.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContestSubmissionRepository extends JpaRepository<ContestSubmission, Long> {

    // Reytinq üçün YALNIZ bal qazandıran cəhdlər, vaxta görə artan sırada. Entity yox, dörd sahə çəkilir: cədvəl hər açıq
    // səhifədən 15 saniyədə bir soruşulur, entity ilə isə hər dəfə bütün cəhdlərin kodu və çıxışı (@Lob) da oxunurdu.
    @Query("""
        select u.id as userId, u.fullName as fullName, s.pointsAwarded as pointsAwarded, s.submittedAt as submittedAt
        from ContestSubmission s join s.user u
        where s.contest = :contest and s.pointsAwarded > 0
        order by s.submittedAt asc, s.id asc
        """)
    List<ScoredAttempt> findScoredAttempts(@Param("contest") Contest contest);

    interface ScoredAttempt {
        Long getUserId();

        String getFullName();

        int getPointsAwarded();

        Instant getSubmittedAt();
    }

    // Silmədən əvvəl: yarışa / məsələyə göndərilmiş cəhdlərin sayı (bax: ContestAdminService).
    long countByContest(Contest contest);

    long countByContestProblem(ContestProblem contestProblem);

    // Bu şagirdin bu yarış məsələsinə göndərdiyi bütün cəhdlər (ən yenisi
    // əvvəldə) — "Tarixçə" funksiyası üçün.
    List<ContestSubmission> findByUserAndContestProblemOrderBySubmittedAtDesc(User user, ContestProblem contestProblem);

    // Şagird bu məsələni ARTIQ (bu cəhddən əvvəl) tam həll edib-etmədiyini
    // yoxlamaq üçün — "hamısı ya heç nə" bal siyasətində təkrar bal
    // verilməsinin qarşısını alır (bax: ContestSubmissionService.submit).
    boolean existsByUserAndContestProblemAndPointsAwardedGreaterThan(User user, ContestProblem contestProblem, int points);
}
