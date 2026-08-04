package com.nausealab.deotlog.user.repository;

import com.nausealab.deotlog.user.entity.UserSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSettingRepository extends JpaRepository<UserSetting, Long> {
}