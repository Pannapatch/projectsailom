
package validation;

import java.util.Arrays;
import java.util.Objects;
import java.util.Random;

import model.Room;

/**
 * กฎรหัสผ่านระดับ HARD: รหัสผ่านต้องมีชื่อประเทศในทวีปที่กำหนด (ไม่สนตัวพิมพ์)
 * ถ้าสร้างแบบสุ่ม จะสุ่มทวีปใหม่ทุกครั้งที่เรียก {@link #forRoom(Room)}
 */
public class CountryRule implements PasswordRule {

    /** ทวีปที่ใช้ตรวจ */
    private final Continent continent;
    /** ตัวสุ่มที่ใช้เลือกทวีป */
    private final Random random;
    /** บอกว่าจะสุ่มทวีปใหม่ทุกรอบล็อกหรือไม่ */
    private final boolean randomizePerRoom;

    /** สร้างกฎโดยสุ่มทวีปด้วยตัวสุ่มใหม่ */
    public CountryRule() {
        this(new Random());
    }

    /**
     * สร้างกฎโดยสุ่มทวีปด้วยตัวสุ่มที่กำหนด (ใช้ควบคุมผลในการทดสอบ)
     *
     * @param random ตัวสุ่ม ต้องไม่เป็น {@code null}
     * @throws NullPointerException ถ้า {@code random} เป็น {@code null}
     */
    public CountryRule(Random random) {
        this.random = Objects.requireNonNull(random, "random must not be null");
        this.continent = randomContinent(random);
        this.randomizePerRoom = true;
    }

    /**
     * สร้างกฎที่ใช้ทวีปคงที่ ไม่สุ่มใหม่
     *
     * @param continent ทวีปที่ใช้ตรวจ ต้องมีรายชื่อประเทศใน {@link CountryData}
     * @throws NullPointerException ถ้า {@code continent} เป็น {@code null}
     * @throws IllegalArgumentException ถ้าทวีปไม่มีรายชื่อประเทศ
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
     * สุ่มเฉพาะทวีปที่มีรายชื่อประเทศ (ไม่รวม ANTARCTICA)
     *
     * @param random ตัวสุ่ม
     * @return ทวีปที่สุ่มได้
     * @throws IllegalStateException ถ้าไม่มีทวีปใดมีรายชื่อประเทศ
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
     * คืนค่า {@code true} ถ้าทวีปมีรายชื่อประเทศอย่างน้อย 1 ประเทศ
     *
     * @param continent ทวีปที่ต้องการตรวจ
     * @return {@code true} ถ้าทวีปมีรายชื่อประเทศอย่างน้อย 1 ประเทศ
     */
    private static boolean hasCountries(Continent continent) {
        return continent != null
                && CountryData.getCountries(continent) != null
                && !CountryData.getCountries(continent).isEmpty();
    }

    /**
     * คืนกฎใหม่ที่สุ่มทวีปใหม่ หรืออินสแตนซ์เดิมถ้ากำหนดทวีปคงที่
     *
     * @param room ห้องที่กฎจะใช้ (ไม่ได้ใช้ค่าในห้อง)
     * @return กฎใหม่ที่สุ่มทวีปใหม่ หรืออินสแตนซ์เดิมถ้ากำหนดทวีปคงที่
     */
    @Override
    public PasswordRule forRoom(Room room) {
        if (randomizePerRoom) {
            return new CountryRule(random);
        }

        return this;
    }

    /**
     * คืนค่า {@code true} ถ้ารหัสผ่านมีชื่อประเทศในทวีปที่กำหนด
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้ารหัสผ่านมีชื่อประเทศในทวีปที่กำหนด
     */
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

    /**
     * คืนคำอธิบายกฎที่ระบุชื่อทวีป
     *
     * @return คำอธิบายกฎที่ระบุชื่อทวีป
     */
    @Override
    public String getDescription() {
        return "Password must contain a country in " + continent.getDisplayName() + ".";
    }

    /**
     * คืนค่า {@link RuleDifficulty#HARD}
     *
     * @return {@link RuleDifficulty#HARD}
     */
    @Override
    public RuleDifficulty getDifficulty() {
        return RuleDifficulty.HARD;
    }
}
