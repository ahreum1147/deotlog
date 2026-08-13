package com.nausealab.deotlog.user.service;

import com.nausealab.deotlog.user.dto.request.UpdateProfileRequest;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    void updateProfile(
            Long userId,
            UpdateProfileRequest request,
            MultipartFile profileImage
    );
}
