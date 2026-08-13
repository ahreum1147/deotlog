package com.nausealab.deotlog.user.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nausealab.deotlog.global.exception.CustomException;
import com.nausealab.deotlog.global.exception.ErrorCode;
import com.nausealab.deotlog.global.response.ApiResponse;
import com.nausealab.deotlog.global.security.CustomUserDetails;
import com.nausealab.deotlog.user.dto.request.UpdateProfileRequest;
import com.nausealab.deotlog.user.service.UserService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @PatchMapping(
            value = "/me",
            consumes = "multipart/form-data"
    )
    public ApiResponse<Void> updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestPart("request") String request,
            @RequestPart(value = "profileImage", required = false)
            MultipartFile profileImage
    ) {

        UpdateProfileRequest dto;

        try {
            dto = objectMapper.readValue(
                    request,
                    UpdateProfileRequest.class
            );
        } catch (JsonProcessingException e) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        Set<ConstraintViolation<UpdateProfileRequest>> violations =
                validator.validate(dto);

        if (!violations.isEmpty()) {
            throw new CustomException(ErrorCode.INVALID_REQUEST);
        }

        userService.updateProfile(
                userDetails.getUserId(),
                dto,
                profileImage
        );

        return ApiResponse.success("회원 정보가 수정되었습니다.");
    }
}