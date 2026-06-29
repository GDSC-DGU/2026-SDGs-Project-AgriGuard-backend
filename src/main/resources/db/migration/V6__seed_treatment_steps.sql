-- Treatment steps seed data for all 20 disease keys defined in AI pipeline.py

INSERT INTO treatment_steps (id, disease_name, step_order, title, description, chemical, created_at) VALUES

-- pepper_anthracnose (고추탄저병)
(gen_random_uuid(), 'pepper_anthracnose', 1, '발병 과실 즉시 제거', '탄저병 증상이 있는 과실을 모두 따서 멀리 매립하거나 소각합니다. 발병 잔재물이 전염원이 되므로 밭 밖으로 반출합니다.', NULL, NOW()),
(gen_random_uuid(), 'pepper_anthracnose', 2, '등록 살균제 살포', '강우 전후 또는 7~10일 간격으로 약제를 살포합니다. 약제 저항성 방지를 위해 계통이 다른 약제를 교대로 사용합니다.', '아족시스트로빈 수화제, 프로피네브 수화제', NOW()),
(gen_random_uuid(), 'pepper_anthracnose', 3, '수확기 관리', '과실 수확 시 상처가 생기지 않도록 주의하고, 수확 후 서늘하고 통풍이 잘 되는 곳에 보관합니다.', NULL, NOW()),

-- pepper_powdery_mildew (고추흰가루병)
(gen_random_uuid(), 'pepper_powdery_mildew', 1, '이병 잎·줄기 제거', '흰가루 증상 부위를 조기에 제거하여 전염 확산을 막습니다. 제거한 잎은 밭 밖에서 소각합니다.', NULL, NOW()),
(gen_random_uuid(), 'pepper_powdery_mildew', 2, '살균제 살포', '증상 초기에 7일 간격으로 약제를 잎 앞뒤 고루 살포합니다.', '마이클로뷰타닐 유제, 트리플록시스트로빈 수화제', NOW()),
(gen_random_uuid(), 'pepper_powdery_mildew', 3, '통풍·환경 개선', '밀식 재배를 피하고 질소 과다 시비를 줄여 연약한 식물체 생육을 억제합니다.', NULL, NOW()),

-- radish_black_spot (무검은무늬병)
(gen_random_uuid(), 'radish_black_spot', 1, '이병 잎 조기 제거', '검은 반점이 나타난 잎을 제거하여 포장 내 전염원을 줄입니다.', NULL, NOW()),
(gen_random_uuid(), 'radish_black_spot', 2, '약제 방제', '발병 초기에 등록 약제를 7~10일 간격으로 살포합니다.', '이프로디온 수화제, 플루디옥소닐 수화제', NOW()),
(gen_random_uuid(), 'radish_black_spot', 3, '건전 종자 사용', '다음 재배 시 무병 종자를 사용하고, 종자 소독을 실시합니다.', NULL, NOW()),

-- napa_cabbage_black_rot (배추검음썩음병)
(gen_random_uuid(), 'napa_cabbage_black_rot', 1, '이병주 제거 및 소각', '검음썩음병 증상이 있는 식물체를 즉시 뽑아 소각하고 주변 흙을 소독합니다.', NULL, NOW()),
(gen_random_uuid(), 'napa_cabbage_black_rot', 2, '동제 살포', '발병 초기 구리 계열 약제를 살포하고 배수 관리를 철저히 합니다.', '수산화구리 수화제, 옥시테트라사이클린 수화제', NOW()),
(gen_random_uuid(), 'napa_cabbage_black_rot', 3, '배수 및 윤작', '물이 잘 빠지도록 두둑을 높이고, 십자화과 이외의 작물과 3년 이상 윤작합니다.', NULL, NOW()),

-- napa_cabbage_downy_mildew (배추노균병)
(gen_random_uuid(), 'napa_cabbage_downy_mildew', 1, '이병 잎 제거', '노균 증상 잎을 조기에 제거해 포자 비산을 차단합니다.', NULL, NOW()),
(gen_random_uuid(), 'napa_cabbage_downy_mildew', 2, '예방적 약제 살포', '기온이 낮고 습할 때 발생이 많으므로 기상 예보를 보고 예방 살포합니다.', '포세틸알루미늄 수화제, 디메토모르프 수화제', NOW()),
(gen_random_uuid(), 'napa_cabbage_downy_mildew', 3, '밀식 재배 지양', '통풍이 잘 되도록 적정 재식 간격을 유지합니다.', NULL, NOW()),

-- zucchini_downy_mildew (애호박노균병)
(gen_random_uuid(), 'zucchini_downy_mildew', 1, '이병 잎 제거 및 소각', '노균 증상 잎을 즉시 제거하고 포장 밖에서 처리합니다.', NULL, NOW()),
(gen_random_uuid(), 'zucchini_downy_mildew', 2, '살균제 살포', '예방 위주로 5~7일 간격 살포하며, 비가 온 뒤에는 추가로 살포합니다.', '만코제브 수화제, 사이목사닐 수화제', NOW()),
(gen_random_uuid(), 'zucchini_downy_mildew', 3, '습도 관리', '과습 환경을 피하고, 시설 재배 시 환기를 강화합니다.', NULL, NOW()),

