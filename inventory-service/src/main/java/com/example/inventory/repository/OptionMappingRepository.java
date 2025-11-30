package com.example.inventory.repository;

import com.example.inventory.entity.OptionMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OptionMappingRepository extends JpaRepository<OptionMapping, Long> {
    
    /**
     * 옵션명으로 옵션 매핑 조회
     * @param optionName 옵션명 (예: "샷추가(+600)")
     * @return 해당 옵션의 원재료 매핑 리스트 (하나의 옵션이 여러 원재료를 사용할 수 있음)
     */
    List<OptionMapping> findByOptionName(String optionName);
    
    /**
     * 옵션명 리스트로 여러 옵션 매핑 조회
     * @param optionNames 옵션명 리스트
     * @return 해당 옵션들의 원재료 매핑 리스트
     */
    List<OptionMapping> findByOptionNameIn(List<String> optionNames);
}

