package cl.rootsandbeans.api.util;

// valida un RUN chileno con el algoritmo del modulo 11
public final class RunValidator {

    private RunValidator() {
    }

    // deja el RUN como 12345678-K: sin puntos, con guion y la K en mayuscula
    public static String normalize(String run) {
        if (run == null) {
            return null;
        }
        String clean = run.replace(".", "").replace("-", "").trim().toUpperCase();
        if (clean.length() < 2) {
            return clean;
        }
        return clean.substring(0, clean.length() - 1) + "-" + clean.charAt(clean.length() - 1);
    }

    public static boolean isValid(String run) {
        String normalized = normalize(run);
        if (normalized == null || !normalized.matches("^\\d{7,8}-[\\dK]$")) {
            return false;
        }
        String body = normalized.substring(0, normalized.indexOf('-'));
        char dv = normalized.charAt(normalized.length() - 1);
        return calculateDv(body) == dv;
    }

    static char calculateDv(String body) {
        int sum = 0;
        int factor = 2;
        for (int i = body.length() - 1; i >= 0; i--) {
            sum += Character.getNumericValue(body.charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int result = 11 - (sum % 11);
        if (result == 11) {
            return '0';
        }
        if (result == 10) {
            return 'K';
        }
        return Character.forDigit(result, 10);
    }
}
