-- ============================================
-- 원재료 초기 데이터
-- 레시피와 옵션에서 추출한 모든 원재료
-- ============================================

-- Base 재료
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('물', 1000, 'ml', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('우유', 1000, 'ml', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('탄산수', 1000, 'ml', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('콜라', 1000, 'ml', 0, 100);

-- Coffee 재료
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('에스프레소 원두', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('디카페인 원두', 1000, 'g', 0, 100);

-- Syrup 재료
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('꿀', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('헤이즐넛 시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('바닐라 시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('카라멜 시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('연유', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('설탕 시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('청포도 농축시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('레몬 농축시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('레몬 시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('레몬 농축 베이스', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('체리 농축시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('라임 농축시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('자몽 베이스', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('복숭아 농축시럽', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('감귤 농축 베이스', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('과당 시럽', 1000, 'g', 0, 100);

-- Powder 재료
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('말차 파우더', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('할메가 전용 파우더', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('저당 할메가 파우더', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('요거트 파우더', 1000, 'g', 0, 100);

-- Tea 재료
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('홍차 베이스', 1000, 'ml', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('얼그레이 티베이스', 1000, 'ml', 0, 100);

-- Fruit 재료
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('청포도 과육', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('레몬 과육(다이스)', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('체리 과육', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('생라임 과육', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('자몽 과육', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('복숭아 과육(다이스)', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('골드망고 퓨레', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('블루베리 퓨레', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('유자청(씨 제거)', 1000, 'g', 0, 100);

-- Topping/Garnish 재료
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('애플민트', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('청포도 슬라이스', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('레몬 슬라이스', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('생레몬 슬라이스', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('체리 1ea', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('라임 슬라이스', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('자몽 슬라이스', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('워터 젤리 (감귤)', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('건조 감귤칩', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('코코넛 크림 베이스', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('코코넛 칩', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('레몬 젤리', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('휘핑크림', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('휘핑가스/크림', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('타피오카펄', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('타피오카 펄', 1000, 'g', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('요거트 아이스크림', 1000, 'g', 0, 100);

-- Ice (각얼음과 얼음을 통일)
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('얼음', 1000, 'g', 0, 100);

-- 포장재 (Cup, Lid)
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('24oz 아이스컵', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('32oz 메가컵', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('16oz 핫컵', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('톨 리드', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('돔 리드', 1000, 'ea', 0, 100);
INSERT INTO RAW_MATERIAL (name, current_stock, unit, failure_count, low_threshold) VALUES ('플랫 리드', 1000, 'ea', 0, 100);

-- ============================================
-- 레시피 매핑 데이터
-- 메뉴 ID는 Product Service의 Menu ID와 매칭
-- 에스프레소: 1 shot = 9g 원두로 변환
-- ============================================

-- ade-001: 청포도에이드 (메뉴 ID 1)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 1, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '탄산수';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 1, raw_material_id, 80.0 FROM RAW_MATERIAL WHERE name = '청포도 농축시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 1, raw_material_id, 30.0 FROM RAW_MATERIAL WHERE name = '청포도 과육';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 1, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '청포도 슬라이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 1, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 1, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 1, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- ade-002: 레몬에이드 (메뉴 ID 2)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 2, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '탄산수';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 2, raw_material_id, 70.0 FROM RAW_MATERIAL WHERE name = '레몬 농축시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 2, raw_material_id, 20.0 FROM RAW_MATERIAL WHERE name = '레몬 과육(다이스)';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 2, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '레몬 슬라이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 2, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 2, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 2, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- ade-003: 체리콕 (메뉴 ID 3)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 3, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '콜라';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 3, raw_material_id, 60.0 FROM RAW_MATERIAL WHERE name = '체리 농축시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 3, raw_material_id, 20.0 FROM RAW_MATERIAL WHERE name = '체리 과육';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 3, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '체리 1ea';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 3, raw_material_id, 300.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 3, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 3, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- ade-004: 라임모히또 (메뉴 ID 4)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 4, raw_material_id, 180.0 FROM RAW_MATERIAL WHERE name = '탄산수';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 4, raw_material_id, 70.0 FROM RAW_MATERIAL WHERE name = '라임 농축시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 4, raw_material_id, 5.0 FROM RAW_MATERIAL WHERE name = '애플민트';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 4, raw_material_id, 20.0 FROM RAW_MATERIAL WHERE name = '생라임 과육';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 4, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '라임 슬라이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 4, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 4, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 4, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- ade-005: 자몽에이드 (메뉴 ID 5)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 5, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '탄산수';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 5, raw_material_id, 80.0 FROM RAW_MATERIAL WHERE name = '자몽 베이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 5, raw_material_id, 40.0 FROM RAW_MATERIAL WHERE name = '자몽 과육';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 5, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '자몽 슬라이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 5, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 5, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 5, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- T-001: 복숭아아이스티 (메뉴 ID 6)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 6, raw_material_id, 120.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 6, raw_material_id, 80.0 FROM RAW_MATERIAL WHERE name = '홍차 베이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 6, raw_material_id, 60.0 FROM RAW_MATERIAL WHERE name = '복숭아 농축시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 6, raw_material_id, 30.0 FROM RAW_MATERIAL WHERE name = '복숭아 과육(다이스)';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 6, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 6, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 6, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- T-002: 얼그레이(hot) (메뉴 ID 7)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 7, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 7, raw_material_id, 120.0 FROM RAW_MATERIAL WHERE name = '얼그레이 티베이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 7, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '16oz 핫컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 7, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '플랫 리드';

-- T-003: 자몽차(ice) (메뉴 ID 8)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 8, raw_material_id, 120.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 8, raw_material_id, 80.0 FROM RAW_MATERIAL WHERE name = '자몽 베이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 8, raw_material_id, 40.0 FROM RAW_MATERIAL WHERE name = '자몽 과육';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 8, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '자몽 슬라이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 8, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 8, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 8, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- T-004: 레몬차(ice) (메뉴 ID 9)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 9, raw_material_id, 120.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 9, raw_material_id, 80.0 FROM RAW_MATERIAL WHERE name = '레몬 농축 베이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 9, raw_material_id, 50.0 FROM RAW_MATERIAL WHERE name = '레몬 젤리';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 9, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '생레몬 슬라이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 9, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 9, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 9, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- T-005: 유자차(hot) (메뉴 ID 10)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 10, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 10, raw_material_id, 90.0 FROM RAW_MATERIAL WHERE name = '유자청(씨 제거)';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 10, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '레몬 슬라이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 10, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '16oz 핫컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 10, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '플랫 리드';

-- SMD-001: 할메가커피 스무디 (메뉴 ID 11)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 11, raw_material_id, 150.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 11, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 11, raw_material_id, 80.0 FROM RAW_MATERIAL WHERE name = '할메가 전용 파우더';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 11, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 11, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 11, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- SMD-002: 귤 톡톡 젤리 스무디 (메뉴 ID 12)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 12, raw_material_id, 120.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 12, raw_material_id, 80.0 FROM RAW_MATERIAL WHERE name = '감귤 농축 베이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 12, raw_material_id, 70.0 FROM RAW_MATERIAL WHERE name = '워터 젤리 (감귤)';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 12, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '건조 감귤칩';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 12, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 12, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 12, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- SMD-003: 코코넛커피 스무디 (메뉴 ID 13)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 13, raw_material_id, 100.0 FROM RAW_MATERIAL WHERE name = '우유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 13, raw_material_id, 60.0 FROM RAW_MATERIAL WHERE name = '코코넛 크림 베이스';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 13, raw_material_id, 14.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 1.5 shot
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 13, raw_material_id, 20.0 FROM RAW_MATERIAL WHERE name = '연유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 13, raw_material_id, 5.0 FROM RAW_MATERIAL WHERE name = '코코넛 칩';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 13, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 13, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 13, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- SMD-004: 골드망고 스무디 (메뉴 ID 14)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 14, raw_material_id, 150.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 14, raw_material_id, 100.0 FROM RAW_MATERIAL WHERE name = '골드망고 퓨레';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 14, raw_material_id, 20.0 FROM RAW_MATERIAL WHERE name = '과당 시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 14, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 14, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 14, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- SMD-005: 블루베리 요거트 스무디 (메뉴 ID 15)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 15, raw_material_id, 120.0 FROM RAW_MATERIAL WHERE name = '우유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 15, raw_material_id, 60.0 FROM RAW_MATERIAL WHERE name = '요거트 파우더';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 15, raw_material_id, 60.0 FROM RAW_MATERIAL WHERE name = '블루베리 퓨레';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 15, raw_material_id, 350.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 15, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 15, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '돔 리드';

-- ============================================
-- 커피 메뉴 레시피 매핑 (메뉴 ID 16-20)
-- ============================================

-- cof-001: 아메리카노(ice) (메뉴 ID 16)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 16, raw_material_id, 500.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 16, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot = 18g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 16, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 16, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- cof-002: 꿀아메리카노(ice) (메뉴 ID 17)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 17, raw_material_id, 480.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 17, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot = 18g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 17, raw_material_id, 20.0 FROM RAW_MATERIAL WHERE name = '꿀';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 17, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 17, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- cof-003: 헤이즐넛아메리카노(ice) (메뉴 ID 18)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 18, raw_material_id, 450.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 18, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot = 18g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 18, raw_material_id, 30.0 FROM RAW_MATERIAL WHERE name = '헤이즐넛 시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 18, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 18, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- cof-004: 바닐라아메리카노(ice) (메뉴 ID 19)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 19, raw_material_id, 450.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 19, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot = 18g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 19, raw_material_id, 30.0 FROM RAW_MATERIAL WHERE name = '바닐라 시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 19, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 19, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- cof-005: 메가리카노(ice) (메뉴 ID 20)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 20, raw_material_id, 700.0 FROM RAW_MATERIAL WHERE name = '물';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 20, raw_material_id, 27.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 3 shot = 27g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 20, raw_material_id, 250.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 20, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '32oz 메가컵';

-- ============================================
-- 라떼 메뉴 레시피 매핑 (메뉴 ID 21-25)
-- ============================================

-- lat-001: 카페라떼(ice) (메뉴 ID 21)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 21, raw_material_id, 450.0 FROM RAW_MATERIAL WHERE name = '우유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 21, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot = 18g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 21, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 21, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- lat-002: 녹차라떼(ice) (메뉴 ID 22)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 22, raw_material_id, 400.0 FROM RAW_MATERIAL WHERE name = '우유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 22, raw_material_id, 15.0 FROM RAW_MATERIAL WHERE name = '말차 파우더';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 22, raw_material_id, 20.0 FROM RAW_MATERIAL WHERE name = '설탕 시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 22, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 22, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- lat-003: 바닐라라떼(ice) (메뉴 ID 23)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 23, raw_material_id, 420.0 FROM RAW_MATERIAL WHERE name = '우유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 23, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot = 18g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 23, raw_material_id, 30.0 FROM RAW_MATERIAL WHERE name = '바닐라 시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 23, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 23, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- lat-004: 헤이즐넛라떼(ice) (메뉴 ID 24)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 24, raw_material_id, 420.0 FROM RAW_MATERIAL WHERE name = '우유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 24, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot = 18g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 24, raw_material_id, 30.0 FROM RAW_MATERIAL WHERE name = '헤이즐넛 시럽';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 24, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 24, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- lat-005: 연유라떼(ice) (메뉴 ID 25)
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 25, raw_material_id, 400.0 FROM RAW_MATERIAL WHERE name = '우유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 25, raw_material_id, 18.0 FROM RAW_MATERIAL WHERE name = '에스프레소 원두';  -- 2 shot = 18g
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 25, raw_material_id, 40.0 FROM RAW_MATERIAL WHERE name = '연유';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 25, raw_material_id, 200.0 FROM RAW_MATERIAL WHERE name = '얼음';
INSERT INTO RECIPE_MAPPING (menu_id, raw_material_id, required_quantity) 
SELECT 25, raw_material_id, 1.0 FROM RAW_MATERIAL WHERE name = '24oz 아이스컵';

-- ============================================
-- 옵션 매핑 데이터
-- 처리방식이 "추가"인 옵션만 포함
-- 옵션명은 정확히 일치해야 함 (클라이언트에서 전달되는 옵션명과 동일)
-- ============================================

-- 샷 추가 옵션
INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '샷추가(+600)', raw_material_id, 9.0, 'g' FROM RAW_MATERIAL WHERE name = '에스프레소 원두';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '2샷추가(+1200)', raw_material_id, 18.0, 'g' FROM RAW_MATERIAL WHERE name = '에스프레소 원두';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '디카페인 샷 추가(+1000)', raw_material_id, 9.0, 'g' FROM RAW_MATERIAL WHERE name = '디카페인 원두';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '디카페인 2샷 추가(+2000)', raw_material_id, 18.0, 'g' FROM RAW_MATERIAL WHERE name = '디카페인 원두';

-- 시럽 추가 옵션
INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '바닐라시럽추가(+500)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '바닐라 시럽';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '카라멜시럽추가(+500)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '카라멜 시럽';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '헤이즐넛시럽추가(+500)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '헤이즐넛 시럽';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '시럽추가(+500)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '복숭아 농축시럽';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '시럽추가(+500)', raw_material_id, 15.0, 'g' FROM RAW_MATERIAL WHERE name = '레몬 시럽';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '시럽추가(+500)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '자몽 베이스';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '시럽추가(+500)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '레몬 농축 베이스';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '시럽추가(바닐라 등)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '바닐라 시럽';

-- 꿀 추가 옵션
INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '꿀추가(+700)', raw_material_id, 15.0, 'g' FROM RAW_MATERIAL WHERE name = '꿀';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '꿀추가(+700)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '꿀';

-- 연유 추가 옵션
INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '연유추가(+700)', raw_material_id, 30.0, 'g' FROM RAW_MATERIAL WHERE name = '연유';

-- 토핑 추가 옵션
INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '휘핑추가(+500)', raw_material_id, 40.0, 'g' FROM RAW_MATERIAL WHERE name = '휘핑크림';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '휘핑추가(+500)', raw_material_id, 40.0, 'g' FROM RAW_MATERIAL WHERE name = '휘핑가스/크림';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '타피오카 펄 추가(+700)', raw_material_id, 50.0, 'g' FROM RAW_MATERIAL WHERE name = '타피오카펄';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '타피오카 펄 추가(+700)', raw_material_id, 50.0, 'g' FROM RAW_MATERIAL WHERE name = '타피오카 펄';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '타피오카 펄(+700)', raw_material_id, 50.0, 'g' FROM RAW_MATERIAL WHERE name = '타피오카 펄';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '요거젤라또(+700)', raw_material_id, 50.0, 'g' FROM RAW_MATERIAL WHERE name = '요거트 아이스크림';

-- 과육 추가 옵션
INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '과육추가(+500)', raw_material_id, 30.0, 'g' FROM RAW_MATERIAL WHERE name = '자몽 과육';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '과육추가(+500)', raw_material_id, 20.0, 'g' FROM RAW_MATERIAL WHERE name = '유자청(씨 제거)';

-- 슬라이스 추가 옵션
INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '레몬슬라이스추가(+300)', raw_material_id, 1.0, 'ea' FROM RAW_MATERIAL WHERE name = '생레몬 슬라이스';

-- 대체 옵션 (스테비아, 디카페인)
INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '스테비아(+600)', raw_material_id, -80.0, 'g' FROM RAW_MATERIAL WHERE name = '할메가 전용 파우더';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '스테비아(+600)', raw_material_id, 80.0, 'g' FROM RAW_MATERIAL WHERE name = '저당 할메가 파우더';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '디카페인(+1000)', raw_material_id, -9.0, 'g' FROM RAW_MATERIAL WHERE name = '에스프레소 원두';

INSERT INTO OPTION_MAPPING (option_name, raw_material_id, additional_quantity, unit) 
SELECT '디카페인(+1000)', raw_material_id, 9.0, 'g' FROM RAW_MATERIAL WHERE name = '디카페인 원두';
