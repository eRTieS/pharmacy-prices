package bg.tu.pharmacy.stores;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class WorkingHoursTest {

    private static boolean open(String opens, String closes, String at) {
        return WorkingHours.covers(LocalTime.parse(opens), LocalTime.parse(closes), LocalTime.parse(at));
    }

    @Test
    void normalDay() {
        assertThat(open("08:00", "20:00", "07:59")).isFalse();
        assertThat(open("08:00", "20:00", "08:00")).isTrue();
        assertThat(open("08:00", "20:00", "19:59")).isTrue();
        assertThat(open("08:00", "20:00", "20:00")).isFalse();
    }

    @Test
    void sameOpeningAndClosingTimeMeansOpen24Hours() {
        assertThat(open("00:00", "00:00", "03:30")).isTrue();
        assertThat(open("00:00", "00:00", "23:59")).isTrue();
    }

    @Test
    void closingAfterMidnight() {
        assertThat(open("20:00", "02:00", "23:00")).isTrue();
        assertThat(open("20:00", "02:00", "01:00")).isTrue();
        assertThat(open("20:00", "02:00", "03:00")).isFalse();
    }
}
