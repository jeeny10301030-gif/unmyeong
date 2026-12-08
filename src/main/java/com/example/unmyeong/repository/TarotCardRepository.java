package com.example.unmyeong.repository;

import com.example.unmyeong.domain.TarotCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TarotCardRepository extends JpaRepository<TarotCard, Long> {

    List<TarotCard> findAllByOrderByNumberAsc();
}
