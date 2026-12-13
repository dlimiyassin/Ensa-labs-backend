package com.ensa.labs.zBase.db.data;

import com.ensa.labs.recherche.bean.enums.MemberGrade;

import java.util.List;
import java.util.Locale;

/**
 * Teaching staff of ENSA Béni Mellal (list of December 2026) and the super administrators.
 * Every professor gets a login account; lab membership is declared in {@link LabData}.
 * National ID numbers (CIN, used as initial passwords) are not stored here: this repository is
 * public. They are read at seeding time from a local file, see {@code SeedCredentials}.
 */
public final class StaffData {

    private StaffData() {
    }

    /** A professor: rank, specialty of the diploma and institutional e-mail (null when unknown). */
    public record Prof(String firstName, String lastName, MemberGrade grade, String speciality, String email) {
        public String fullName() {
            return firstName + " " + lastName;
        }
    }

    /** A super administrator account. */
    public record Admin(String firstName, String lastName, String email) {
    }

    public static final List<Prof> ENSA_PROFS = List.of(
            new Prof("Belaid", "Bouikhalene", MemberGrade.PES, "Mathématiques-Informatique", "b.bouikhalene@usms.ma"),
            new Prof("Mohamed", "Kaab", MemberGrade.MCA, "Astrophysique", "m.kaab@usms.ma"),
            new Prof("Hasnaa", "Chakir", MemberGrade.MCA, "Langue, littérature et art en anglais", "h.chakir@usms.ma"),
            new Prof("Salwa", "Mkik", MemberGrade.MCH, "Economie et Gestion", "s.mkik@usms.ma"),
            new Prof("Taj Eddine", "Khalili", MemberGrade.MCH, "Génie électrique et énergies renouvelables", "t.khalili@usms.ma"),
            new Prof("Idris", "Bakhadach", MemberGrade.MCH, "Mathématiques appliquées", "i.bakhadach@usms.ma"),
            new Prof("Hamid", "Sadiki", MemberGrade.MCH, "Mathématiques", "h.sadiki@usms.ma"),
            new Prof("Hamid", "Ouanan", MemberGrade.MCH, "Génie informatique", "h.ouanan@usms.ma"),
            new Prof("Mohammed", "Sabil", MemberGrade.MCA, "Astrophysique", "m.sabil@usms.ma"),
            new Prof("Soukaina", "Essaghir", MemberGrade.MCH, "Génie Electrique-Energie renouvelables", "s.essaghir@usms.ma"),
            new Prof("Mostapha", "Oulcaid", MemberGrade.MCA, "Génie Electrique-Energies renouvelable", "m.oulcaid@usms.ma"),
            new Prof("Yahya", "Rokni", MemberGrade.MCA, "Microbiologie, Biochimie et Biotechnologie", "y.rokni@usms.ma"),
            new Prof("Rabha", "Allaoui", MemberGrade.PES, "Informatique", "r.allaoui@usms.ma"),
            new Prof("Ayoub", "Hallouti", MemberGrade.MCA, "Biotechnologie et devellopement durable", "a.hallouti@usms.ma"),
            new Prof("Mohamed", "El Alaoui", MemberGrade.MCA, "Génie Industriel", "m.elalaoui@usms.ma"),
            new Prof("Salwa", "Tsouli Sarhir", MemberGrade.MCA, "Biochimie et Biotechnologie", "s.tsoulisarhir@usms.ma"),
            new Prof("Ahmed", "Touhami", MemberGrade.PES, "Mathématiques-Informatique", "a.touhami@usms.ma"),
            new Prof("Mohamed", "Bouaouid", MemberGrade.MCA, "Mathématiques appliquées", "m.bouaouid@usms.ma"),
            new Prof("Ibtissame", "Aouraghe", MemberGrade.MCA, "Informatique et Systèmes Intelligents", "i.aouraghe@usms.ma"),
            new Prof("Mohamed", "Gouskir", MemberGrade.MCA, "Informatique", "m.gouskir@usms.ma"),
            new Prof("Khalid", "Ounachad", MemberGrade.MCA, "Mathématiques, Informatique et Applications", "k.ounachad@usms.ma"),
            new Prof("Ayoub", "Es.Swidi", MemberGrade.MCA, "Mathématiques -informatique", "a.esswidi@usms.ma"),
            new Prof("Aziz", "Hirri", MemberGrade.MCH, "Chimie et Environnement", "a.hirri@usms.ma"),
            new Prof("Mohammed", "Ennahbaoui", MemberGrade.MCA, "Informatique et sécurité de l'information", "m.ennahbaoui@usms.ma"),
            new Prof("Bahaa Eddine", "Elbaghazaoui", MemberGrade.MCA, "Informatique et intelligence artificielle", "b.elbaghazaoui@usms.ma"),
            new Prof("Ismail", "Ezzaraa", MemberGrade.MCA, "Mécanique et Matériaux", "ismail.ezzaraa@usms.ma"),
            new Prof("Oussama", "Achkari Begdouri", MemberGrade.MCA, "Energétique", "o.achkaribegdouri@usms.ma"),
            new Prof("Abdelfattah", "Hachimi", MemberGrade.MCA, "Langue et littérature française", "a.hachimi@usms.ma"),
            new Prof("Rachid", "Hidki", MemberGrade.MCA, "Mécanique et énergétique", "r.hidki@usms.ma"),
            new Prof("Siham", "Ourouadi", MemberGrade.MCA, "Génie des procédés agro-industriels et environnement", "siham.ourouadi@usms.ma"),
            new Prof("Abdelilah", "Hassoune", MemberGrade.MCA, "Génie Electrique", "a.hassoune@usms.ma"),
            new Prof("Hamza", "Touil", MemberGrade.MCA, "Réseau Informatique", "h.touil@usms.ma"),
            new Prof("Mohamed", "Ohda", MemberGrade.MCA, "Mathématiques Appliquées", "m.ohda@usms.ma"),
            new Prof("Mustapha", "Benoudi", MemberGrade.MCA, "Mathématiques Appliquées", "m.benoudi@usms.ma"),
            new Prof("Youness", "Atifi", MemberGrade.MCA, "GE", "y.atifi@usms.ma"),
            new Prof("Karima", "Mokni", MemberGrade.MCA, "Mathématiques Appliquées", "k.mokni@usms.ma"),
            new Prof("Abdelhadi", "Amahrouch", MemberGrade.MCA, "Informatique ei Intelligence Artificielle", "abdelhadi.amahrouch@usms.ma"),
            new Prof("Abdallah", "Afoukal", MemberGrade.MCA, "Mathématiques Appliquées", null)
    );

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
     * e-mail, the first initial and the last name ("a.afoukal"), lower case, without accents or spaces.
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

    /** The professor of that name, or null. */
    public static Prof prof(String fullName) {
        return ENSA_PROFS.stream().filter(p -> p.fullName().equalsIgnoreCase(fullName)).findFirst().orElse(null);
    }
}
