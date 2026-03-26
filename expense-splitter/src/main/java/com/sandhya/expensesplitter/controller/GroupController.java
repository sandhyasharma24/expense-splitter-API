package com.sandhya.expensesplitter.controller;

import com.sandhya.expensesplitter.dto.request.AddMemberRequest;
import com.sandhya.expensesplitter.dto.request.CreateGroupRequest;
import com.sandhya.expensesplitter.dto.response.ApiResponse;
import com.sandhya.expensesplitter.dto.response.GroupResponse;
import com.sandhya.expensesplitter.entity.User;
import com.sandhya.expensesplitter.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// WHY @AuthenticationPrincipal User currentUser:
// Spring Security extracts the User object from the JWT token automatically.
// We never need to manually parse tokens in controllers.
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@Tag(name = "Groups", description = "Create and manage expense groups")
@SecurityRequirement(name = "bearerAuth")
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    @Operation(summary = "Create a new group")
    public ResponseEntity<ApiResponse<GroupResponse>> createGroup(
            @Valid @RequestBody CreateGroupRequest request,
            @AuthenticationPrincipal User currentUser) {
        GroupResponse group = groupService.createGroup(request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Group created", group));
    }

    @GetMapping
    @Operation(summary = "Get all groups I belong to")
    public ResponseEntity<ApiResponse<List<GroupResponse>>> getMyGroups(
            @AuthenticationPrincipal User currentUser) {
        List<GroupResponse> groups = groupService.getMyGroups(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Groups fetched", groups));
    }

    @GetMapping("/{groupId}")
    @Operation(summary = "Get group details")
    public ResponseEntity<ApiResponse<GroupResponse>> getGroup(
            @PathVariable Long groupId,
            @AuthenticationPrincipal User currentUser) {
        GroupResponse group = groupService.getGroup(groupId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Group fetched", group));
    }

    @PostMapping("/{groupId}/members")
    @Operation(summary = "Add a member to a group (admin only)")
    public ResponseEntity<ApiResponse<GroupResponse>> addMember(
            @PathVariable Long groupId,
            @Valid @RequestBody AddMemberRequest request,
            @AuthenticationPrincipal User currentUser) {
        GroupResponse group = groupService.addMember(groupId, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Member added", group));
    }
}
