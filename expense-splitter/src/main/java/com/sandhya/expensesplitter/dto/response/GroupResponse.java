package com.sandhya.expensesplitter.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class GroupResponse {
    private Long id;
    private String name;
    private String description;
    private String createdBy;
    private LocalDateTime createdAt;
    private List<MemberResponse> members;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class MemberResponse {
        private Long userId;
        private String name;
        private String email;
        private String role;
    }
}
