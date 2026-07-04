package com.example.gymmembership.membership;

import com.example.gymmembership.membership.dto.MembershipDetailDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MembershipMapper {

    @Mapping(
            target = "memberName",
            expression = "java(membership.getMember().getFirstName() + \" \" + membership.getMember().getLastName())"
    )
    @Mapping(target = "planName", source = "plan.name")
    MembershipDetailDto toDetailDto(Membership membership);

    List<MembershipDetailDto> toDetailDtos(List<Membership> memberships);
}
