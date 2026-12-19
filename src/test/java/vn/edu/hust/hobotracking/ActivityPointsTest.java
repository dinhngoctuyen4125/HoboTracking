package vn.edu.hust.hobotracking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.hust.hobotracking.model.Activity;
import vn.edu.hust.hobotracking.model.Semester;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test cộng/trừ điểm rèn luyện: tham gia rồi hủy phải đưa ĐRL về đúng giá trị ban đầu
 */
public class ActivityPointsTest {

    private static Semester semesterWithPoints(int points) {
        return new Semester("2025.2", "Kỳ 2025.2", points, 85, 90);
    }

    private static Activity activity(int points, boolean participated) {
        return new Activity("a", "Hội thảo", points, 5, "C5", "2026-04-10", participated, 2, "");
    }

    @Test
    @DisplayName("Tham gia rồi hủy thì cộng và trừ cùng một số điểm")
    public void testJoinThenLeave() {
        Semester sem = semesterWithPoints(80);
        Activity act = activity(6, false);

        assertEquals(6, sem.joinActivity(act, true));
        assertEquals(86, sem.getTrainingPointCurrent());
        assertTrue(act.isParticipated());

        sem.leaveActivity(act);
        assertEquals(80, sem.getTrainingPointCurrent());
        assertFalse(act.isParticipated());
        assertEquals(0, act.getCreditedPoints());
    }

    @Test
    @DisplayName("Hoạt động không được tính điểm thì khi hủy cũng không bị trừ điểm")
    public void testUncreditedActivityIsNotDeducted() {
        Semester sem = semesterWithPoints(86);
        Activity act = activity(6, false);

        assertEquals(0, sem.joinActivity(act, false));
        assertTrue(act.isParticipated());
        assertEquals(86, sem.getTrainingPointCurrent());

        sem.leaveActivity(act);
        assertEquals(86, sem.getTrainingPointCurrent());
    }

    @Test
    @DisplayName("Điểm bị chặn ở 100 thì khi hủy chỉ trừ phần đã thực cộng")
    public void testCappedAtMaximum() {
        Semester sem = semesterWithPoints(98);
        Activity act = activity(4, false);

        assertEquals(2, sem.joinActivity(act, true));
        assertEquals(100, sem.getTrainingPointCurrent());

        sem.leaveActivity(act);
        assertEquals(98, sem.getTrainingPointCurrent());
    }

    @Test
    @DisplayName("Dữ liệu cũ chưa ghi số điểm đã cộng thì trừ đủ điểm của hoạt động")
    public void testLegacyActivityWithoutCreditedPoints() {
        Semester sem = semesterWithPoints(89);
        sem.leaveActivity(activity(3, true));
        assertEquals(86, sem.getTrainingPointCurrent());
    }
}
