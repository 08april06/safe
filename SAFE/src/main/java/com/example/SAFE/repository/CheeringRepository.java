package com.example.SAFE.repository;

import com.example.SAFE.entity.CheeringMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CheeringRepository extends JpaRepository<CheeringMessage, Long> {

    // Service에서 호출하는 메서드입니다.
    List<CheeringMessage> findBySender(String sender);
}