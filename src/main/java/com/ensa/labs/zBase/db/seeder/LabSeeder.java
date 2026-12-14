package com.ensa.labs.zBase.db.seeder;

import com.ensa.labs.recherche.bean.Department;
import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.dao.DepartmentRepository;
import com.ensa.labs.recherche.dao.LabRepository;
import com.ensa.labs.recherche.dao.MemberRepository;
import com.ensa.labs.recherche.service.LeadershipEligibility;
import com.ensa.labs.zBase.db.data.LabData;
import com.ensa.labs.zBase.db.data.MemberData;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class LabSeeder {

    private final LabRepository labRepository;
    private final MemberRepository memberRepository;
    private final DepartmentRepository departmentRepository;

    public LabSeeder(LabRepository labRepository, MemberRepository memberRepository, DepartmentRepository departmentRepository) {
        this.labRepository = labRepository;
        this.memberRepository = memberRepository;
        this.departmentRepository = departmentRepository;
    }

    public List<Lab> seed() {
        List<Member> allMembers = memberRepository.findAll();

        return LabData.LABS.stream()
                .map(seed -> upsertLab(seed, allMembers))
                .collect(Collectors.toList());
    }

    private Lab upsertLab(LabData.LabSeed seed, List<Member> allMembers) {
        Lab lab = labRepository.findByAcronym(seed.acronym()).orElseGet(Lab::new);

        lab.setTitleFr(seed.titleFr());
        lab.setTitleEn(seed.titleEn());
        lab.setAcronym(seed.acronym());
        lab.setUniversity(seed.university());
        lab.setProgram(seed.program());
        lab.setEstablishment(seed.establishment());
        lab.setEmail(seed.email());
        lab.setDescription(seed.description());
        lab.setSocialLinks(LabData.SOCIAL_LINKS.getOrDefault(seed.acronym(), new com.ensa.labs.recherche.bean.SocialLinks()));
        lab.setAccreditationStart(LocalDate.of(seed.accreditationStartYear(), 1, 1));
        lab.setAccreditationEnd(LocalDate.of(seed.accreditationEndYear(), 12, 31));

        Department department = departmentRepository.findByName(seed.department())
                .orElseGet(() -> {
                    Department d = new Department();
                    d.setName(seed.department());
                    return departmentRepository.save(d);
                });
        lab.setDepartment(department);

        Member directeur = findByFullName(allMembers, seed.directeurFullName());
        Member directeurAdjoint = findByFullName(allMembers, seed.directeurAdjointFullName());

        Set<Member> members = allMembers.stream()
                .filter(m -> seed.acronym().equalsIgnoreCase(resolveMemberLabAcronym(m)))
                .collect(Collectors.toSet());
        lab.setMembers(members);

        lab.setConseilEnseignants(new java.util.ArrayList<>(seed.conseilEnseignants().stream()
                .map(name -> required(allMembers, name))
                .toList()));
        lab.setRepresentantDoctorants(seed.representantDoctorants() == null ? null : required(allMembers, seed.representantDoctorants()));

        Lab savedLab = labRepository.save(lab);

        members.forEach(m -> m.setLab(savedLab));
        memberRepository.saveAll(new HashSet<>(members));

        LeadershipEligibility.validateDirectors(savedLab, directeur, directeurAdjoint);
        savedLab.setDirecteur(directeur);
        savedLab.setDirecteurAdjoint(directeurAdjoint);
        return savedLab;
    }

    private String resolveMemberLabAcronym(Member member) {
        return LabData.MAIN_MEMBERS.stream()
                .filter(d -> d.firstName().equals(member.getFirstName()) && d.lastName().equals(member.getLastName()))
                .map(MemberData::labAcronym)
                .findFirst()
                .orElse("");
    }

    private Member required(List<Member> members, String fullName) {
        Member member = findByFullName(members, fullName);
        if (member == null) {
            throw new IllegalStateException("Unknown member in the lab seed: " + fullName);
        }
        return member;
    }

    private Member findByFullName(List<Member> members, String fullName) {
        String normalized = normalize(fullName);
        return members.stream()
                .filter(m -> normalize(m.getFirstName() + " " + m.getLastName()).equals(normalized))
                .findFirst()
                .orElse(null);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
