package com.ensa.labs.recherche.mapper;

import com.ensa.labs.recherche.dto.SocialLinksDTO;
import com.ensa.labs.recherche.bean.SocialLinks;
import com.ensa.labs.recherche.bean.Lab;
import com.ensa.labs.recherche.dto.LabDTO;
import org.springframework.stereotype.Component;


@Component
public class LabMapper {
    private final MemberMapper memberMapper;
    private final ThematiqueRechercheMapper thematiqueRechercheMapper;
    private final AxeRechercheMapper axeRechercheMapper;
    private final EquipmentMapper equipmentMapper;
    private final CompetenceMapper competenceMapper;
    private final DepartmentMapper departmentMapper;
    private final EquipeMapper equipeMapper;
    private final TagMapper tagMapper;

    public LabMapper(MemberMapper memberMapper,
                     ThematiqueRechercheMapper thematiqueRechercheMapper,
                     AxeRechercheMapper axeRechercheMapper,
                     EquipmentMapper equipmentMapper,
                     CompetenceMapper competenceMapper,
                     DepartmentMapper departmentMapper,
                     EquipeMapper equipeMapper,
                     TagMapper tagMapper) {
        this.memberMapper = memberMapper;
        this.thematiqueRechercheMapper = thematiqueRechercheMapper;
        this.axeRechercheMapper = axeRechercheMapper;
        this.equipmentMapper = equipmentMapper;
        this.competenceMapper = competenceMapper;
        this.departmentMapper = departmentMapper;
        this.equipeMapper = equipeMapper;
        this.tagMapper = tagMapper;
    }

    public LabDTO toDto(Lab lab) {
        return new LabDTO(
                lab.getId(),
                lab.getTitleFr(),
                lab.getTitleEn(),
                lab.getShortTitle(),
                lab.getAcronym(),
                lab.getUniversity(),
                lab.getProgram(),
                lab.getAccreditationStart(),
                lab.getAccreditationEnd(),
                lab.getEstablishment(),
                lab.getEmail(),
                lab.getDescription(),
                toSocialLinksDto(lab.getSocialLinks()),
                lab.getDirecteur() != null ? memberMapper.toDto(lab.getDirecteur()) : null,
                lab.getDirecteurAdjoint() != null ? memberMapper.toDto(lab.getDirecteurAdjoint()) : null,
                lab.getMembers().stream().map(memberMapper::toDto).toList(),
                lab.getConseilEnseignants().stream().map(memberMapper::toDto).toList(),
                lab.getRepresentantDoctorants() != null ? memberMapper.toDto(lab.getRepresentantDoctorants()) : null,
                lab.getDomainesRecherche().stream().map(thematiqueRechercheMapper::toDto).toList(),
                lab.getAxesRecherche().stream().map(axeRechercheMapper::toDto).toList(),
                lab.getEquipments().stream().map(equipmentMapper::toDto).toList(),
                lab.getCompetences().stream().map(competenceMapper::toDto).toList(),
                lab.getDepartment() != null ? departmentMapper.toDto(lab.getDepartment()) : null,
                lab.getEquipes().stream().map(equipeMapper::toDto).toList(),
                lab.getTags().stream().map(tagMapper::toDto).toList()
        );
    }

    private static SocialLinksDTO toSocialLinksDto(SocialLinks links) {
        if (links == null) return new SocialLinksDTO(null, null, null, null, null);
        return new SocialLinksDTO(links.getFacebook(), links.getLinkedin(), links.getX(), links.getYoutube(), links.getInstagram());
    }

    /** Blank links are stored as null. */
    public SocialLinks toSocialLinks(SocialLinksDTO dto) {
        if (dto == null) return new SocialLinks();
        return new SocialLinks(blankToNull(dto.facebook()), blankToNull(dto.linkedin()), blankToNull(dto.x()),
                blankToNull(dto.youtube()), blankToNull(dto.instagram()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public Lab toEntity(LabDTO dto) {
        Lab lab = new Lab();
        lab.setId(dto.id());
        lab.setTitleFr(dto.titleFr());
        lab.setTitleEn(dto.titleEn());
        lab.setShortTitle(blankToNull(dto.shortTitle()));
        lab.setAcronym(dto.acronym());
        lab.setUniversity(dto.university());
        lab.setProgram(dto.program());
        lab.setAccreditationStart(dto.accreditationStart());
        lab.setAccreditationEnd(dto.accreditationEnd());
        lab.setEstablishment(dto.establishment());
        lab.setEmail(dto.email());
        lab.setDescription(blankToNull(dto.description()));
        lab.setSocialLinks(toSocialLinks(dto.socialLinks()));
        return lab;
    }
}
