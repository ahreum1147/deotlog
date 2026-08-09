package com.nausealab.deotlog.ai.controller;

import com.nausealab.deotlog.ai.dto.request.CompleteRecordRequest;
import com.nausealab.deotlog.ai.dto.response.AiAnalysisResponse;
import com.nausealab.deotlog.ai.service.AiService;
import com.nausealab.deotlog.global.response.ApiResponse;
import com.nausealab.deotlog.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/records")
public class AiController {

    private final AiService aiService;

    /**
     * 기록 AI 분석
     *
     * POST /records/{recordId}/analysis
     */
    @PostMapping("/{recordId}/analysis")
    public ResponseEntity<ApiResponse<AiAnalysisResponse>> analyzeRecord(
            @PathVariable Long recordId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        Long userId = userDetails.getUserId();

        AiAnalysisResponse response =
                aiService.analyzeRecord(recordId, userId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "AI 분석이 완료되었습니다.",
                        response
                )
        );
    }

    @PatchMapping("/{recordId}/complete")
    public ResponseEntity<ApiResponse<Void>> completeRecord(
            @PathVariable Long recordId,
            @Valid @RequestBody CompleteRecordRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        aiService.completeRecord(
                recordId,
                request,
                userDetails.getUserId()
        );

        return ResponseEntity.ok(
                ApiResponse.success("기록이 저장되었습니다.")
        );
    }
}