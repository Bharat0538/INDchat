package com.indchat.group.controller;

import com.indchat.group.dto.CreateGroupRequest;
import com.indchat.group.dto.GroupDto;
import com.indchat.group.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public ResponseEntity<GroupDto> createGroup(@RequestBody CreateGroupRequest request,
                                               @RequestHeader("X-User-Id") UUID userId) {
        GroupDto group = groupService.createGroup(request, userId);
        return ResponseEntity.ok(group);
    }

    @PostMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Void> addMember(@PathVariable UUID groupId,
                                         @PathVariable UUID userId,
                                         @RequestHeader("X-User-Id") UUID addedBy) {
        groupService.addMember(groupId, userId, addedBy);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable UUID groupId,
                                            @PathVariable UUID userId,
                                            @RequestHeader("X-User-Id") UUID removedBy) {
        groupService.removeMember(groupId, userId, removedBy);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-groups")
    public ResponseEntity<List<GroupDto>> getUserGroups(@RequestHeader("X-User-Id") UUID userId) {
        List<GroupDto> groups = groupService.getUserGroups(userId);
        return ResponseEntity.ok(groups);
    }
}
