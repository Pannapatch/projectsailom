package validation;

import java.util.List;
import java.util.Map;

/**
 * ข้อมูลรายชื่อประเทศแยกตามทวีป ใช้ใน {@link CountryRule}
 */
public final class CountryData {

    /** ป้องกันการสร้างอ็อบเจกต์ของคลาสข้อมูล */
    private CountryData() {}

    /** รายชื่อประเทศของแต่ละทวีป */
    private static final Map<Continent, List<String>> COUNTRIES = Map.of(
            Continent.AFRICA, List.of(
                    "Algeria", "Angola", "Benin", "Botswana",
                    "Burkina Faso", "Burundi", "Cabo Verde", "Cameroon",
                    "Central African Republic", "Chad", "Comoros",
                    "Republic of the Congo", "Democratic Republic of the Congo",
                    "Cote d'Ivoire", "Djibouti", "Egypt", "Equatorial Guinea",
                    "Eritrea", "Eswatini", "Ethiopia", "Gabon", "Gambia",
                    "Ghana", "Guinea", "Guinea-Bissau", "Kenya", "Lesotho",
                    "Liberia", "Libya", "Madagascar", "Malawi", "Mali",
                    "Mauritania", "Mauritius", "Morocco", "Mozambique",
                    "Namibia", "Niger", "Nigeria", "Rwanda",
                    "Sao Tome and Principe", "Senegal", "Seychelles",
                    "Sierra Leone", "Somalia", "South Africa", "South Sudan",
                    "Sudan", "Tanzania", "Togo", "Tunisia", "Uganda",
                    "Zambia", "Zimbabwe"
            ),

            Continent.ASIA, List.of(
                    "Afghanistan", "Armenia", "Azerbaijan", "Bahrain",
                    "Bangladesh", "Bhutan", "Brunei", "Cambodia", "China",
                    "Cyprus", "Georgia", "India", "Indonesia", "Iran", "Iraq",
                    "Israel", "Japan", "Jordan", "Kazakhstan", "Kuwait",
                    "Kyrgyzstan", "Laos", "Lebanon", "Malaysia", "Maldives",
                    "Mongolia", "Myanmar", "Nepal", "North Korea", "Oman",
                    "Pakistan", "Palestine", "Philippines", "Qatar",
                    "Saudi Arabia", "Singapore", "South Korea", "Sri Lanka",
                    "Syria", "Tajikistan", "Thailand", "Timor-Leste",
                    "Turkey", "Turkmenistan", "United Arab Emirates",
                    "Uzbekistan", "Vietnam", "Yemen"
            ),

            Continent.EUROPE, List.of(
                    "Albania", "Andorra", "Austria", "Belarus", "Belgium",
                    "Bosnia and Herzegovina", "Bulgaria", "Croatia",
                    "Czechia", "Denmark", "Estonia", "Finland", "France",
                    "Germany", "Greece", "Hungary", "Iceland", "Ireland",
                    "Italy", "Latvia", "Liechtenstein", "Lithuania",
                    "Luxembourg", "Malta", "Moldova", "Monaco",
                    "Montenegro", "Netherlands", "North Macedonia", "Norway",
                    "Poland", "Portugal", "Romania", "Russia", "San Marino",
                    "Serbia", "Slovakia", "Slovenia", "Spain", "Sweden",
                    "Switzerland", "Ukraine", "United Kingdom", "Vatican City"
            ),

            Continent.NORTH_AMERICA, List.of(
                    "Antigua and Barbuda", "Bahamas", "Barbados", "Belize",
                    "Canada", "Costa Rica", "Cuba", "Dominica",
                    "Dominican Republic", "El Salvador", "Grenada",
                    "Guatemala", "Haiti", "Honduras", "Jamaica", "Mexico",
                    "Nicaragua", "Panama", "Saint Kitts and Nevis",
                    "Saint Lucia", "Saint Vincent and the Grenadines",
                    "Trinidad and Tobago", "United States"
            ),

            Continent.SOUTH_AMERICA, List.of(
                    "Argentina", "Bolivia", "Brazil", "Chile", "Colombia",
                    "Ecuador", "Guyana", "Paraguay", "Peru", "Suriname",
                    "Uruguay", "Venezuela"
            ),

            Continent.OCEANIA, List.of(
                    "Australia", "Fiji", "Kiribati", "Marshall Islands",
                    "Micronesia", "Nauru", "New Zealand", "Palau",
                    "Papua New Guinea", "Samoa", "Solomon Islands",
                    "Tonga", "Tuvalu", "Vanuatu"
            )
    );

    /**
     * คืนรายชื่อประเทศของทวีปนั้น หรือรายการว่างถ้าไม่มีข้อมูล
     *
     * @param continent ทวีปที่ต้องการ
     * @return รายชื่อประเทศของทวีปนั้น หรือรายการว่างถ้าไม่มีข้อมูล
     */
    public static List<String> getCountries(Continent continent) {
        return COUNTRIES.getOrDefault(continent, List.of());
    }
}
