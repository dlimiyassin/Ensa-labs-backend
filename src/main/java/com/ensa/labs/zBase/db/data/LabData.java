package com.ensa.labs.zBase.db.data;

import com.ensa.labs.recherche.bean.enums.CollaborationType;
import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.bean.enums.CollaborationScope;
import com.ensa.labs.recherche.bean.enums.FormationLevel;
import com.ensa.labs.recherche.bean.enums.FormationType;
import com.ensa.labs.recherche.bean.enums.MemberGrade;
import com.ensa.labs.recherche.bean.enums.MemberRoleInLab;
import com.ensa.labs.recherche.bean.enums.ScientificEventType;
import com.ensa.labs.recherche.bean.enums.ThesisStatus;

import java.time.LocalDate;
import java.util.List;

public class LabData {

    /** Social network pages of the seeded labs. */
    public static final java.util.Map<String, com.ensa.labs.recherche.bean.SocialLinks> SOCIAL_LINKS = java.util.Map.of(
            "LaRESI", new com.ensa.labs.recherche.bean.SocialLinks(
                    "https://web.facebook.com/LaRSII.LaRESI",
                    "https://www.linkedin.com/company/larsii/",
                    null, null, null)
    );

    public record EquipeSeed(String name, String responsableFullName, List<String> axesRecherche, List<String> memberFullNames) {}

    public record LabSeed(
            String titleFr,
            String titleEn,
            String acronym,
            String university,
            String program,
            String establishment,
            String email,
            String description,
            int accreditationStartYear,
            int accreditationEndYear,
            String department,
            String directeurFullName,
            String directeurAdjointFullName,
            List<String> demainesRecherche,
            List<String> axesRecherche,
            List<String> conseilEnseignants,
            String representantDoctorants,
            List<EquipeSeed> equipes
    ) {}

    public static final String ACRONYM = "LaRESI";

