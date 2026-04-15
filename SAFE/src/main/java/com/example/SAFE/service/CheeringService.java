package com.example.SAFE.service;

import com.example.SAFE.model.CheeringMessage;
import com.example.SAFE.repository.CheeringRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CheeringService {

    private final CheeringRepository cheeringRepository;

    public CheeringService(CheeringRepository cheeringRepository) {
        this.cheeringRepository = cheeringRepository;
    }

    // 응원 메시지 저장
    public void saveCheeringMessage(String sender, String message, String targetType) {
        com.example.SAFE.entity.CheeringMessage entity = new com.example.SAFE.entity.CheeringMessage();

        entity.setSender(sender);
        entity.setMessage(message);
        entity.setTargetType(targetType);
        entity.setSentDate(LocalDateTime.now()); // Entity는 sentDate 유지

        cheeringRepository.save(entity);
    }

    // 응원 메시지 조회
    public List<CheeringMessage> getCheeringMessagesBySender(String sender) {
        List<com.example.SAFE.entity.CheeringMessage> entityList = cheeringRepository.findBySender(sender);

        return entityList.stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());
    }

    // 응원 메시지 총 개수 조회
    public long getTotalCheerCount() {
        return cheeringRepository.count();
    }

    // Entity를 Model로 변환 시
    private CheeringMessage convertToModel(com.example.SAFE.entity.CheeringMessage entity) {
        CheeringMessage model = new CheeringMessage();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");
        String formattedDate = (entity.getSentDate() != null) ? entity.getSentDate().format(formatter) : "날짜 미상";

        model.setSender(entity.getSender());
        model.setMessage(entity.getMessage());
        model.setTargetType(entity.getTargetType());
        // ★ setSentDate 대신 setMessageDate 호출 ★
        model.setMessageDate(formattedDate);

        return model;
    }
}