-- zucchini_powdery_mildew (애호박흰가루병)
(gen_random_uuid(), 'zucchini_powdery_mildew', 1, '이병 부위 제거', '흰가루 증상 부위를 제거하여 포자 확산을 차단합니다.', NULL, NOW()),
(gen_random_uuid(), 'zucchini_powdery_mildew', 2, '살균제 교대 살포', '저항성 방지를 위해 계통이 다른 약제를 교대로 7일 간격 살포합니다.', '헥사코나졸 유탁제, 펜부코나졸 유제', NOW()),
(gen_random_uuid(), 'zucchini_powdery_mildew', 3, '균형 시비', '질소 과다를 피하고 칼리·인산을 균형 있게 시비합니다.', NULL, NOW()),

-- cabbage_sclerotinia_rot (양배추균핵병)
(gen_random_uuid(), 'cabbage_sclerotinia_rot', 1, '이병주 제거', '균핵이 형성된 줄기·잎을 뽑아 소각하고 토양 전염원을 줄입니다.', NULL, NOW()),
(gen_random_uuid(), 'cabbage_sclerotinia_rot', 2, '약제 토양 처리 및 경엽 살포', '발병 초기 등록 약제를 지제부에 관주 또는 살포합니다.', '보스칼리드 수화제, 이프로디온 수화제', NOW()),
(gen_random_uuid(), 'cabbage_sclerotinia_rot', 3, '윤작 및 배수', '십자화과와 콩과 이외의 작물과 윤작하고, 과습하지 않도록 배수 시설을 정비합니다.', NULL, NOW()),

-- cabbage_soft_rot (양배추무름병)
(gen_random_uuid(), 'cabbage_soft_rot', 1, '이병주 조기 제거', '무름 증상이 있는 식물체를 뽑아 포장 외부에서 소각합니다.', NULL, NOW()),
(gen_random_uuid(), 'cabbage_soft_rot', 2, '세균성 약제 살포', '발병 초기 구리계 살균제를 경엽 및 지제부에 살포합니다.', '수산화구리 수화제, 스트렙토마이신 수화제', NOW()),
(gen_random_uuid(), 'cabbage_soft_rot', 3, '상처 관리 및 배수', '수확·작업 중 식물체 상처를 최소화하고, 배수 불량 포장은 두둑을 높입니다.', NULL, NOW()),

-- cucumber_downy_mildew (오이노균병)
(gen_random_uuid(), 'cucumber_downy_mildew', 1, '이병 잎 제거', '잎 뒷면에 회색 곰팡이가 생긴 잎을 즉시 제거합니다.', NULL, NOW()),
(gen_random_uuid(), 'cucumber_downy_mildew', 2, '예방 살균제 살포', '강우 전후 및 5~7일 간격으로 약제를 살포합니다.', '포세틸알루미늄 수화제, 프로파모카브 액제', NOW()),
(gen_random_uuid(), 'cucumber_downy_mildew', 3, '환기 및 온도 관리', '시설 재배 시 야간 저온·다습 조건을 피하도록 환기합니다.', NULL, NOW()),

-- cucumber_powdery_mildew (오이흰가루병)
(gen_random_uuid(), 'cucumber_powdery_mildew', 1, '이병 잎 제거', '흰 분말이 덮인 잎을 제거하여 2차 전염을 차단합니다.', NULL, NOW()),
(gen_random_uuid(), 'cucumber_powdery_mildew', 2, '살균제 살포', '발병 초기 7일 간격으로 약제를 살포하며 약제 계통을 교대 사용합니다.', '트리플록시스트로빈 수화제, 미클로뷰타닐 유제', NOW()),
(gen_random_uuid(), 'cucumber_powdery_mildew', 3, '적정 재식 간격 유지', '과도한 밀식을 피해 통풍을 좋게 합니다.', NULL, NOW()),

-- soybean_bacterial_blight (콩불마름병)
(gen_random_uuid(), 'soybean_bacterial_blight', 1, '이병 부위 제거', '갈변·수침상 반점이 생긴 잎·줄기를 제거하여 전염원을 줄입니다.', NULL, NOW()),
(gen_random_uuid(), 'soybean_bacterial_blight', 2, '구리계 약제 살포', '발병 초기 구리계 살균제를 7~10일 간격으로 살포합니다.', '수산화구리 수화제, 옥시염화구리 수화제', NOW()),
(gen_random_uuid(), 'soybean_bacterial_blight', 3, '종자 소독 및 윤작', '파종 전 종자 소독을 실시하고 비기주 작물과 2년 이상 윤작합니다.', NULL, NOW()),

