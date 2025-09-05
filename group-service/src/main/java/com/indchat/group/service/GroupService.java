package com.indchat.group.service;

import com.indchat.group.dto.CreateGroupRequest;
import com.indchat.group.dto.GroupDto;
import com.indchat.group.entity.Group;
import com.indchat.group.entity.GroupMember;
import com.indchat.group.repository.GroupRepository;
import com.indchat.group.repository.GroupMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;

    public GroupService(GroupRepository groupRepository, GroupMemberRepository groupMemberRepository) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    public GroupDto createGroup(CreateGroupRequest request, UUID createdBy) {
        Group group = new Group(request.name(), request.description(), createdBy);
        group = groupRepository.save(group);

        // Add creator as admin
        GroupMember adminMember = new GroupMember(group, createdBy, GroupMember.MemberRole.ADMIN);
        groupMemberRepository.save(adminMember);

        return convertToDto(group);
    }

    public void addMember(UUID groupId, UUID userId, UUID addedBy) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        // Check if user adding is admin
        boolean isAdmin = groupMemberRepository.existsByGroupIdAndUserIdAndRole(
                groupId, addedBy, GroupMember.MemberRole.ADMIN);

        if (!isAdmin) {
            throw new SecurityException("Only admins can add members");
        }

        // Check if user is already a member
        if (groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new IllegalArgumentException("User is already a member");
        }

        GroupMember member = new GroupMember(group, userId, GroupMember.MemberRole.MEMBER);
        groupMemberRepository.save(member);
    }

    public void removeMember(UUID groupId, UUID userId, UUID removedBy) {
        // Check if user removing is admin
        boolean isAdmin = groupMemberRepository.existsByGroupIdAndUserIdAndRole(
                groupId, removedBy, GroupMember.MemberRole.ADMIN);

        if (!isAdmin && !userId.equals(removedBy)) {
            throw new SecurityException("Only admins can remove members or members can leave themselves");
        }

        groupMemberRepository.deleteByGroupIdAndUserId(groupId, userId);
    }

    public List<GroupDto> getUserGroups(UUID userId) {
        List<Group> groups = groupRepository.findByMembersUserId(userId);
        return groups.stream().map(this::convertToDto).toList();
    }

    private GroupDto convertToDto(Group group) {
        return new GroupDto(
                group.getId(),
                group.getName(),
                group.getDescription(),
                group.getAvatarUrl(),
                group.getCreatedBy(),
                group.getCreatedAt(),
                group.getMembers().size()
        );
    }
}
