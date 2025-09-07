package com.indchat.group.controller;

import com.indchat.group.dto.CreateGroupRequest;
import com.indchat.group.dto.GroupDto;
import com.indchat.group.security.UserPrincipal;
import com.indchat.group.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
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
    public ResponseEntity<GroupDto> createGroup(@Valid @RequestBody CreateGroupRequest request,
                                               Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        GroupDto group = groupService.createGroup(request, user.getUserId());
        return ResponseEntity.ok(group);
    }

    @PostMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Void> addMember(@PathVariable UUID groupId,
                                         @PathVariable UUID userId,
                                         Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        groupService.addMember(groupId, userId, user.getUserId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable UUID groupId,
                                            @PathVariable UUID userId,
                                            Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        groupService.removeMember(groupId, userId, user.getUserId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-groups")
    public ResponseEntity<List<GroupDto>> getUserGroups(Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        List<GroupDto> groups = groupService.getUserGroups(user.getUserId());
        return ResponseEntity.ok(groups);
    }
}