    public static final List<LabSeed> LABS = List.of(
            new LabSeed(
                    "Laboratoire de Recherche en Sciences de l'Ingénieur et Innovation (LaRSII)",
                    "Laboratory of Research in Engineering Sciences and Innovation (LaRESI)",
                    "LaRESI",
                    "Université Sultan Moulay Slimane",
                    "Programme de Structuration de la Recherche Scientifique",
                    "ENSA BM",
                    "r.allaoui@usms.ma",
                    "Le Laboratoire de recherche en sciences de l'ingénieur et innovation (LaRSII) – Laboratory of Research in Engineering Sciences and Innovation (LaRESI) – a pour vocation de développer des travaux de recherche interdisciplinaires à fort impact, au service de l'innovation technologique, de la durabilité et du développement territorial.",
                    2026,
                    2029,
                    "Informatique",
                    "Rabha Allaoui",
                    "Mohamed El Alaoui",
                    List.of(
                            "Mathématiques – Informatique et Applications",
                            "Physique et Applications",
                            "Optimisation et modélisation avancée",
                            "Analyse de données et Big Data",
                            "Intelligence artificielle et intelligence artificielle générative",
                            "Architecture des systèmes informatiques modernes",
                            "Transformation digitale et e-gouvernance",
                            "Industrie 4.0",
                            "Internet des objets (IoT)",
                            "Robotique et systèmes autonomes",
                            "Smart Grids et automatisation industrielle",
                            "Systèmes intelligents et ingénierie des systèmes avancés",
                            "Agriculture digitale et optimisation agricole par l’IA",
                            "E-learning et pédagogie numérique",
                            "Sciences éducatives et communication scientifique"
                    ),
                    List.of(
                            "Énergie et efficacité énergétique",
                            "Énergies alternatives et renouvelables",
                            "Mobilité électrique",
                            "Physique appliquée",
                            "Physique médicale",
                            "Automatique et automatisme",
                            "Smart Grids et automatisation des systèmes énergétiques",
                            "Dessalement de l’eau et de l’eau de mer",
                            "Propriétés des matériaux",
                            "Modélisation des systèmes énergétiques",
                            "Modélisation numérique et physique des systèmes",
                            "Systèmes d'information et bases de données",
                            "Internet des objets (IoT)",
                            "Apprentissage automatique (machine learning)",
                            "Optimisation des systèmes industriels et techniques",
                            "Mobilité intelligente et innovation urbaine",
                            "Gaming et pédagogie éducative",
                            "Systèmes et réseaux intelligents",
                            "Dessalement de l’eau (modélisation de procédés)",
                            "Cybersécurité, systèmes et réseaux",
                            "Intelligence artificielle et science des données",
                            "Analyse numérique",
                            "Analyse de Fourier, harmonique et équations fonctionnelles",
                            "Big Data et architecture moderne",
                            "Smart Cities",
                            "Technologies d’impression 3D et prototypage rapide",
                            "Transformation digitale",
                            "E-learning et pédagogie numérique",
                            "Métiers du numérique et technologies émergentes"
                    ),
                    // Conseil du laboratoire: the two elected teacher-researchers and the doctoral students' representative
                    List.of("Bahaa Eddine Elbaghazaoui", "Hamza Touil"),
                    "Hajar Abdeljalili",
                    List.of()
            ),
            new LabSeed(
                    "Laboratoire de Recherche en Sciences et Technologies Avancées",
                    "Research Laboratory in Advanced Sciences and Technologies",
                    "LRSTA",
                    "Université Sultan Moulay Slimane",
                    "Programme de Structuration de la Recherche Scientifique",
                    "Ecole Nationale des Sciences Appliquées de Beni Mellal",
                    "soufianebelhouideg@usms.ma",
                    "Le Laboratoire de Recherche en Sciences et Technologies Avancées (LRSTA) – Research Laboratory in Advanced Sciences and Technologies – a pour vocation de mener des recherches appliquées et interdisciplinaires dans les domaines de l'énergie, des matériaux, de l'agroalimentaire et des systèmes intelligents, au service de l'innovation, de la transition écologique et du développement de la région Béni Mellal-Khénifra.",
                    2026,
                    2029,
                    "Informatique",
                    "Soufiane Belhouideg",
                    "Aziz Hirri",
                    List.of(
                            "Physique appliquée et applications industrielles",
                            "Optimisation, modélisation et simulation avancée",
                            "Industrie 4.0 et transformation digitale",
                            "Internet des objets (IoT) et systèmes connectés",
                            "Robotique, mécatronique et systèmes autonomes",
                            "Smart Grids et automatisation industrielle",
                            "Systèmes intelligents et ingénierie des systèmes avancés",
                            "Agriculture digitale et optimisation agricole par l’intelligence artificielle",
                            "Agronomie et gestion durable des ressources naturelles",
                            "Biotechnologies microbiennes appliquées à l’agriculture et à l’agroalimentaire",
                            "Valorisation des plantes aromatiques et médicinales",
                            "Étude et valorisation des microorganismes des biotopes marocains",
                            "Aliments fonctionnels, nutrition et santé",
                            "Sciences des arômes, formulation et évaluation sensorielle des produits alimentaires",
                            "Astronomie et astrophysique",
                            "Chimiométrie et agroalimentaire"
                    ),
                    List.of(),
                    // Conseil du laboratoire: the two elected teacher-researchers and the doctoral students' representative
                    List.of("Taj Eddine Khalili", "Salwa Tsouli Sarhir"),
                    "Abderrazzak Ait Ouaddi",
                    List.of(
                            new EquipeSeed(
                                    "Equipe de Recherche en Ingénierie des systèmes avancés et Energies (ASEE)",
                                    "Taj Eddine Khalili",
                                    List.of(
                                            "Énergie et efficacité énergétique",
                                            "Énergies alternatives et renouvelables",
                                            "Hydrogène vert",
                                            "Mobilité électrique",
                                            "Optimisation du stockage d’énergie",
                                            "Physique appliquée",
                                            "Physique médicale",
                                            "Automatique et automatisme",
                                            "Smart Grids et automatisation des systèmes énergétiques",
                                            "Dessalement de l’eau et de l’eau de mer",
                                            "Propriétés des matériaux",
                                            "Modélisation des systèmes énergétiques",
                                            "Étude de l’atmosphère et météorologie régionale",
                                            "Caractérisation des sites astronomiques"
                                    ),
                                    List.of(
                                            "Taj Eddine Khalili",
                                            "Soufiane Belhouideg",
                                            "Mostapha Oulcaid",
                                            "Abdelhak Ouzguid"
                                            // "Mohamed Sabil", "Mohamed Kaab", "Ismail Ezzaraa", "Soukaina Essaghir"
                                    )
                            ),
                            new EquipeSeed(
                                    "Equipe Agri Food Technologie and Smart System (AFTSS)",
                                    "Salwa Tsouli Sarhir",
                                    List.of(
                                            "Agriculture digitale et durable",
                                            "Robotique et IA pour l’optimisation agricole",
                                            "Biotechnologie appliquée à l’agriculture",
                                            "Dessalement de l’eau pour usage agricole",
                                            "Biotechnologies microbiennes",
                                            "Agroalimentaire et technologies de transformation alimentaire",
                                            "Biochimie et microbiologie",
                                            "Nutrition et santé",
                                            "Sécurité alimentaire",
                                            "Science des arômes et évaluation sensorielle",
                                            "Assurance qualité et management dans l’agroalimentaire",
                                            "Valorisation des plantes aromatiques et médicinales",
                                            "Capteurs et IoT pour l’agriculture intelligente"
                                    ),
                                    List.of(
                                            "Salwa Tsouli Sarhir",
                                            "Aziz Hirri",
                                            "Abderrazzak Ait Ouaddi"
                                            // "Siham Ourouadi", "Yahya Rokni", "Ayoub Hallouti"
                                    )
                            )
                    )
            )
    );

