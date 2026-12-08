package com.example.unmyeong.repository;

import com.example.unmyeong.domain.Interpretation;
import com.example.unmyeong.domain.InterpretationCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InterpretationRepository extends JpaRepository<Interpretation, Long> {

    Optional<Interpretation> findByCategoryAndCode(InterpretationCategory category, String code);
}
