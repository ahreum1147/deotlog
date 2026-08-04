package com.nausealab.deotlog.category.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "PregnancyWeekInfo")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PregnancyWeekInfo {

    @Id
    @Column(name = "week")
    private Integer week;

    @Lob
    @Column(name = "baby_info")
    private String babyInfo;

    @Lob
    @Column(name = "mother_info")
    private String motherInfo;

    @Lob
    @Column(name = "food_info")
    private String foodInfo;

    @Lob
    @Column(name = "body_change")
    private String bodyChange;
}