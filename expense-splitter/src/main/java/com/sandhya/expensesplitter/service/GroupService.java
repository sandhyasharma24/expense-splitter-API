package com.sandhya.expensesplitter.service;

import com.sandhya.expensesplitter.dto.request.AddMemberRequest;
import com.sandhya.expensesplitter.dto.request.CreateGroupRequest;
import com.sandhya.expensesplitter.dto.response.GroupResponse;
import com.sandhya.expensesplitter.entity.ExpenseGroup;
import com.sandhya.expensesplitter.entity.GroupMember;
import com.sandhya.expensesplitter.entity.User;
import com.sandhya.expensesplitter.exception.BadRequestException;
import com.sandhya.expensesplitter.exception.ResourceNotFoundException;
import com.sandhya.expensesplitter.exception.UnauthorizedException;
import com.sandhya.expensesplitter.repository.GroupMemberRepository;
import com.sandhya.expensesplitter.repository.GroupRepository;
import com.sandhya.expensesplitter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    public GroupResponse createGroup(CreateGroupRequest request, User currentUser) {
        ExpenseGroup group = ExpenseGroup.builder()
                .name(request.getName())
                .description(request.getDescription())
                .createdBy(currentUser)
                .build();

        groupRepository.save(group);

        // Creator automatically becomes ADMIN member
        GroupMember adminMember = GroupMember.builder()
                .group(group)
                .user(currentUser)
                .role(GroupMember.Role.ADMIN)
                .build();

        groupMemberRepository.save(adminMember);

        return mapToResponse(group);
    }

    public List<GroupResponse> getMyGroups(User currentUser) {
        return groupRepository.findGroupsByUserId(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public GroupResponse getGroup(Long groupId, User currentUser) {
        ExpenseGroup group = findGroupOrThrow(groupId);
        assertMember(groupId, currentUser.getId());
        return mapToResponse(group);
    }

    @Transactional
    public GroupResponse addMember(Long groupId, AddMemberRequest request, User currentUser) {
        ExpenseGroup group = findGroupOrThrow(groupId);

        // Only ADMIN can add members
        GroupMember requester = groupMemberRepository
                .findByGroupIdAndUserId(groupId, currentUser.getId())
                .orElseThrow(() -> new UnauthorizedException("You are not in this group"));

        if (requester.getRole() != GroupMember.Role.ADMIN) {
            throw new UnauthorizedException("Only admins can add members");
        }

        User newMember = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No user found with email: " + request.getEmail()));

        if (groupMemberRepository.existsByGroupIdAndUserId(groupId, newMember.getId())) {
            throw new BadRequestException("User is already in this group");
        }

        GroupMember member = GroupMember.builder()
                .group(group)
                .user(newMember)
                .role(GroupMember.Role.MEMBER)
                .build();

        groupMemberRepository.save(member);
        return mapToResponse(group);
    }

    // Helper: load group or throw 404
    public ExpenseGroup findGroupOrThrow(Long groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + groupId));
    }

    // Helper: verify user is in the group
    public void assertMember(Long groupId, Long userId) {
        if (!groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new UnauthorizedException("You are not a member of this group");
        }
    }

    private GroupResponse mapToResponse(ExpenseGroup group) {
        List<GroupResponse.MemberResponse> members = groupMemberRepository
                .findByGroupId(group.getId())
                .stream()
                .map(m -> GroupResponse.MemberResponse.builder()
                        .userId(m.getUser().getId())
                        .name(m.getUser().getName())
                        .email(m.getUser().getEmail())
                        .role(m.getRole().name())
                        .build())
                .collect(Collectors.toList());

        return GroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .createdBy(group.getCreatedBy().getName())
                .createdAt(group.getCreatedAt())
                .members(members)
                .build();
    }
}
