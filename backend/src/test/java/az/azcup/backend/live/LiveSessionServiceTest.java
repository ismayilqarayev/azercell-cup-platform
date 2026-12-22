package az.azcup.backend.live;

import az.azcup.backend.dto.live.LiveSessionStateDto;
import az.azcup.backend.entity.Role;
import az.azcup.backend.entity.User;
import az.azcup.backend.service.LiveSessionService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class LiveSessionServiceTest {

    private static User user(long id, Role role) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        user.setFullName("İstifadəçi " + id);
        user.setRole(role);
        return user;
    }

    // Müəllim bütün şagirdlərin kodunu görür; şagird həm sorğuda, həm də öz kodunu göndərəndə yalnız özünü görür.
    @Test
    void studentsSeeOnlyTheirOwnCode() {
        LiveSessionService service = new LiveSessionService();
        User teacher = user(1, Role.TEACHER);
        User ali = user(2, Role.STUDENT);
        User leyla = user(3, Role.STUDENT);
        String code = service.createSession().getCode();

        service.updateTeacherCode(code, teacher, "müəllim kodu");
        service.updateStudentCode(code, ali, "ali kodu");
        LiveSessionStateDto afterWrite = service.updateStudentCode(code, leyla, "leyla kodu");

        assertThat(afterWrite.getStudents()).extracting("sourceCode").containsExactly("leyla kodu");
        assertThat(service.getState(code, ali).getStudents()).extracting("sourceCode").containsExactly("ali kodu");
        assertThat(service.getState(code, ali).getTeacherCode()).isEqualTo("müəllim kodu");
        assertThat(service.getState(code, user(4, Role.STUDENT)).getStudents()).isEmpty();
        assertThat(service.getState(code, teacher).getStudents()).extracting("sourceCode").containsExactly("ali kodu", "leyla kodu");
    }
}