    private static final MemberAssociationType PERMANENT = MemberAssociationType.PERMANENT;
    private static final MemberAssociationType ASSOCIATED = MemberAssociationType.ASSOCIATED;
    private static final MemberAssociationType DOCTORANT = MemberAssociationType.DOCTORANT;
    private static final MemberAssociationType ADMINISTRATIF = MemberAssociationType.ADMINISTRATIF;
    private static final MemberRoleInLab MEMBER = MemberRoleInLab.MEMBER;

    /**
     * Seeded members, kept short on purpose: per lab the director, two permanent members (one is the
     * deputy), the two teacher-researchers elected to the council, two associated members, the
     * doctoral students and one administrative member. The other members are kept below as comments.
     * E-mails follow "first letter of the first name" + "." + "last name" + "@usms.ma".
     */
    public static final List<MemberData> MAIN_MEMBERS = List.of(
            // ---------------- LaRESI ----------------
            new MemberData("Rabha", "Allaoui", MemberGrade.PES, "Informatique", "ENSA BM", "r.allaoui@usms.ma", MemberRoleInLab.DIRECTEUR, PERMANENT, null, "LaRESI"),
            new MemberData("Mohamed", "El Alaoui", MemberGrade.MCA, "Génie Industriel", "ENSA BM", "m.elalaoui@usms.ma", MemberRoleInLab.DIRECTEUR_ADJOINT, PERMANENT, null, "LaRESI"),
            new MemberData("Hamid", "Sadiki", MemberGrade.MCA, "Mathématique", "ENSA BM", "h.sadiki@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            new MemberData("Bahaa Eddine", "Elbaghazaoui", MemberGrade.MCA, "Informatique et intelligence artificielle", "ENSA BM", "b.elbaghazaoui@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            new MemberData("Hamza", "Touil", MemberGrade.MCA, "Informatique et systèmes embarqués", "ENSA BM", "h.touil@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            new MemberData("Hamid", "Ouanan", MemberGrade.MCH, "Génie informatique", "ENSA BM", "h.ouanan@usms.ma", MEMBER, ASSOCIATED, null, "LaRESI"),
            new MemberData("Khalid", "Ounachad", MemberGrade.MCA, "Informatique", "ENSA BM", "k.ounachad@usms.ma", MEMBER, ASSOCIATED, null, "LaRESI"),
            new MemberData("Hajar", "Abdeljalili", MemberGrade.DOCTORANT, "Intelligence artificielle", "ENSA BM", "h.abdeljalili@usms.ma", MEMBER, DOCTORANT, "Rabha Allaoui", "LaRESI"),
            new MemberData("Abdelaati", "Bourzik", MemberGrade.DOCTORANT, "Mathématiques appliquées", "ENSA BM", "a.bourzik@usms.ma", MEMBER, DOCTORANT, "Hamid Sadiki", "LaRESI"),
            new MemberData("Nadia", "El Idrissi", MemberGrade.ADMINISTRATIF, "Gestion administrative du laboratoire", "ENSA BM", "n.elidrissi@usms.ma", MEMBER, ADMINISTRATIF, null, "LaRESI"),
            // new MemberData("Rachid", "Hidki", MemberGrade.MCA, "Mécanique et énergétique", "ENSA BM", "r.hidki@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Abdelilah", "Hassoune", MemberGrade.MCA, "Génie Electrique", "ENSA BM", "a.hassoune@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Oussama", "Achkari Begdouri", MemberGrade.MCA, "Energétique", "ENSA BM", "o.achkaribegdouri@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Ibtissam", "Aouraghe", MemberGrade.MCA, "Informatique et Systèmes Intelligents", "ENSA BM", "i.aouraghe@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Ayoub", "Esswidi", MemberGrade.MCA, "Mathématiques - informatique", "ENSA BM", "a.esswidi@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Mohamed", "Gouskir", MemberGrade.MCA, "Informatique", "ENSA BM", "m.gouskir@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Mohamed", "Ennahbaoui", MemberGrade.MCA, "Informatique et sécurité de l'information", "ENSA BM", "m.ennahbaoui@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Mohamed", "Bouaouid", MemberGrade.MCA, "Mathématique", "ENSA BM", "m.bouaouid@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Idris", "Bakhadach", MemberGrade.MCA, "Mathématique", "ENSA BM", "i.bakhadach@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Belaid", "Bouikhalene", MemberGrade.PES, "Mathématiques - Informatique", "ENSA BM", "b.bouikhalene@usms.ma", MEMBER, PERMANENT, null, "LaRESI"),
            // new MemberData("Abdelfattah", "Hachimi", MemberGrade.MCA, "Langue et littérature française", "ENSA BM", "a.hachimi@usms.ma", MEMBER, ASSOCIATED, null, "LaRESI"),
            // new MemberData("Adil", "Tannouch", MemberGrade.MCH, "Systèmes Embarquées et Intelligence Artificielle Mécatronique", "EST BM", "a.tannouch@usms.ma", MEMBER, ASSOCIATED, null, "LaRESI"),
            // Former PhD students of Pr. Bouikhalene: Mohamed Amine Nebri, Karim Farhat, Meriem Debbagh, Maryem Ouchella

            // ---------------- LRSTA ----------------
            new MemberData("Soufiane", "Belhouideg", MemberGrade.MCH, "Mécanique et Matériaux", "ENSA BM", "s.belhouideg@usms.ma", MemberRoleInLab.DIRECTEUR, PERMANENT, null, "LRSTA"),
            new MemberData("Aziz", "Hirri", MemberGrade.MCH, "Chimie et Environnement", "ENSA BM", "a.hirri@usms.ma", MemberRoleInLab.DIRECTEUR_ADJOINT, PERMANENT, null, "LRSTA"),
            new MemberData("Mostapha", "Oulcaid", MemberGrade.MCA, "Génie Electrique - Energies renouvelables", "ENSA BM", "m.oulcaid@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            new MemberData("Taj Eddine", "Khalili", MemberGrade.MCH, "Génie électrique et énergies renouvelables", "ENSA BM", "t.khalili@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            new MemberData("Salwa", "Tsouli Sarhir", MemberGrade.MCA, "Biochimie et Biotechnologie", "ENSA BM", "s.tsoulisarhir@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            new MemberData("Hasna", "Chakir", MemberGrade.MCA, "Langue, littérature et art en anglais", "ENSA BM", "h.chakir@usms.ma", MEMBER, ASSOCIATED, null, "LRSTA"),
            new MemberData("Karim", "Lahlou", MemberGrade.MCA, "Physique des matériaux", "FST Béni Mellal", "k.lahlou@usms.ma", MEMBER, ASSOCIATED, null, "LRSTA"),
            new MemberData("Abderrazzak", "Ait Ouaddi", MemberGrade.DOCTORANT, "Mécanique et matériaux", "ENSA BM", "a.aitouaddi@usms.ma", MEMBER, DOCTORANT, "Soufiane Belhouideg", "LRSTA"),
            new MemberData("Abdelhak", "Ouzguid", MemberGrade.DOCTORANT, "Énergies renouvelables", "ENSA BM", "a.ouzguid@usms.ma", MEMBER, DOCTORANT, "Soufiane Belhouideg", "LRSTA"),
            new MemberData("Samira", "Bennani", MemberGrade.ADMINISTRATIF, "Gestion administrative du laboratoire", "ENSA BM", "s.bennani@usms.ma", MEMBER, ADMINISTRATIF, null, "LRSTA")
            // new MemberData("Mohamed", "Sabil", MemberGrade.MCA, "Astrophysique", "ENSA BM", "m.sabil@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            // new MemberData("Mohamed", "Kaab", MemberGrade.MCA, "Astrophysique", "ENSA BM", "m.kaab@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            // new MemberData("Ismail", "Ezzaraa", MemberGrade.MCA, "Mécanique et Matériaux", "ENSA BM", "i.ezzaraa@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            // new MemberData("Soukaina", "Essaghir", MemberGrade.MCA, "Génie Electrique - Energie renouvelables", "ENSA BM", "s.essaghir@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            // new MemberData("Siham", "Ourouadi", MemberGrade.MCA, "Génie des procédés agro-industriels et environnement", "ENSA BM", "s.ourouadi@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            // new MemberData("Yahya", "Rokni", MemberGrade.MCA, "Microbiologie, Biochimie et Biotechnologie", "ENSA BM", "y.rokni@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            // new MemberData("Ayoub", "Hallouti", MemberGrade.MCA, "Biotechnologie et developpement durable", "ENSA BM", "a.hallouti@usms.ma", MEMBER, PERMANENT, null, "LRSTA"),
            // Doctoral student of Pr. Belhouideg not seeded: Younes Moqine
    );

    // ================= COMPETENCES =================
    public static final List<String> COMPETENCES_SCIENTIFIC = List.of(
            "Modélisation mathématique",
            "Simulation numérique"
    );

    public static final List<String> COMPETENCES_TECH = List.of(
            "Développement de solutions smart cities"
    );

    public static final List<String> COMPETENCES_SECTOR = List.of(
            "Agriculture numérique"
    );

    public static final List<String> COMPETENCES_INNOVATION = List.of(
            "Conception de projets collaboratifs R&D"
    );

    public static final List<String> EQUIP_LAB = List.of();

    public static final List<String> EQUIP_UNIV = List.of(
            "Centre d'analyse de l'université"
    );

    public static final List<String> EQUIP_SHARED = List.of(
            "Chromatographie en phase gazeuse",
            "Imprimante 3D technologie FDM"
    );

    public static final List<String> EQUIP_IT = List.of(
            "Matériel de conception MOOCs"
    );

    public static final List<CollabData> COLLAB_LRSTA = List.of(
            new CollabData("COSUMAR", "Oulad Ayyad - Beni Mellal", "Agro-alimentaire, Energie renouvelable, Mesures physiques", "Stages de recherche", CollaborationScope.REGIONAL, CollaborationType.INDUSTRIAL),
            new CollabData("OCP", "Khouribga", "Energie renouvelable, Informatique industrielle", "Stages de recherche", CollaborationScope.REGIONAL, CollaborationType.INDUSTRIAL),
            new CollabData("INRA", "Tadla", "Agriculture, IA", "Stages de recherche", CollaborationScope.REGIONAL, CollaborationType.INDUSTRIAL),
            new CollabData("FST Marrakech", null, "Mécanique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL, CollaborationType.ACADEMIC),
            new CollabData("Ecole Mohammadia d'Ingenieurs", "Mohammed V University in Rabat", "Mécanique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FS El Jadida", null, "Physique des matériaux", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("ENSA Kenitra", null, "Matériaux, Informatique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FSSM Marrakech", null, "Informatique, Mécanique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FS Agadir", null, "Physique des matériaux", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FS Rabat", null, "Informatique, Mécanique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FST Béni Mellal", null, "Agroalimentaire, Biotechnologie microbienne", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FSO Oujda", null, "Agroalimentaire, Biotechnologie microbienne", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FST Mohammadia", null, "Agroalimentaire, Biotechnologie microbienne", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("EST Fes", null, "Biotechnologie, agroalimentaire, santé", "Recherche scientifique – Encadrement commun", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FMP Casablanca", null, "Chimie analytique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Université Savoie Mont Blanc", "Polytech Annecy Chambéry", "Informatique, Matériaux, Mécatronique, Mécanique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("King Fahd University of Petroleum and Minerals", "Saudi Arabia", "Matériaux, Mécanique", "Recherche scientifique", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Istanbul University Cerrahpasa", "Turkey", "Environnement, Physique, Matériaux", "Recherche scientifique", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("École supérieure d’ingénieurs en agroalimentaire de Bretagne", "France", "Agroalimentaire, Biotechnologie microbienne", "Recherche scientifique – Encadrement", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Université du Littoral-Côte d'Opale", "France", "Agroalimentaire, Informatique, Mécatronique", "Recherche scientifique – Encadrement", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Université de Nantes", "France", "Informatique, Génie civil, Calcul de structure", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Université Inonu", "Malatya, Turquie", "Génie alimentaire", "Recherche scientifique", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC)
    );

    public static final List<CollabData> COLLAB_LARESI = List.of(
            new CollabData("COSUMAR", "Oulad Ayyad - Beni Mellal", "Agro-alimentaire, Energie renouvelable, Mesures physiques", "Stages de recherche", CollaborationScope.REGIONAL,CollaborationType.INDUSTRIAL),
            new CollabData("OCP", "Khouribga", "Energie renouvelable, Informatique industrielle", "Stages de recherche", CollaborationScope.REGIONAL,CollaborationType.INDUSTRIAL),
            new CollabData("INRA", "Tadla", "Agriculture, IA", "Stages de recherche", CollaborationScope.REGIONAL,CollaborationType.INDUSTRIAL),
            new CollabData("FST Marrakech", null, "Mécanique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Ecole Mohammadia d'Ingenieurs", "Mohammed V University in Rabat", "Mécanique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FS El Jadida", null, "Physique des matériaux", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("ENSA Kenitra", null, "Matériaux, Informatique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FSSM Marrakech", null, "Informatique, Mécanique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FS Agadir", null, "Physique des matériaux", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("FS Rabat", null, "Informatique, Mécanique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("ENSA Khouribga", null, "Informatique, Génie électrique, énergétique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.NATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Université Savoie Mont Blanc", "Polytech Annecy Chambéry", "Informatique, Matériaux, Mécatronique, Mécanique", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("King Fahd University of Petroleum and Minerals", "Saudi Arabia", "Matériaux, Mécanique", "Recherche scientifique", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Istanbul University Cerrahpasa", "Turkey", "Environnement, Physique, Matériaux", "Recherche scientifique", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC),
            new CollabData("Université de Nantes", "France", "Informatique, Génie civil, Calcul de structure", "Recherche scientifique – Encadrement commun de thèses", CollaborationScope.INTERNATIONAL,CollaborationType.ACADEMIC)
    );

    // ================= PRODUCTION =================
    // The two articles come from the previous data; the other records are examples showing each kind
    // of production on the site: replace or remove them before going live.

    public static final List<PublicationData> PUBLICATIONS = List.of(
            PublicationData.article("LaRESI", "Predicting the next word using the Markov chain model", 2023,
                    List.of("Bahaa Eddine Elbaghazaoui"), "The Journal of Supercomputing", null, null, null, null,
                    "10.1007/s11227-023-05125-2"),
            PublicationData.article("LRSTA", "Building-integrated passive and renewable solar technologies", 2024,
                    List.of("Y. Elaouzy", "A. El Fadar"), "Sustainable Energy Technologies and Assessments", null, null, null, null, null),
            PublicationData.book("LaRESI", "Introduction à l'intelligence artificielle appliquée", 2025,
                    List.of("Rabha Allaoui", "Hamza Touil"), "Éditions Universitaires", 240, "978-9954-0-0000-0", null),
            PublicationData.chapter("LaRESI", "Deep learning pour la détection d'anomalies dans les réseaux industriels", 2024,
                    List.of("Hamza Touil", "Hajar Abdeljalili", "Rabha Allaoui"),
                    "International Conference on Intelligent Systems and Advanced Computing", "112", "121", null),
            PublicationData.chapter("LRSTA", "Optimisation énergétique des serres agricoles par capteurs connectés", 2025,
                    List.of("Taj Eddine Khalili", "Abdelhak Ouzguid"),
                    "Smart Agriculture and Renewable Energy", "45", "58", null)
    );

    public static final List<ThesisData> THESES = List.of(
            new ThesisData("LaRESI", "Elhoucine Ouassam", "Méthodes heuristiques et intelligence artificielle",
                    "Pr. Belaid Bouikhalene", ThesisStatus.DEFENDED, 2019, LocalDate.of(2024, 7, 12)),
            new ThesisData("LaRESI", "Hajar Abdeljalili", "Apprentissage profond pour la détection d'anomalies dans les systèmes industriels",
                    "Pr. Rabha Allaoui", ThesisStatus.ONGOING, 2023, null),
            new ThesisData("LaRESI", "Abdelaati Bourzik", "Modélisation mathématique et optimisation des réseaux de transport",
                    "Pr. Hamid Sadiki", ThesisStatus.ONGOING, 2022, null),
            new ThesisData("LRSTA", "Abderrazzak Ait Ouaddi", "Caractérisation mécanique des matériaux composites biosourcés",
                    "Pr. Soufiane Belhouideg", ThesisStatus.ONGOING, 2022, null),
            new ThesisData("LRSTA", "Abdelhak Ouzguid", "Stockage de l'énergie solaire pour l'irrigation agricole",
                    "Pr. Soufiane Belhouideg", ThesisStatus.ONGOING, 2023, null)
    );

    public static final List<EventData> EVENTS = List.of(
            new EventData("LaRESI", "Journée doctorale du LaRESI", ScientificEventType.DOCTORAL_DAY,
                    LocalDate.of(2026, 3, 18), null, "ENSA Béni Mellal", "LaRESI",
                    "Les doctorants du laboratoire présentent l'avancement de leurs thèses devant les encadrants et les partenaires."),
            new EventData("LaRESI", "Workshop : apprentissage profond appliqué", ScientificEventType.WORKSHOP,
                    LocalDate.of(2026, 5, 6), LocalDate.of(2026, 5, 7), "ENSA Béni Mellal", "Hamza Touil, Bahaa Eddine Elbaghazaoui",
                    "Ateliers pratiques destinés aux doctorants et aux étudiants de master."),
            new EventData("LRSTA", "Séminaire : énergies renouvelables et agriculture durable", ScientificEventType.SEMINAR,
                    LocalDate.of(2026, 4, 22), null, "ENSA Béni Mellal", "LRSTA",
                    "Séminaire sur les applications des énergies renouvelables au secteur agricole de la région.")
    );

    /** LaRESI points to the school's master programmes, whose page holds the programme and registration. */
    public static final List<FormationData> FORMATIONS = List.of(
            new FormationData("LaRESI", "Masters de l'ENSA Béni Mellal", FormationType.FORMATION_INITIALE, FormationLevel.MASTER,
                    null, "2 ans", "Programme des masters de l'École Nationale des Sciences Appliquées de Béni Mellal et préinscription en ligne.",
                    "https://ensabm.usms.ac.ma/preinscription-master/programme-master"),
            new FormationData("LRSTA", "Énergies renouvelables et efficacité énergétique", FormationType.FORMATION_INITIALE, FormationLevel.MASTER,
                    "Énergies renouvelables", "2 ans", "Formation adossée au laboratoire couvrant le solaire, l'éolien, le stockage et l'efficacité énergétique.", null)
    );
}
