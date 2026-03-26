package com.sandhya.expensesplitter.controller;

import com.sandhya.expensesplitter.dto.request.SettleRequest;
import com.sandhya.expensesplitter.dto.response.ApiResponse;
import com.sandhya.expensesplitter.entity.Settlement;
import com.sandhya.expensesplitter.entity.User;
import com.sandhya.expensesplitter.service.SettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/settlements")
@RequiredArgsConstructor
@Tag(name = "Settlements", description = "Record and view debt settlements")
@SecurityRequirement(name = "bearerAuth")
public class SettlementController {

    private final SettlementService settlementService;

    @PostMapping
    @Operation(summary = "Record a settlement payment")
    public ResponseEntity<ApiResponse<Settlement>> settle(
            @PathVariable Long groupId,
            @Valid @RequestBody SettleRequest request,
            @AuthenticationPrincipal User currentUser) {
        Settlement settlement = settlementService.settle(groupId, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Settlement recorded", settlement));
    }

    @GetMapping
    @Operation(summary = "Get all settlements in a group")
    public ResponseEntity<ApiResponse<List<Settlement>>> getSettlements(
            @PathVariable Long groupId,
            @AuthenticationPrincipal User currentUser) {
        List<Settlement> settlements = settlementService.getGroupSettlements(groupId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Settlements fetched", settlements));
    }
}
