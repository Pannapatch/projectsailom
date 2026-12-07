package validation;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class CountryRuleTest {

    private static class SequenceRandom extends Random {
        private final int[] values;
        private int index;

        SequenceRandom(int... values) {
            this.values = values;
        }

        @Override
        public int nextInt(int bound) {
            return Math.floorMod(values[index++ % values.length], bound);
        }
    }

    // CountryRule: ตรวจสอบการสร้างกฎและการเลือกทวีป

    @Test
    void shouldRejectInvalidContinent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CountryRule(Continent.ANTARCTICA)
        );

        assertThrows(
                NullPointerException.class,
                () -> new CountryRule((Continent) null)
        );
    }

    @Test
    void shouldCreateNewRuleForRandomizedRoom() {
        CountryRule rule = new CountryRule(
                new SequenceRandom(0, 1)
        );

        PasswordRule nextRule = rule.forRoom(null);

        assertNotSame(rule, nextRule);
        assertNotEquals(
                rule.getDescription(),
                nextRule.getDescription()
        );
    }

    @Test
    void shouldKeepFixedContinentForRoom() {
        CountryRule rule = new CountryRule(Continent.ASIA);

        assertSame(rule, rule.forRoom(null));
        assertTrue(rule.isValid("I love Thailand"));
    }

    // CountryRule: ตรวจสอบรหัสผ่าน

    @Test
    void shouldValidateCountryNameWithoutCaseSensitivity() {
        CountryRule rule = new CountryRule(Continent.ASIA);

        assertTrue(rule.isValid("Thailand"));
        assertTrue(rule.isValid("I love JAPAN"));
        assertFalse(rule.isValid("France"));
    }

    @Test
    void shouldRejectNullOrBlankPassword() {
        CountryRule rule = new CountryRule(Continent.ASIA);

        assertFalse(rule.isValid(null));
        assertFalse(rule.isValid(""));
        assertFalse(rule.isValid("   "));
    }

    @Test
    void shouldReturnCorrectDescriptionAndDifficulty() {
        CountryRule rule = new CountryRule(Continent.EUROPE);

        assertEquals(
                "Password must contain a country in "
                        + Continent.EUROPE.getDisplayName() + ".",
                rule.getDescription()
        );

        assertEquals(RuleDifficulty.HARD, rule.getDifficulty());
    }

    // CountryData: ตรวจสอบข้อมูลประเทศ

    @Test
    void shouldContainCountriesForSupportedContinents() {
        for (Continent continent : Continent.values()) {
            List<String> countries =
                    CountryData.getCountries(continent);

            if (continent == Continent.ANTARCTICA) {
                assertTrue(countries.isEmpty());
            } else {
                assertFalse(countries.isEmpty());
            }
        }

        assertTrue(
                CountryData.getCountries(Continent.ASIA)
                        .contains("Thailand")
        );
    }

    @Test
    void shouldReturnUnmodifiableCountryList() {
        List<String> countries =
                CountryData.getCountries(Continent.ASIA);

        assertThrows(
                UnsupportedOperationException.class,
                () -> countries.add("Test Country")
        );
    }
}
