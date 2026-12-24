package com.ozdtechnologies.relojmundial;

import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** The 49 cities to choose from, in alphabetical order, with their time zones and places for the sun. */
public final class Cities {
    private Cities() {}

    static Sun.City c(String code, String name, String country, String zone, double lat, double lon) {
        int h = Math.abs((name + zone).hashCode());
        return new Sun.City(code, name, country, zone, lat, lon, 50 + h % 9000, 0.6 + (h / 9000 % 10) / 10.0);
    }

    public static final Sun.City[] ALL;
    static {
        Sun.City[] list = {
            c("ANC", "Anchorage", "Estados Unidos", "America/Anchorage", 61.22, -149.90),
            new Sun.City("BOG", "Bogotá", "Colombia", "America/Bogota", 4.71, -74.07, 71, 1.5),
            c("BUE", "Buenos Aires", "Argentina", "America/Argentina/Buenos_Aires", -34.60, -58.38),
            c("CCS", "Caracas", "Venezuela", "America/Caracas", 10.49, -66.88),
            c("CHI", "Chicago", "Estados Unidos", "America/Chicago", 41.88, -87.63),
            c("MEX", "Ciudad de México", "México", "America/Mexico_City", 19.43, -99.13),
            c("DEN", "Denver", "Estados Unidos", "America/Denver", 39.74, -104.99),
            c("HFX", "Halifax", "Canadá", "America/Halifax", 44.65, -63.57),
            c("HNL", "Honolulu", "Estados Unidos", "Pacific/Honolulu", 21.31, -157.86),
            c("LIM", "Lima", "Perú", "America/Lima", -12.05, -77.04),
            c("LAX", "Los Ángeles", "Estados Unidos", "America/Los_Angeles", 34.05, -118.24),
            c("MIA", "Miami", "Estados Unidos", "America/New_York", 25.76, -80.19),
            c("NYC", "Nueva York", "Estados Unidos", "America/New_York", 40.71, -74.01),
            c("PTY", "Panamá", "Panamá", "America/Panama", 8.98, -79.52),
            c("SCL", "Santiago", "Chile", "America/Santiago", -33.45, -70.67),
            c("SAO", "São Paulo", "Brasil", "America/Sao_Paulo", -23.55, -46.63),
            c("TOR", "Toronto", "Canadá", "America/Toronto", 43.65, -79.38),
            c("VAN", "Vancouver", "Canadá", "America/Vancouver", 49.28, -123.12),
            c("ATH", "Atenas", "Grecia", "Europe/Athens", 37.98, 23.73),
            c("BER", "Berlín", "Alemania", "Europe/Berlin", 52.52, 13.40),
            c("CAS", "Casablanca", "Marruecos", "Africa/Casablanca", 33.57, -7.59),
            c("CPT", "Ciudad del Cabo", "Sudáfrica", "Africa/Johannesburg", -33.92, 18.42),
            c("CAI", "El Cairo", "Egipto", "Africa/Cairo", 30.04, 31.24),
            c("IST", "Estambul", "Turquía", "Europe/Istanbul", 41.01, 28.98),
            c("LOS", "Lagos", "Nigeria", "Africa/Lagos", 6.52, 3.38),
            c("LIS", "Lisboa", "Portugal", "Europe/Lisbon", 38.72, -9.14),
            c("LON", "Londres", "Reino Unido", "Europe/London", 51.51, -0.13),
            new Sun.City("MAD", "Madrid", "España", "Europe/Madrid", 40.42, -3.70, 2024, 0.9),
            c("MOS", "Moscú", "Rusia", "Europe/Moscow", 55.76, 37.62),
            c("NBO", "Nairobi", "Kenia", "Africa/Nairobi", -1.29, 36.82),
            c("PAR", "París", "Francia", "Europe/Paris", 48.86, 2.35),
            c("ROM", "Roma", "Italia", "Europe/Rome", 41.90, 12.50),
            c("AKL", "Auckland", "Nueva Zelanda", "Pacific/Auckland", -36.85, 174.76),
            c("BKK", "Bangkok", "Tailandia", "Asia/Bangkok", 13.76, 100.50),
            c("BOM", "Bombay", "India", "Asia/Kolkata", 19.08, 72.88),
            c("DXB", "Dubái", "Emiratos Árabes Unidos", "Asia/Dubai", 25.20, 55.27),
            c("HKG", "Hong Kong", "China", "Asia/Hong_Kong", 22.32, 114.17),
            c("MNL", "Manila", "Filipinas", "Asia/Manila", 14.60, 120.98),
            new Sun.City("MEL", "Melbourne", "Australia", "Australia/Melbourne", -37.81, 144.96, 509, 0.6),
            c("DEL", "Nueva Delhi", "India", "Asia/Kolkata", 28.61, 77.21),
            c("PEK", "Pekín", "China", "Asia/Shanghai", 39.90, 116.41),
            c("PER", "Perth", "Australia", "Australia/Perth", -31.95, 115.86),
            c("RUH", "Riad", "Arabia Saudita", "Asia/Riyadh", 24.71, 46.68),
            c("SEL", "Seúl", "Corea del Sur", "Asia/Seoul", 37.57, 126.98),
            c("SIN", "Singapur", "Singapur", "Asia/Singapore", 1.35, 103.82),
            c("SYD", "Sídney", "Australia", "Australia/Sydney", -33.87, 151.21),
            c("THR", "Teherán", "Irán", "Asia/Tehran", 35.69, 51.39),
            c("TYO", "Tokio", "Japón", "Asia/Tokyo", 35.68, 139.69),
            c("JKT", "Yakarta", "Indonesia", "Asia/Jakarta", -6.21, 106.85),
        };
        final Collator k = Collator.getInstance(new Locale("es")); k.setStrength(Collator.PRIMARY);
        Arrays.sort(list, new Comparator<Sun.City>() { public int compare(Sun.City a, Sun.City b) { return k.compare(a.name, b.name); } });
        ALL = list;
    }

    public static final String[] DEFAULT = {"BOG", "MAD", "MEL"};

    public static Sun.City byCode(String code) {
        for (Sun.City c : ALL) if (c.code.equals(code)) return c;
        return null;
    }

    /** Lower case without accents, so that "bogota" finds Bogotá. */
    public static String fold(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    public static List<Sun.City> search(String query) {
        String q = fold(query.trim()); List<Sun.City> out = new ArrayList<>();
        for (Sun.City c : ALL) if (q.isEmpty() || fold(c.name).contains(q) || fold(c.country).contains(q)) out.add(c);
        return out;
    }

    /** The city's offset from UTC at that moment, like UTC−5 or UTC+5:30. */
    public static String utc(Sun.City c, long now) {
        int min = TimeZone.getTimeZone(c.zone).getOffset(now) / 60000, a = Math.abs(min);
        return "UTC" + (min < 0 ? "\u2212" : "+") + (a / 60) + (a % 60 == 0 ? "" : String.format(Locale.ROOT, ":%02d", a % 60));
    }
}
