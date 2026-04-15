package com.example.SAFE.service;

import com.example.SAFE.model.Donation;
import com.example.SAFE.repository.DonationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DonationService {

    private final DonationRepository donationRepository;

    public DonationService(DonationRepository donationRepository) {
        this.donationRepository = donationRepository;
    }

    public void saveDonation(String donorName, int amount, String targetType, String donorEmail, String paymentMethod) {

        com.example.SAFE.entity.Donation entity = new com.example.SAFE.entity.Donation();

        entity.setDonorName(donorName);
        entity.setAmount(amount);
        entity.setTargetType(targetType);
        entity.setDonorEmail(donorEmail);
        entity.setPaymentMethod(paymentMethod);
        entity.setDonationDate(LocalDateTime.now());

        donationRepository.save(entity);
    }

    // DB에서 후원자 이름으로 조회
    public List<Donation> getDonationsByUser(String username) {
        // findByDonorName 메서드명은 Entity 필드명과 일치하여 문제 없음
        List<com.example.SAFE.entity.Donation> entityList = donationRepository.findByDonorName(username);

        return entityList.stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());
    }

    // Entity를 Model로 변환 시 NullPointerException 방지 강화
    private Donation convertToModel(com.example.SAFE.entity.Donation entity) {
        Donation model = new Donation();

        // 날짜 포맷팅 시 Null 체크 강화
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");
        String formattedDate = (entity.getDonationDate() != null) ? entity.getDonationDate().format(formatter) : "날짜 미상";

        // Model의 모든 Setter를 확실히 호출
        model.setDonorName(entity.getDonorName());
        model.setAmount(entity.getAmount());
        model.setTargetType(entity.getTargetType());
        model.setDonationDate(formattedDate);

        return model;
    }
}