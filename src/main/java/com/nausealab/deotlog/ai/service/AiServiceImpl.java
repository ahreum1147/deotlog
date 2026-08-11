package com.nausealab.deotlog.ai.service;

import com.nausealab.deotlog.ai.dto.request.CompleteRecordRequest;
import com.nausealab.deotlog.ai.dto.response.AiAnalysisResponse;
import com.nausealab.deotlog.ai.dto.response.OpenAiAnalysisResponse;
import com.nausealab.deotlog.ai.entity.AiAnalysis;
import com.nausealab.deotlog.ai.repository.AiAnalysisRepository;
import com.nausealab.deotlog.category.entity.NauseaIntensity;
import com.nausealab.deotlog.category.entity.Symptom;
import com.nausealab.deotlog.category.entity.TimeCategory;
import com.nausealab.deotlog.category.repository.NauseaIntensityRepository;
import com.nausealab.deotlog.category.repository.SymptomRepository;
import com.nausealab.deotlog.category.repository.TimeCategoryRepository;
import com.nausealab.deotlog.record.entity.Record;
import com.nausealab.deotlog.record.entity.RecordStatus;
import com.nausealab.deotlog.record.entity.RecordSymptom;
import com.nausealab.deotlog.record.repository.RecordRepository;
import com.nausealab.deotlog.user.entity.User;
import com.nausealab.deotlog.user.repository.UserRepository;
import com.nausealab.deotlog.global.exception.CustomException;
import com.nausealab.deotlog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiServiceImpl implements AiService {

    private final AiAnalysisRepository aiAnalysisRepository;
    private final RecordRepository recordRepository;
    private final UserRepository userRepository;
    private final OpenAiClient openAiClient;
    private final TimeCategoryRepository timeCategoryRepository;
    private final NauseaIntensityRepository nauseaIntensityRepository;
    private final SymptomRepository symptomRepository;

    @Override
    @Transactional
    public AiAnalysisResponse analyzeRecord(
            Long recordId,
            Long userId
    ) {

        // 1. 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new CustomException(ErrorCode.UNAUTHORIZED));

        // 2. 사용자의 기록인지 확인
        Record record = recordRepository
                .findByRecordIdAndUser(recordId, user)
                .orElseThrow(() ->
                        new CustomException(ErrorCode.RECORD_NOT_FOUND));

        // 3. 이미 AI 분석 결과가 존재하는지 확인
        AiAnalysis existingAnalysis =
                aiAnalysisRepository.findByRecord(record)
                        .orElse(null);

        if (existingAnalysis != null) {
            return toResponse(existingAnalysis);
        }

        // 4. 기록을 AI 분석용 Prompt로 변환
        String prompt = createPrompt(record);

        // 5. OpenAI 호출
        OpenAiAnalysisResponse aiResponse =
                openAiClient.analyze(prompt);

        // 6. AI 분석 결과 Entity 생성
        AiAnalysis aiAnalysis = AiAnalysis.builder()
                .record(record)
                .aiSummary(aiResponse.getAiSummary())
                .triggerFactor(aiResponse.getTriggerFactor())
                .reliefFactor(aiResponse.getReliefFactor())
                .foodAnalysis(aiResponse.getFoodAnalysis())
                .emotionAnalysis(aiResponse.getEmotionAnalysis())
                .modelName("gpt-5-mini")
                .promptVersion("v1")
                .build();

        // 7. DB 저장
        aiAnalysisRepository.save(aiAnalysis);

        // 8. Response DTO 반환
        return toResponse(aiAnalysis);
    }

    /**
     * Record 정보를 AI 분석용 Prompt로 변환
     */
    private String createPrompt(Record record) {

        TimeCategory timeCategory =
                record.getTimeCategory();

        NauseaIntensity intensity =
                record.getIntensity();

        StringBuilder prompt = new StringBuilder();

        prompt.append("""
            당신은 임신 중 입덧 기록을 분석하는 AI입니다.

            아래 기록을 바탕으로 사용자의 입덧 상태와
            기록 사이의 관계를 분석해주세요.

            단, 의료적 진단이나 치료를 하지 마세요.
            기록에서 관찰되는 경향과 가능성만 설명해주세요.
            기록에 없는 사실은 추측하여 단정하지 마세요.

            분석 결과는 다음 다섯 가지 항목으로 작성해주세요.

            1. aiSummary
            - 해당 기록의 전체적인 요약

            2. triggerFactor
            - 입덧을 유발하거나 악화시킨 것으로 관찰되는 가장 구체적인 요인 하나를 작성
            - 음식, 냄새, 공복, 수면 부족, 피로, 특정 행동 등 기록에 명확하게 나타난 요인을 우선 선택
            - 설명이나 판단을 덧붙이지 말고 요인명만 작성
            - 예: "김치찌개 냄새", "공복", "수면 부족", "피로"
            - 동일한 요인은 가능한 한 동일한 표현으로 작성
            - 기록에 명확한 유발 요인이 없으면 "기록 없음"

            3. foodAnalysis
            - 음식과 입덧 증상의 관계
            - 기록에 음식 정보가 없으면 "기록 없음"으로 표시

            4. emotionAnalysis
            - 감정과 입덧 증상의 관계
            - 기록에 감정 정보가 없으면 "기록 없음"으로 표시

            5. reliefFactor
            - 증상이 완화되거나 나아지는 데 도움이 된 것으로 기록된 행동이나 요인 하나를 작성
            - 설명이나 판단을 덧붙이지 말고 행동이나 요인명만 작성
            - 예: "창문을 열고 휴식", "식사", "물 섭취"
            - 단순히 행동을 했다는 사실만 있고 증상이 실제로 완화되었다는 근거가 없다면 "기록 없음"
            - 동일한 요인은 가능한 한 동일한 표현으로 작성
            - 기록에 명확한 완화 요인이 없으면 "기록 없음"

            [입덧 기록]
            """);

        prompt.append("\n시간대: ")
                .append(timeCategory.getName());

        prompt.append("\n입덧 강도: ")
                .append(intensity.getLevel())
                .append(" - ")
                .append(intensity.getDescription());

        prompt.append("\n기록 시간: ")
                .append(record.getRecordDateTime());

        prompt.append("\n음식: ")
                .append(valueOrNone(record.getFood()));

        prompt.append("\n감정: ")
                .append(valueOrNone(record.getEmotion()));

        prompt.append("\n메모: ")
                .append(valueOrNone(record.getMemo()));

        prompt.append("\n증상: ");

        if (record.getRecordSymptoms().isEmpty()) {

            prompt.append("기록된 증상 없음");

        } else {

            for (int i = 0;
                 i < record.getRecordSymptoms().size();
                 i++) {

                RecordSymptom recordSymptom =
                        record.getRecordSymptoms().get(i);

                if (i > 0) {
                    prompt.append(", ");
                }

                prompt.append(
                        recordSymptom
                                .getSymptom()
                                .getName()
                );
            }
        }

        return prompt.toString();
    }

    /**
     * null 또는 빈 문자열 처리
     */
    private String valueOrNone(String value) {

        if (value == null || value.isBlank()) {
            return "기록 없음";
        }

        return value;
    }

    /**
     * Entity → Response DTO
     */
    private AiAnalysisResponse toResponse(
            AiAnalysis aiAnalysis
    ) {

        return AiAnalysisResponse.builder()
                .aiAnalysisId(
                        aiAnalysis.getAiAnalysisId()
                )
                .recordId(
                        aiAnalysis.getRecord().getRecordId()
                )
                .aiSummary(
                        aiAnalysis.getAiSummary()
                )
                .triggerFactor(
                        aiAnalysis.getTriggerFactor()
                )
                .reliefFactor(
                        aiAnalysis.getReliefFactor()
                )
                .foodAnalysis(
                        aiAnalysis.getFoodAnalysis()
                )
                .emotionAnalysis(
                        aiAnalysis.getEmotionAnalysis()
                )
                .modelName(
                        aiAnalysis.getModelName()
                )
                .promptVersion(
                        aiAnalysis.getPromptVersion()
                )
                .build();
    }

    @Override
    @Transactional
    public void completeRecord(
            Long recordId,
            CompleteRecordRequest request,
            Long userId
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new CustomException(ErrorCode.UNAUTHORIZED)
                );

        Record record = recordRepository
                .findByRecordIdAndUser(recordId, user)
                .orElseThrow(() ->
                        new CustomException(ErrorCode.RECORD_NOT_FOUND)
                );

        // 이미 최종 저장된 기록인지 확인
        if (record.getStatus() == RecordStatus.COMPLETED) {
            throw new CustomException(
                    ErrorCode.RECORD_ALREADY_COMPLETED
            );
        }

        // 시간대 카테고리
        TimeCategory timeCategory =
                timeCategoryRepository
                        .findById(request.getTimeCategoryId())
                        .orElseThrow(() ->
                                new CustomException(
                                        ErrorCode.TIME_CATEGORY_NOT_FOUND
                                )
                        );

        // 입덧 강도
        NauseaIntensity intensity =
                nauseaIntensityRepository
                        .findById(request.getIntensityId())
                        .orElseThrow(() ->
                                new CustomException(
                                        ErrorCode.INTENSITY_NOT_FOUND
                                )
                        );

        // Record 수정
        record.update(
                timeCategory,
                intensity,
                request.getRecordDateTime(),
                request.getFood(),
                request.getEmotion(),
                request.getMemo()
        );

        // 기존 증상 제거
        record.clearRecordSymptoms();

        // 증상 수정
        for (Long symptomId : request.getSymptomIds()) {

            Symptom symptom = symptomRepository
                    .findById(symptomId)
                    .orElseThrow(() ->
                            new CustomException(
                                    ErrorCode.SYMPTOM_NOT_FOUND
                            )
                    );

            RecordSymptom recordSymptom =
                    RecordSymptom.builder()
                            .record(record)
                            .symptom(symptom)
                            .build();

            record.addRecordSymptom(recordSymptom);
        }

        // AI 분석 결과 조회
        AiAnalysis aiAnalysis =
                aiAnalysisRepository
                        .findByRecord(record)
                        .orElseThrow(() ->
                                new CustomException(
                                        ErrorCode.AI_ANALYSIS_NOT_FOUND
                                )
                        );

        // 사용자가 수정한 AI 분석 결과 반영
        aiAnalysis.update(
                request.getAiSummary(),
                request.getTriggerFactor(),
                request.getReliefFactor(),
                request.getFoodAnalysis(),
                request.getEmotionAnalysis()
        );

        // 최종 저장
        record.complete();
    }
}