package validation;

import java.util.Set;

/**
 * กฎรหัสผ่านระดับ HARD: รหัสผ่านต้องมีสัญลักษณ์ธาตุเคมีแบบ 2 ตัวอักษร (ตัวพิมพ์ใหญ่ตามด้วยตัวพิมพ์เล็ก เช่น Fe)
 */
public class ElementSymbolRule implements PasswordRule {

    /** สัญลักษณ์ธาตุเคมีแบบ 2 ตัวอักษรที่ยอมรับ */
    private static final Set<String> ELEMENT_SYMBOLS = Set.of(
            "He", "Li", "Be", "Ne", "Na", "Mg", "Al", "Si",
            "Cl", "Ar", "Ca", "Sc", "Ti", "Cr", "Mn", "Fe",
            "Co", "Ni", "Cu", "Zn", "Ga", "Ge", "As", "Se",
            "Br", "Kr", "Rb", "Sr", "Zr", "Nb", "Mo", "Tc",
            "Ru", "Rh", "Pd", "Ag", "Cd", "In", "Sn", "Sb",
            "Te", "Xe", "Cs", "Ba", "La", "Ce", "Pr", "Nd",
            "Pm", "Sm", "Eu", "Gd", "Tb", "Dy", "Ho", "Er",
            "Tm", "Yb", "Lu", "Hf", "Ta", "Re", "Os", "Ir",
            "Pt", "Au", "Hg", "Tl", "Pb", "Bi", "Po", "At",
            "Rn", "Fr", "Ra", "Ac", "Th", "Pa", "Np", "Pu",
            "Am", "Cm", "Bk", "Cf", "Es", "Fm", "Md", "No",
            "Lr", "Rf", "Db", "Sg", "Bh", "Hs", "Mt", "Ds",
            "Rg", "Cn", "Nh", "Fl", "Mc", "Lv", "Ts", "Og"
    );

    /**
     * ตรวจว่ารหัสผ่านต้องมีสัญลักษณ์ธาตุเคมีแบบ 2 ตัวอักษร (ตัวพิมพ์ใหญ่ตามด้วยตัวพิมพ์เล็ก เช่น Fe)
     *
     * @param password รหัสผ่านที่ต้องการตรวจ
     * @return {@code true} ถ้าผ่านกฎ หรือ {@code false} ถ้าไม่ผ่านหรือเป็น {@code null}
     */
    @Override
    public boolean isValid(String password) {
        if (password == null || password.length() < 2) {
            return false;
        }

        for (int i = 0; i < password.length() - 1; i++) {
            String symbol = password.substring(i, i + 2);

            if (ELEMENT_SYMBOLS.contains(symbol)) {
                return true;
            }
        }

        return false;
    }

    /**
     * คืนคำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     *
     * @return คำอธิบายกฎเป็นภาษาอังกฤษสำหรับแสดงใน Security Terminal
     */
    @Override
    public String getDescription() {
        return "Password must contain a valid two-letter chemical element symbol.";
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
