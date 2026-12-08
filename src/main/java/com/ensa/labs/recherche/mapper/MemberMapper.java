package com.ensa.labs.recherche.mapper;

import com.ensa.labs.recherche.bean.Member;
import com.ensa.labs.recherche.bean.enums.MemberAssociationType;
import com.ensa.labs.recherche.dao.MemberRepository;
import com.ensa.labs.recherche.dto.MemberDTO;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class MemberMapper {

    private final MemberRepository memberRepository;

    public MemberMapper(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public MemberDTO toDto(Member member) {
        Member encadrant = member.getEncadrant();
        return new MemberDTO(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getGrade(),
                member.getSpeciality(),
                member.getEstablishment(),
                member.getEmail(),
                member.getAssociationType(),
                member.getRoleInLab(),
                encadrant != null ? encadrant.getId() : null,
                encadrant != null ? fullName(encadrant) : null,
                doctorantsOf(member),
                member.getLab() != null ? member.getLab().getAcronym() : null,
                member.getUser() != null ? member.getUser().getId() : null,
                member.getImage());
    }

    /** Copies the editable fields; the lab, the supervisor and the account are set by the service. */
    public Member toEntity(MemberDTO dto) {
        Member member = new Member();
        member.setId(dto.id());
        member.setFirstName(dto.firstName());
        member.setLastName(dto.lastName());
        member.setGrade(dto.grade());
        member.setSpeciality(dto.speciality());
        member.setEstablishment(dto.establishment());
        member.setEmail(blankToNull(dto.email()));
        if (dto.associationType() != null) {
            member.setAssociationType(dto.associationType());
        }
        if (dto.roleInLab() != null) {
            member.setRoleInLab(dto.roleInLab());
        }
        member.setImage(dto.image());
        return member;
    }

    public static String fullName(Member member) {
        return (member.getFirstName() + " " + member.getLastName()).trim();
    }

    private List<String> doctorantsOf(Member member) {
        if (member.getId() == null || member.getAssociationType() == MemberAssociationType.DOCTORANT) {
            return List.of();
        }
        return memberRepository.findByEncadrantId(member.getId()).stream()
                .map(MemberMapper::fullName)
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
