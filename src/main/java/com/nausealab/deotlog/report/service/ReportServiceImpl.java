package com.nausealab.deotlog.report.service;

import com.nausealab.deotlog.ai.entity.AiAnalysis;
import com.nausealab.deotlog.ai.service.OpenAiClient;
import com.nausealab.deotlog.record.entity.Record;
import com.nausealab.deotlog.record.entity.RecordStatus;
import com.nausealab.deotlog.record.repository.RecordRepository;
import com.nausealab.deotlog.report.dto.response.*;
import com.nausealab.deotlog.global.exception.CustomException;
import com.nausealab.deotlog.global.exception.ErrorCode;
import com.nausealab.deotlog.user.entity.User;
import com.nausealab.deotlog.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final UserRepository userRepository;
    private final RecordRepository recordRepository;
    private final OpenAiClient openAiClient;

    @Override
    public ReportResponse getReport(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        // 1. 사용자 확인
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new CustomException(ErrorCode.UNAUTHORIZED)
                );

        // 2. 날짜 검증
        if (startDate == null || endDate == null) {
            throw new CustomException(
                    ErrorCode.INVALID_DATE_RANGE
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new CustomException(
                    ErrorCode.INVALID_DATE_RANGE
            );
        }

        // 3. 해당 기간의 COMPLETED 기록 조회
        LocalDateTime startDateTime =
                startDate.atStartOfDay();

        LocalDateTime endDateTime =
                endDate.plusDays(1).atStartOfDay();

        List<Record> records =
                recordRepository
                        .findRecordsForReport(
                                user,
                                RecordStatus.COMPLETED,
                                startDateTime,
                                endDateTime
                        );

        // 4. 전체 통계
        int totalRecords = records.size();

        double averageIntensity =
                calculateAverageIntensity(records);

        // 5. 날짜별 입덧 강도
        List<DailyIntensityResponse> dailyIntensity =
                calculateDailyIntensity(records);

        // 6. 시간대별 입덧 분석
        List<TimeCategoryAnalysisResponse> timeCategoryAnalysis =
                calculateTimeCategoryAnalysis(records);

        // 7. 증상 통계
        List<SymptomStatisticsResponse> symptomStatistics =
                calculateSymptomStatistics(records);

        // 8. 주요 유발 요인
        List<TriggerFactorResponse> triggerFactors =
                calculateTriggerFactors(records);

        // 9. 완화 요인
        List<ReliefFactorResponse> reliefFactors =
                calculateReliefFactors(records);


        // 10. AI 개인별 리포트 분석
        String aiTrend = null;
        String aiManagementGuide = null;

        if (totalRecords > 0) {

            String reportPrompt = createReportPrompt(
                    startDate,
                    endDate,
                    totalRecords,
                    averageIntensity,
                    dailyIntensity,
                    timeCategoryAnalysis,
                    symptomStatistics,
                    triggerFactors,
                    reliefFactors
            );
            ReportAiResponse aiResponse =
                    openAiClient.analyzeReport(reportPrompt);

            aiTrend = aiResponse.getAiTrend();
            aiManagementGuide = aiResponse.getAiManagementGuide();
        }


        // 11. 최종 응답
        return ReportResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalRecords(totalRecords)
                .averageIntensity(averageIntensity)
                .dailyIntensity(dailyIntensity)
                .timeCategoryAnalysis(timeCategoryAnalysis)
                .symptomStatistics(symptomStatistics)
                .triggerFactors(triggerFactors)
                .reliefFactors(reliefFactors)
                .aiTrend(aiTrend)
                .aiManagementGuide(aiManagementGuide)
                .build();
    }

    /**
     * 전체 평균 입덧 강도
     */
    private double calculateAverageIntensity(
            List<Record> records
    ) {

        if (records.isEmpty()) {
            return 0.0;
        }

        return round(
                records.stream()
                        .mapToInt(record ->
                                record.getIntensity().getLevel()
                        )
                        .average()
                        .orElse(0.0)
        );
    }

    /**
     * 날짜별 평균 입덧 강도
     */
    private List<DailyIntensityResponse> calculateDailyIntensity(
            List<Record> records
    ) {

        Map<LocalDate, List<Record>> grouped =
                records.stream()
                        .collect(Collectors.groupingBy(
                                record ->
                                        record.getRecordDateTime()
                                                .toLocalDate()
                        ));

        return grouped.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {

                    List<Record> dailyRecords =
                            entry.getValue();

                    double average =
                            dailyRecords.stream()
                                    .mapToInt(record ->
                                            record.getIntensity()
                                                    .getLevel()
                                    )
                                    .average()
                                    .orElse(0.0);

                    return DailyIntensityResponse.builder()
                            .date(entry.getKey())
                            .averageIntensity(round(average))
                            .recordCount(dailyRecords.size())
                            .build();
                })
                .toList();
    }

    /**
     * 시간대별 평균 입덧 강도
     */
    private List<TimeCategoryAnalysisResponse>
    calculateTimeCategoryAnalysis(
            List<Record> records
    ) {

        return records.stream()
                .collect(Collectors.groupingBy(
                        record ->
                                record.getTimeCategory()
                ))
                .entrySet()
                .stream()
                .map(entry -> {

                    var timeCategory =
                            entry.getKey();

                    List<Record> categoryRecords =
                            entry.getValue();

                    double average =
                            categoryRecords.stream()
                                    .mapToInt(record ->
                                            record.getIntensity()
                                                    .getLevel()
                                    )
                                    .average()
                                    .orElse(0.0);

                    return TimeCategoryAnalysisResponse.builder()
                            .timeCategoryId(
                                    timeCategory.getTimeCategoryId()
                            )
                            .timeCategory(
                                    timeCategory.getName()
                            )
                            .averageIntensity(round(average))
                            .recordCount(categoryRecords.size())
                            .build();
                })
                .sorted(
                        Comparator.comparing(
                                TimeCategoryAnalysisResponse
                                        ::getTimeCategoryId
                        )
                )
                .toList();
    }

    /**
     * 증상별 등장 횟수
     */
    private List<SymptomStatisticsResponse>
    calculateSymptomStatistics(
            List<Record> records
    ) {

        return records.stream()
                .flatMap(record ->
                        record.getRecordSymptoms()
                                .stream()
                )
                .collect(Collectors.groupingBy(
                        recordSymptom ->
                                recordSymptom.getSymptom()
                ))
                .entrySet()
                .stream()
                .map(entry ->
                        SymptomStatisticsResponse.builder()
                                .symptomId(
                                        entry.getKey().getSymptomId()
                                )
                                .symptom(
                                        entry.getKey().getName()
                                )
                                .count(
                                        entry.getValue().size()
                                )
                                .build()
                )
                .sorted(
                        Comparator.comparing(
                                SymptomStatisticsResponse::getCount
                        ).reversed()
                )
                .toList();
    }

    /**
     * AI 분석에서 추출된 유발 요인 집계
     *
     * 동일한 문자열만 같은 요인으로 취급한다.
     * "기록 없음"은 통계에서 제외한다.
     */
    private List<TriggerFactorResponse>
    calculateTriggerFactors(
            List<Record> records
    ) {

        return records.stream()
                .map(Record::getAiAnalysis)
                .filter(aiAnalysis ->
                        aiAnalysis != null
                )
                .map(AiAnalysis::getTriggerFactor)
                .filter(this::isValidFactor)
                .collect(Collectors.groupingBy(
                        factor -> factor,
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(entry ->
                        TriggerFactorResponse.builder()
                                .factor(entry.getKey())
                                .count(
                                        entry.getValue().intValue()
                                )
                                .build()
                )
                .sorted(
                        Comparator.comparing(
                                TriggerFactorResponse::getCount
                        ).reversed()
                )
                .toList();
    }

    /**
     * AI 분석에서 추출된 완화 요인 집계
     *
     * 동일한 문자열만 같은 요인으로 취급한다.
     * "기록 없음"은 통계에서 제외한다.
     */
    private List<ReliefFactorResponse>
    calculateReliefFactors(
            List<Record> records
    ) {

        return records.stream()
                .map(Record::getAiAnalysis)
                .filter(aiAnalysis ->
                        aiAnalysis != null
                )
                .map(AiAnalysis::getReliefFactor)
                .filter(this::isValidFactor)
                .collect(Collectors.groupingBy(
                        factor -> factor,
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(entry ->
                        ReliefFactorResponse.builder()
                                .factor(entry.getKey())
                                .count(
                                        entry.getValue().intValue()
                                )
                                .build()
                )
                .sorted(
                        Comparator.comparing(
                                ReliefFactorResponse::getCount
                        ).reversed()
                )
                .toList();
    }

    /**
     * 통계에 포함할 요인인지 확인
     */
    private boolean isValidFactor(String factor) {

        return factor != null
                && !factor.isBlank()
                && !"기록 없음".equals(factor);
    }

    /**
     * 소수점 첫째 자리까지 반올림
     */
    private double round(double value) {

        return Math.round(value * 10.0) / 10.0;
    }

    /**
     * 리포트 통계 데이터를 AI 분석용 Prompt로 변환
     */
    private String createReportPrompt(
            LocalDate startDate,
            LocalDate endDate,
            int totalRecords,
            double averageIntensity,
            List<DailyIntensityResponse> dailyIntensity,
            List<TimeCategoryAnalysisResponse> timeCategoryAnalysis,
            List<SymptomStatisticsResponse> symptomStatistics,
            List<TriggerFactorResponse> triggerFactors,
            List<ReliefFactorResponse> reliefFactors
    ) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("""
            당신은 임신 중 입덧 기록을 분석하는 AI입니다.

            사용자의 누적 입덧 기록 통계를 바탕으로
            개인별 입덧 경향과 입덧 관리 방향을 분석해주세요.

            의료적 진단이나 치료를 하지 마세요.
            기록에 나타난 패턴과 가능성만 설명해주세요.
            기록에 없는 사실을 추측하여 단정하지 마세요.

            다음 두 가지 결과를 작성해주세요.

            1. aiTrend
            - 사용자의 입덧이 언제, 어떤 상황에서
              반복적으로 나타나는지 설명
            - 강도가 높은 시간대나 날짜별 변화가 있다면 반영
            - 반복되는 증상과 유발 요인을 함께 고려
            - 관찰된 데이터에 근거하여 자연스러운 문장으로 작성

            2. aiManagementGuide
            - 사용자의 기록에서 확인된 패턴을 바탕으로
              입덧 관리에 참고할 수 있는 방향을 제안
            - 반복되는 유발 요인을 피하거나 관찰하는 방법
            - 도움이 되었던 완화 요인을 활용하는 방법
            - 특정 행동을 반드시 해야 한다고 단정하지 말고
              "도움이 될 수 있습니다", "관찰해보세요" 등의
              표현을 사용

            [분석 기간]
            """);

        prompt.append("\n시작 날짜: ")
                .append(startDate);

        prompt.append("\n종료 날짜: ")
                .append(endDate);

        prompt.append("\n전체 기록 수: ")
                .append(totalRecords);

        prompt.append("\n전체 평균 입덧 강도: ")
                .append(averageIntensity);

        prompt.append("\n\n[날짜별 입덧 강도]");

        for (DailyIntensityResponse daily : dailyIntensity) {

            prompt.append("\n- ")
                    .append(daily.getDate())
                    .append(": 평균 강도 ")
                    .append(daily.getAverageIntensity())
                    .append(", 기록 ")
                    .append(daily.getRecordCount())
                    .append("건");
        }

        prompt.append("\n\n[시간대별 입덧 분석]");

        for (TimeCategoryAnalysisResponse time :
                timeCategoryAnalysis) {

            prompt.append("\n- ")
                    .append(time.getTimeCategory())
                    .append(": 평균 강도 ")
                    .append(time.getAverageIntensity())
                    .append(", 기록 ")
                    .append(time.getRecordCount())
                    .append("건");
        }

        prompt.append("\n\n[주요 증상]");

        for (SymptomStatisticsResponse symptom :
                symptomStatistics) {

            prompt.append("\n- ")
                    .append(symptom.getSymptom())
                    .append(": ")
                    .append(symptom.getCount())
                    .append("회");
        }

        prompt.append("\n\n[주요 유발 요인]");

        if (triggerFactors.isEmpty()) {
            prompt.append("\n- 기록 없음");
        } else {
            for (TriggerFactorResponse trigger :
                    triggerFactors) {

                prompt.append("\n- ")
                        .append(trigger.getFactor())
                        .append(": ")
                        .append(trigger.getCount())
                        .append("회");
            }
        }

        prompt.append("\n\n[완화 요인]");

        if (reliefFactors.isEmpty()) {
            prompt.append("\n- 기록 없음");
        } else {
            for (ReliefFactorResponse relief :
                    reliefFactors) {

                prompt.append("\n- ")
                        .append(relief.getFactor())
                        .append(": ")
                        .append(relief.getCount())
                        .append("회");
            }
        }

        return prompt.toString();
    }
}