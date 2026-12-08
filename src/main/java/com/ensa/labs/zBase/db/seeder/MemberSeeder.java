package com.ensa.labs.zBase.db.seeder;

import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.dao.MemberRepository;
import com.ensa.labs.zBase.db.data.LabData;
import com.ensa.labs.zBase.db.data.MemberData;
import com.ensa.labs.zBase.security.bean.Role;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class MemberSeeder {

    private final MemberRepository memberRepository;
    private final UserSeeder userSeeder;

    public MemberSeeder(MemberRepository memberRepository, UserSeeder userSeeder) {
        this.memberRepository = memberRepository;
        this.userSeeder = userSeeder;
    }

    /**
     * Creates the seeded members (with their login account when they have one), then links each
     * doctoral student to its supervisor. The lab is set later by the LabSeeder.
     *
     * @return the members keyed by "First Last"
     */
    public Map<String, Member> seed(Map<String, Role> roles) {
        Map<String, Member> members = new LinkedHashMap<>();
        for (MemberData data : LabData.MAIN_MEMBERS) {
            Member member = new Member();
            member.setFirstName(data.firstName());
            member.setLastName(data.lastName());
            member.setGrade(data.grade());
            member.setSpeciality(data.speciality());
            member.setEstablishment(data.establishment());
            member.setEmail(data.email());
            member.setRoleInLab(data.memberRoleInLab());
            member.setAssociationType(data.associationType());
            if (data.hasAccount()) {
                member.setUser(userSeeder.createAccount(data, roles));
            }
            members.put(data.fullName(), memberRepository.save(member));
        }
        for (MemberData data : LabData.MAIN_MEMBERS) {
            if (data.encadrantFullName() == null) continue;
            Member encadrant = members.get(data.encadrantFullName());
            if (encadrant == null) {
                throw new IllegalStateException("Unknown supervisor " + data.encadrantFullName() + " for " + data.fullName());
            }
            Member doctorant = members.get(data.fullName());
            doctorant.setEncadrant(encadrant);
            memberRepository.save(doctorant);
        }
        return members;
    }
}