-- soybean_leaf_spot (콩점무늬병)
(gen_random_uuid(), 'soybean_leaf_spot', 1, '이병 잎 제거', '점무늬가 생긴 잎을 조기에 제거하여 포자 확산을 막습니다.', NULL, NOW()),
(gen_random_uuid(), 'soybean_leaf_spot', 2, '살균제 살포', '발병 초기에 7~10일 간격으로 약제를 살포합니다.', '만코제브 수화제, 클로로탈로닐 수화제', NOW()),
(gen_random_uuid(), 'soybean_leaf_spot', 3, '배수 및 밀도 관리', '배수를 개선하고 밀식을 피해 통기성을 높입니다.', NULL, NOW()),

-- tomato_leaf_blight (토마토잎마름병)
(gen_random_uuid(), 'tomato_leaf_blight', 1, '이병 잎 제거 및 소각', '갈색 마름 증상이 있는 잎을 즉시 제거하고 포장 밖에서 소각합니다.', NULL, NOW()),
(gen_random_uuid(), 'tomato_leaf_blight', 2, '살균제 예방·치료 살포', '장마철이나 강우 잦은 시기 전에 예방 살포하고, 발병 후에는 치료 효과 약제를 사용합니다.', '만코제브 수화제, 아족시스트로빈 수화제', NOW()),
(gen_random_uuid(), 'tomato_leaf_blight', 3, '균형 시비 및 통풍', '질소 과다를 피하고 통풍이 잘 되도록 순지르기와 유인을 실시합니다.', NULL, NOW()),

-- green_onion_black_spot (파검은무늬병)
(gen_random_uuid(), 'green_onion_black_spot', 1, '이병 부위 제거', '검은 반점이 생긴 잎을 조기에 제거하고 포장 위생을 철저히 합니다.', NULL, NOW()),
(gen_random_uuid(), 'green_onion_black_spot', 2, '살균제 살포', '발병 초기 7~10일 간격으로 약제를 살포합니다.', '이프로디온 수화제, 플루디옥소닐 수화제', NOW()),
(gen_random_uuid(), 'green_onion_black_spot', 3, '밀도 관리', '과밀 재배를 피하고 통풍을 좋게 합니다.', NULL, NOW()),

-- green_onion_downy_mildew (파노균병)
(gen_random_uuid(), 'green_onion_downy_mildew', 1, '이병 잎 제거', '잎 표면의 황화·곰팡이 증상 부위를 즉시 제거합니다.', NULL, NOW()),
(gen_random_uuid(), 'green_onion_downy_mildew', 2, '살균제 살포', '발병 전 예방 위주로 5~7일 간격 살포합니다.', '포세틸알루미늄 수화제, 디메토모르프 수화제', NOW()),
(gen_random_uuid(), 'green_onion_downy_mildew', 3, '배수 및 습도 관리', '두둑을 높여 과습을 방지하고 통풍을 개선합니다.', NULL, NOW()),

-- green_onion_rust (파녹병)
(gen_random_uuid(), 'green_onion_rust', 1, '이병 잎 제거', '녹색·주황색 포자 덩어리가 생긴 잎을 조기에 제거합니다.', NULL, NOW()),
(gen_random_uuid(), 'green_onion_rust', 2, '살균제 살포', '발병 초기에 7일 간격으로 약제를 살포합니다.', '트리플록시스트로빈 수화제, 테부코나졸 유탁제', NOW()),
(gen_random_uuid(), 'green_onion_rust', 3, '재배 환경 개선', '연작을 피하고 밀식 재배를 지양하여 통풍을 좋게 합니다.', NULL, NOW()),

-- pumpkin_downy_mildew (호박노균병)
(gen_random_uuid(), 'pumpkin_downy_mildew', 1, '이병 잎 제거', '잎 뒷면에 회보라색 곰팡이가 형성된 잎을 즉시 제거합니다.', NULL, NOW()),
(gen_random_uuid(), 'pumpkin_downy_mildew', 2, '살균제 살포', '강우 전후 및 5~7일 간격으로 예방·치료 약제를 살포합니다.', '포세틸알루미늄 수화제, 사이목사닐 수화제', NOW()),
(gen_random_uuid(), 'pumpkin_downy_mildew', 3, '시설 환기 및 습도 조절', '시설 재배 시 환기를 강화하고 야간 다습 조건을 피합니다.', NULL, NOW()),

-- pumpkin_powdery_mildew (호박흰가루병)
(gen_random_uuid(), 'pumpkin_powdery_mildew', 1, '이병 부위 제거', '흰가루 증상 부위를 빠르게 제거하여 포자 확산을 막습니다.', NULL, NOW()),
(gen_random_uuid(), 'pumpkin_powdery_mildew', 2, '살균제 교대 살포', '7일 간격으로 계통이 다른 약제를 교대 사용합니다.', '헥사코나졸 유탁제, 마이클로뷰타닐 유제', NOW()),
(gen_random_uuid(), 'pumpkin_powdery_mildew', 3, '균형 시비 및 통풍', '질소 과다를 피하고 통풍을 좋게 하여 발병 환경을 개선합니다.', NULL, NOW());
