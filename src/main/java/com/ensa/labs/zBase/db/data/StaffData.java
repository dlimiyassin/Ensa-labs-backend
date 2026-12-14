package com.ensa.labs.zBase.db.data;

import java.util.List;
import java.util.Locale;

/**
 * Super administrators and the username policy for lab accounts. Lab members come from LabData.
 * National ID numbers (CIN, used as initial passwords) are not stored here: this repository is
 * public. They are read at seeding time from a local file, see {@code SeedCredentials}.
 */
public final class StaffData {

    private StaffData() {
    }

    /** A super administrator account. */
    public record Admin(String firstName, String lastName, String email) {
    }

    /**
     * The four super administrators. Belaid Bouikhalene is also a professor; the three others have
     * no CIN in the staff list and start with the default password.
     */
    public static final List<Admin> SUPER_ADMINS = List.of(
            new Admin("Belaid", "Bouikhalene", "b.bouikhalene@usms.ma"),
            new Admin("Mohamed", "Ouazoul", "m.ouazoul@usms.ma"),
            new Admin("Marouane", "Dahbi", "m.dahbi@usms.ma"),
            new Admin("Yassine", "Dlimi", "y.dlimi@usms.ma")
    );

    /**
     * Login name of a seeded account: the local part of the e-mail ("r.allaoui"), or, without
     * e-mail, the first initial and the last name, lower case, without accents or spaces.
     */
    public static String username(String firstName, String lastName, String email) {
        if (email != null && email.contains("@")) {
            return email.substring(0, email.indexOf('@')).trim().toLowerCase(Locale.ROOT);
        }
        String base = firstName.trim().charAt(0) + "." + lastName;
        return java.text.Normalizer.normalize(base, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z.\\-]", "")
                .toLowerCase(Locale.ROOT);
    }
}
