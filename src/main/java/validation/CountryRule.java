
package validation;

import java.util.Arrays;
import java.util.Objects;
import java.util.Random;

import model.Room;

public class CountryRule implements PasswordRule {

    private final Continent continent;
    private final Random random;
    private final boolean randomizePerRoom;

    /**
     * สร้างกฎประเทศ โดยสุ่มทวีป
     */
    public CountryRule() {
        this(new Random());
    }

    /**
     * สร้างกฎประเทศโดยใช้ Random ที่กำหนด
     * เหมาะสำหรับการควบคุมผลการสุ่มในการทดสอบ
     */
    public CountryRule(Random random) {
        this.random = Objects.requireNonNull(random, "random must not be null");
        this.continent = randomContinent(random);
        this.randomizePerRoom = true;
    }

    /**
     * สร้างกฎโดยกำหนดทวีปเอง
     * Constructor นี้จะคงทวีปที่กำหนดไว้ ไม่สุ่มใหม่
     */
    public CountryRule(Continent continent) {
        this.continent = Objects.requireNonNull(continent, "continent must not be null");
        this.random = new Random();
        this.randomizePerRoom = false;

        if (!hasCountries(continent)) {
            throw new IllegalArgumentException(
                    "The selected continent has no countries: " + continent
            );
        }
    }

    /**
     * สุ่มเฉพาะทวีปที่มีรายชื่อประเทศอยู่จริงใน CountryData
     * ทวีปที่ไม่มีประเทศ เช่น ANTARCTICA จะไม่ถูกนำมาสุ่ม
     */
    private static Continent randomContinent(Random random) {
        Continent[] availableContinents = Arrays.stream(Continent.values())
                .filter(CountryRule::hasCountries)
                .toArray(Continent[]::new);

        if (availableContinents.length == 0) {
            throw new IllegalStateException(
                    "No continents with available countries were found in CountryData."
            );
        }

        return availableContinents[random.nextInt(availableContinents.length)];
    }

    /**
     * ตรวจสอบว่าทวีปมีรายชื่อประเทศหรือไม่
     */
    private static boolean hasCountries(Continent continent) {
        return continent != null
                && CountryData.getCountries(continent) != null
                && !CountryData.getCountries(continent).isEmpty();
    }

    /**
     * สร้างกฎใหม่และสุ่มทวีปใหม่ทุกครั้งที่เริ่ม Lock Cycle
     */
    @Override
    public PasswordRule forRoom(Room room) {
        if (randomizePerRoom) {
            return new CountryRule(random);
        }

        return this;
    }

    @Override
    public boolean isValid(String password) {
        if (password == null || password.isBlank()) {
            return false;
        }

        return CountryData.getCountries(continent).stream()
                .anyMatch(country ->
                        password.toLowerCase().contains(country.toLowerCase())
                );
    }

    @Override
    public String getDescription() {
        return "Password must contain a country in " + continent.getDisplayName() + ".";
    }

    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.HARD;
    }
}
