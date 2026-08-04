package com.nausealab.deotlog.user.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "UserSetting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_setting_id")
    private Long userSettingId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false , unique = true)
    private User user;

    @Column(nullable = false)
    private Boolean notification = true;

    @Column(nullable = false)
    private Boolean microphone = false;

    @Builder
    public UserSetting(
            User user,
            Boolean notification,
            Boolean microphone
    ) {
        this.user = user;
        this.notification  = notification != null ? notification : true;
        this.microphone = microphone != null ? microphone : false;
    }
}