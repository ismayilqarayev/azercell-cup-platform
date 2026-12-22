package az.azcup.backend.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import az.azcup.backend.entity.Contest;
import az.azcup.backend.entity.ContestParticipant;
import az.azcup.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContestParticipantRepository extends JpaRepository<ContestParticipant, Long> {

    // Bu istifadəçinin bu yarışa artıq qoşulub-qoşulmadığını yoxlamaq üçün
    // (ContestService.join-də təkrar qoşulmanın qarşısını almaq, və
    // ContestSubmissionService.submit-də "qoşulmadan göndərə bilməz" qaydası üçün).
    Optional<ContestParticipant> findByContestAndUser(Contest contest, User user);

    // Reytinq cədvəlində, hələ heç bir məsələni həll etməmiş (0 balı olan)
    // iştirakçıları da göstərmək üçün — bax: ContestService.leaderboard.
    // Yalnız ID və ad çəkilir (hər iştirakçı üçün ayrıca istifadəçi sorğusu getməsin).
    @Query("select u.id as userId, u.fullName as fullName from ContestParticipant p join p.user u where p.contest = :contest order by p.id")
    List<ParticipantName> findParticipantNames(@Param("contest") Contest contest);

    interface ParticipantName {
        Long getUserId();

        String getFullName();
    }

    // Silmədən əvvəl: yarışa qoşulanların sayı (bax: ContestAdminService.deleteContest).
    long countByContest(Contest contest);
}
