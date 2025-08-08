package Com.LibrarySystem.DTO;

import org.springframework.stereotype.Component;
import Com.LibrarySystem.Model.MemberEntity;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MemberConverter {
    public static MemberDTO prepareMemberDTO(MemberEntity memberEntity) {
        if (memberEntity == null) {
            return null;
        }

        MemberDTO memberDTO = new MemberDTO();
        memberDTO.setMemberId(memberEntity.getMemberId());
        memberDTO.setMemberIdentity(memberEntity.getMemberIdentity());
        memberDTO.setMemberName(memberEntity.getMemberName());
        memberDTO.setMemberShipStartDate(memberEntity.getMemberShipStartDate());
        memberDTO.setMemberShipEndDate(memberEntity.getMemberShipEndDate());
        memberDTO.setMemberShipStatus(memberEntity.getMemberShipStatus());
        memberDTO.setMemberaddress(memberEntity.getMemberaddress());
        memberDTO.setMemberMobileNumber(memberEntity.getMemberMobileNumber());
        memberDTO.setMemberWorkStatus(memberEntity.getMemberWorkStatus());
        memberDTO.setMemberEmail(memberEntity.getMemberEmail());

        return memberDTO;
    }
    public static List<MemberDTO> prepareMemberDTO(List<MemberEntity> memberEntities) {
        if (memberEntities == null || memberEntities.isEmpty()) {
            return null;
        }

        return memberEntities.stream()
                             .map(MemberConverter::prepareMemberDTO)
                             .collect(Collectors.toList());
    }
    public static MemberEntity prepareMemberModel(MemberDTO memberDTO) {
        if (memberDTO == null) {
            return null;
        }

        MemberEntity memberEntity = new MemberEntity();
        memberEntity.setMemberId(memberDTO.getMemberId());
        memberEntity.setMemberIdentity(memberDTO.getMemberIdentity());
        memberEntity.setMemberName(memberDTO.getMemberName());
        memberEntity.setMemberShipStartDate(memberDTO.getMemberShipStartDate());
        memberEntity.setMemberShipEndDate(memberDTO.getMemberShipEndDate());
        memberEntity.setMemberShipStatus(memberDTO.getMemberShipStatus());
        memberEntity.setMemberaddress(memberDTO.getMemberaddress());
        memberEntity.setMemberMobileNumber(memberDTO.getMemberMobileNumber());
        memberEntity.setMemberWorkStatus(memberDTO.getMemberWorkStatus());
        memberEntity.setMemberEmail(memberDTO.getMemberEmail());

        return memberEntity;
    }
    public static List<MemberEntity> prepareMemberModel(List<MemberDTO> memberDTOs) {
        if (memberDTOs == null || memberDTOs.isEmpty()) {
            return null;
        }

        return memberDTOs.stream()
                         .map(MemberConverter::prepareMemberModel)
                         .collect(Collectors.toList());
    }
}
