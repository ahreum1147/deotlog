package com.nausealab.deotlog.user.service;

import com.nausealab.deotlog.global.exception.CustomException;
import com.nausealab.deotlog.global.exception.ErrorCode;
import com.nausealab.deotlog.user.dto.request.UpdateProfileRequest;
import com.nausealab.deotlog.user.entity.User;
import com.nausealab.deotlog.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final Path UPLOAD_DIR =
            Paths.get(System.getProperty("user.dir"), "uploads", "profile");

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg",
            "jpeg",
            "png",
            "gif",
            "webp"
    );

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    private final UserRepository userRepository;

    @Override
    @Transactional
    public void updateProfile(
            Long userId,
            UpdateProfileRequest request,
            MultipartFile profileImage
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new CustomException(ErrorCode.USER_NOT_FOUND));

        String imagePath = user.getProfileImage();

        if (profileImage != null && !profileImage.isEmpty()) {
            imagePath = saveProfileImage(profileImage, imagePath);
        }

        user.updateProfile(
                request.getNickname(),
                request.getPregnancyWeek(),
                request.getDueDate(),
                imagePath
        );
    }

    private String saveProfileImage(
            MultipartFile file,
            String oldImagePath
    ) {

        try {

            // 업로드 폴더 생성
            if (!Files.exists(UPLOAD_DIR)) {
                Files.createDirectories(UPLOAD_DIR);
            }

            // MIME 타입 검사
            String contentType = file.getContentType();

            if (contentType == null ||
                    !contentType.startsWith("image/")) {
                throw new CustomException(ErrorCode.INVALID_IMAGE_TYPE);
            }

            // 확장자 검사
            String extension =
                    StringUtils.getFilenameExtension(file.getOriginalFilename());

            if (extension == null) {
                throw new CustomException(ErrorCode.INVALID_IMAGE_EXTENSION);
            }

            extension = extension.toLowerCase();

            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                throw new CustomException(ErrorCode.INVALID_IMAGE_EXTENSION);
            }


            if (file.getSize() > MAX_FILE_SIZE) {
                throw new CustomException(ErrorCode.IMAGE_SIZE_EXCEEDED);
            }

            // 기존 이미지 삭제
            if (oldImagePath != null && !oldImagePath.isBlank()) {

                String oldFileName =
                        Paths.get(oldImagePath).getFileName().toString();

                Path oldPath = UPLOAD_DIR.resolve(oldFileName);

                Files.deleteIfExists(oldPath);
            }

            // UUID 파일명 생성
            String fileName = UUID.randomUUID() + "." + extension;

            Path targetPath = UPLOAD_DIR.resolve(fileName);

            // 파일 저장
            Files.copy(
                    file.getInputStream(),
                    targetPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // DB 저장 경로
            return "/profile/" + fileName;

        } catch (IOException e) {
            e.printStackTrace();
            throw new CustomException(ErrorCode.PROFILE_IMAGE_SAVE_FAILED);
        }
    }
}