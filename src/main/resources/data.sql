-- =====================================================================
-- 초기 데이터 (서버가 켜질 때마다 실행된다 → 몇 번 실행돼도 중복되지 않게 작성할 것)
-- 테이블은 JPA(ddl-auto)가 먼저 만들고, 그다음 이 파일이 실행된다
--   (application.properties 의 spring.jpa.defer-datasource-initialization=true)
-- =====================================================================

-- ---------------------------------------------------------------------
-- 관리자 계정은 여기서 넣지 않는다 → security/AdminAccountInitializer 가 설정값으로 만든다
--   (h2: application-h2.properties 의 개발용 비밀번호 / mysql: 환경 변수 ADMIN_PASSWORD)
-- ---------------------------------------------------------------------

-- ---------------------------------------------------------------------
-- 사주 해석 문장 (규칙 6: 화면에서 수정하지 않고 이 파일로만 관리)
--   문장을 고치려면 아래 내용을 바꾸고 서버를 다시 켜면 된다.
--   매번 지우고 다시 넣으므로 중복되지 않는다. (다른 테이블이 이 표의 id를 참조하지 않음)
--   category 값은 InterpretationCategory, code 값은 Ohaeng / IljinRelation 이름과 같아야 한다.
-- ---------------------------------------------------------------------
DELETE FROM interpretation;

-- 원국에 없는 오행 (메인: 오행 분포 아래 문장)
INSERT INTO interpretation (category, code, content) VALUES
('OHAENG_MISSING', 'WOOD',  '새로 시작하는 힘과 성장의 기운이 약한 편이에요. 계획을 작게 쪼개 하나씩 시작해 보세요.'),
('OHAENG_MISSING', 'FIRE',  '드러내고 표현하는 열정이 아쉬운 편이에요. 마음에 든 일은 조금 더 소리 내어 말해 보세요.'),
('OHAENG_MISSING', 'EARTH', '중심을 잡아 주는 안정의 기운이 약한 편이에요. 규칙적인 생활이 큰 힘이 됩니다.'),
('OHAENG_MISSING', 'METAL', '맺고 끊는 결단의 기운이 약한 편이에요. 정리 정돈과 마감 날짜를 정해 두면 도움이 됩니다.'),
('OHAENG_MISSING', 'WATER', '깊이 생각하고 쉬어 가는 기운이 약한 편이에요. 혼자만의 시간을 일부러 챙겨 보세요.');

-- 3글자 이상으로 강한 오행
INSERT INTO interpretation (category, code, content) VALUES
('OHAENG_STRONG', 'WOOD',  '뻗어 나가려는 힘이 강해요. 추진력은 좋지만 한 번에 여러 일을 벌이지 않도록 조심하세요.'),
('OHAENG_STRONG', 'FIRE',  '열정과 표현력이 넘쳐요. 분위기를 밝히는 힘이 있지만 쉽게 지치지 않게 속도를 조절하세요.'),
('OHAENG_STRONG', 'EARTH', '믿음직하고 끈기가 있어요. 다만 변화가 필요할 때 너무 오래 머무르지 않도록 해 보세요.'),
('OHAENG_STRONG', 'METAL', '원칙과 판단력이 뚜렷해요. 가끔은 기준을 느슨하게 풀어 주면 관계가 편해집니다.'),
('OHAENG_STRONG', 'WATER', '생각이 깊고 유연해요. 고민이 길어질 땐 작은 행동부터 옮겨 보세요.');

-- 고른 분포
INSERT INTO interpretation (category, code, content) VALUES
('OHAENG_BALANCED', 'ALL', '다섯 기운이 비교적 고르게 놓여 있어요. 상황에 맞춰 힘을 나눠 쓰는 균형감이 장점입니다.');

-- 오늘 일진이 비어 있던 오행을 채워 줄 때 (메인: 오늘 일진 한 줄)
INSERT INTO interpretation (category, code, content) VALUES
('ILJIN_FILL', 'WOOD',  '비어 있던 목(木) 기운을 채워 주는 날'),
('ILJIN_FILL', 'FIRE',  '비어 있던 화(火) 기운을 채워 주는 날'),
('ILJIN_FILL', 'EARTH', '비어 있던 토(土) 기운을 채워 주는 날'),
('ILJIN_FILL', 'METAL', '비어 있던 금(金) 기운을 채워 주는 날'),
('ILJIN_FILL', 'WATER', '비어 있던 수(水) 기운을 채워 주는 날');

-- 오늘 일진 천간과 내 일간의 관계
INSERT INTO interpretation (category, code, content) VALUES
('ILJIN_RELATION', 'SAME',     '나와 같은 기운이 들어오는 날. 마음 맞는 사람과 함께하면 힘이 두 배'),
('ILJIN_RELATION', 'RESOURCE', '나를 받쳐 주는 기운이 들어오는 날. 배우고 도움받기 좋은 하루'),
('ILJIN_RELATION', 'OUTPUT',   '내 기운이 밖으로 흘러가는 날. 표현하고 만들어 내기 좋은 하루'),
('ILJIN_RELATION', 'WEALTH',   '내가 다스리는 기운이 들어오는 날. 정리하고 챙기면 결실이 보이는 하루'),
('ILJIN_RELATION', 'OFFICER',  '나를 다잡는 기운이 들어오는 날. 약속과 규칙을 지키면 평가가 오르는 하루');

-- ---------------------------------------------------------------------
-- 오늘의 운세 (메인). 오늘 일진 천간이 나(일간)에게 어떤 십성인지(code = SipSeong 이름)로 문장을 고른다.
-- 별점·행운 요소 규칙은 service/saju/TodayFortuneRules
-- ---------------------------------------------------------------------
INSERT INTO interpretation (category, code, content) VALUES
('TODAY_TOTAL', 'BIGYEON',   '나와 같은 기운이 곁에 있는 날이에요. 혼자보다 함께할 때 일이 빨리 풀려요.'),
('TODAY_TOTAL', 'GEOPJAE',   '은근한 경쟁이 붙는 날이에요. 이기려 하기보다 내 페이스를 지키면 손해가 없어요.'),
('TODAY_TOTAL', 'SIKSIN',    '마음에 여유가 생기는 날이에요. 좋아하는 일을 하면 실력이 자연스럽게 드러나요.'),
('TODAY_TOTAL', 'SANGGWAN',  '할 말이 많아지는 날이에요. 아이디어는 살리되 말투는 한 번 다듬어서 꺼내세요.'),
('TODAY_TOTAL', 'PYEONJAE',  '움직이는 만큼 기회가 생기는 날이에요. 미뤄 둔 약속이나 지원서를 꺼내 보세요.'),
('TODAY_TOTAL', 'JEONGJAE',  '차근차근 챙긴 만큼 돌아오는 날이에요. 할 일 목록을 하나씩 지워 나가세요.'),
('TODAY_TOTAL', 'PYEONGWAN', '해야 할 일이 몰려오는 날이에요. 우선순위 세 개만 정하면 압박이 줄어들어요.'),
('TODAY_TOTAL', 'JEONGGWAN', '약속과 규칙이 나를 돋보이게 하는 날이에요. 맡은 일을 제때 끝내면 평가가 올라요.'),
('TODAY_TOTAL', 'PYEONIN',   '촉이 좋아지는 날이에요. 남들과 다른 생각이 떠오르면 메모해 두세요.'),
('TODAY_TOTAL', 'JEONGIN',   '도움의 손길이 가까운 날이에요. 모르는 건 혼자 끙끙대지 말고 물어보세요.');

INSERT INTO interpretation (category, code, content) VALUES
('TODAY_LOVE', 'BIGYEON',   '친구 같은 편안함이 커지는 날. 공통 관심사로 이야기를 시작해 보세요.'),
('TODAY_LOVE', 'GEOPJAE',   '자존심 싸움이 생기기 쉬운 날. 먼저 한 발 물러서는 쪽이 결국 이겨요.'),
('TODAY_LOVE', 'SIKSIN',    '편하게 웃는 모습이 가장 매력적인 날. 가벼운 산책이나 밥 약속이 잘 어울려요.'),
('TODAY_LOVE', 'SANGGWAN',  '표현력이 살아나는 날. 다만 장난이 지나치면 서운해할 수 있으니 선을 지켜요.'),
('TODAY_LOVE', 'PYEONJAE',  '새로운 사람을 만날 기회가 많은 날. 동아리나 모임 자리에 얼굴을 비춰 보세요.'),
('TODAY_LOVE', 'JEONGJAE',  '꾸준한 마음이 통하는 날. 작은 약속을 지키는 게 큰 이벤트보다 와닿아요.'),
('TODAY_LOVE', 'PYEONGWAN', '상대에게 끌려다니기 쉬운 날. 내 일정과 기분도 똑같이 소중하게 챙기세요.'),
('TODAY_LOVE', 'JEONGGWAN', '믿음이 쌓이는 날. 진지한 대화를 나누기 좋은 타이밍이에요.'),
('TODAY_LOVE', 'PYEONIN',   '혼자 생각이 많아지는 날. 답장 속도로 마음을 짐작하지 말고 직접 물어보세요.'),
('TODAY_LOVE', 'JEONGIN',   '챙김을 받는 날. 고마운 마음을 한마디라도 표현하면 관계가 더 따뜻해져요.');

INSERT INTO interpretation (category, code, content) VALUES
('TODAY_MONEY', 'BIGYEON',   'N빵과 모임 지출이 늘기 쉬운 날. 미리 오늘 쓸 금액을 정해 두세요.'),
('TODAY_MONEY', 'GEOPJAE',   '충동 지출이 가장 조심스러운 날. 장바구니에 담고 하루 기다려 보세요.'),
('TODAY_MONEY', 'SIKSIN',    '맛있는 데 쓰는 돈이 아깝지 않은 날. 기분 좋은 소비는 적당히 즐겨도 좋아요.'),
('TODAY_MONEY', 'SANGGWAN',  '재능이 돈이 될 수 있는 날. 과외·알바·공모전 소식을 한번 찾아보세요.'),
('TODAY_MONEY', 'PYEONJAE',  '뜻밖의 수입이나 할인 기회가 보이는 날. 다만 큰 결제는 한 번 더 비교해 보세요.'),
('TODAY_MONEY', 'JEONGJAE',  '모으는 힘이 좋은 날. 가계부를 정리하거나 작은 저축을 시작하기 좋아요.'),
('TODAY_MONEY', 'PYEONGWAN', '나가야 할 돈이 생기기 쉬운 날. 고정 지출과 결제일을 확인해 두세요.'),
('TODAY_MONEY', 'JEONGGWAN', '계획대로 쓰면 탈이 없는 날. 정해 둔 예산 안에서만 움직이세요.'),
('TODAY_MONEY', 'PYEONIN',   '돈 생각보다 다른 데 마음이 가는 날. 구독 결제처럼 새는 돈만 점검해 보세요.'),
('TODAY_MONEY', 'JEONGIN',   '주변의 도움이 돈으로 이어질 수 있는 날. 장학금·지원 사업 공지를 챙겨 보세요.');

INSERT INTO interpretation (category, code, content) VALUES
('TODAY_STUDY', 'BIGYEON',   '스터디 메이트와 함께하면 집중이 잘 되는 날. 서로 문제를 내 보세요.'),
('TODAY_STUDY', 'GEOPJAE',   '남의 진도가 신경 쓰이는 날. 비교 대신 오늘 할 분량만 끝내면 충분해요.'),
('TODAY_STUDY', 'SIKSIN',    '좋아하는 과목부터 손대면 흐름을 타는 날. 정리 노트를 만들기 좋아요.'),
('TODAY_STUDY', 'SANGGWAN',  '외우기보다 내 말로 설명하기가 잘 되는 날. 발표 준비나 과제 글쓰기에 좋아요.'),
('TODAY_STUDY', 'PYEONJAE',  '집중이 흩어지기 쉬운 날. 25분 공부, 5분 휴식처럼 짧게 끊어 가세요.'),
('TODAY_STUDY', 'JEONGJAE',  '꾸준함이 빛나는 날. 밀린 복습을 차례대로 해치우기 좋아요.'),
('TODAY_STUDY', 'PYEONGWAN', '마감과 시험이 나를 끌어올리는 날. 긴장감을 집중력으로 바꿔 보세요.'),
('TODAY_STUDY', 'JEONGGWAN', '시험·발표·면접에 가장 좋은 날. 준비한 대로만 해도 좋은 평가를 받아요.'),
('TODAY_STUDY', 'PYEONIN',   '혼자 깊이 파고들기 좋은 날. 어려운 개념 하나를 끝까지 이해해 보세요.'),
('TODAY_STUDY', 'JEONGIN',   '배운 게 쏙쏙 들어오는 날. 교수님이나 선배에게 질문하면 큰 도움을 받아요.');

-- 오늘 일진 지지와 내 일지의 관계 (code = BranchRelation 이름)
INSERT INTO interpretation (category, code, content) VALUES
('TODAY_BRANCH', 'YUKHAP', '오늘의 지지가 내 일지와 육합이라 사람 운이 좋아요. 만남과 협업에 힘을 실어 보세요.'),
('TODAY_BRANCH', 'SAMHAP', '오늘의 지지가 내 일지와 삼합이라 흐름이 순해요. 여럿이 하는 일이 잘 맞아떨어져요.'),
('TODAY_BRANCH', 'SAME',   '오늘의 지지가 내 일지와 같아 익숙한 하루예요. 평소 루틴을 지키면 안정적이에요.'),
('TODAY_BRANCH', 'NORMAL', '오늘의 지지와 내 일지 사이에 큰 출렁임은 없어요. 계획한 대로 움직이면 충분해요.'),
('TODAY_BRANCH', 'CHUNG',  '오늘의 지지가 내 일지와 충이라 변수가 생기기 쉬워요. 일정에 여유를 두고 말은 한 번 더 고르세요.');

-- ---------------------------------------------------------------------
-- 일간 성격 유형 (/types). code = 일간 천간 (GAP=甲 … GYE=癸)
-- 잘 맞는 유형(천간합·정인·겁재)은 문장이 아니라 계산으로 정한다 (DayMasterTypeService)
-- ---------------------------------------------------------------------
INSERT INTO interpretation (category, code, content) VALUES
('TYPE_NAME', 'GAP',    '큰 나무형'),
('TYPE_NAME', 'EUL',    '꽃·덩굴형'),
('TYPE_NAME', 'BYEONG', '태양형'),
('TYPE_NAME', 'JEONG',  '촛불형'),
('TYPE_NAME', 'MU',     '큰 산형'),
('TYPE_NAME', 'GI',     '논밭형'),
('TYPE_NAME', 'GYEONG', '바위·강철형'),
('TYPE_NAME', 'SIN',    '보석형'),
('TYPE_NAME', 'IM',     '바다형'),
('TYPE_NAME', 'GYE',    '이슬비형');

INSERT INTO interpretation (category, code, content) VALUES
('TYPE_SUMMARY', 'GAP',    '하늘로 곧게 뻗는 큰 나무처럼, 앞장서서 길을 여는 리더'),
('TYPE_SUMMARY', 'EUL',    '바람에 휘어도 꺾이지 않는 덩굴처럼, 어디서든 뿌리내리는 적응가'),
('TYPE_SUMMARY', 'BYEONG', '모두를 고르게 비추는 태양처럼, 있는 것만으로 분위기가 밝아지는 사람'),
('TYPE_SUMMARY', 'JEONG',  '어둠 속 촛불처럼, 가까운 사람을 조용히 따뜻하게 밝히는 사람'),
('TYPE_SUMMARY', 'MU',     '흔들리지 않는 큰 산처럼, 곁에 있으면 든든한 중심'),
('TYPE_SUMMARY', 'GI',     '씨앗을 키우는 논밭처럼, 사람과 일을 세심하게 길러 내는 사람'),
('TYPE_SUMMARY', 'GYEONG', '단단한 바위와 강철처럼, 결단이 빠르고 의리가 있는 승부사'),
('TYPE_SUMMARY', 'SIN',    '갈고 닦은 보석처럼, 섬세하고 기준이 높은 완벽주의자'),
('TYPE_SUMMARY', 'IM',     '끝없이 넓은 바다처럼, 생각이 크고 자유로운 사람'),
('TYPE_SUMMARY', 'GYE',    '땅을 적시는 이슬비처럼, 조용하지만 깊이 스며드는 감성가');

INSERT INTO interpretation (category, code, content) VALUES
('TYPE_TRAIT', 'GAP',    '목표가 생기면 망설이지 않고 밀고 나가요. 정직하고 자존심이 강해 팀플에서는 자연스럽게 조장을 맡는 편이에요.'),
('TYPE_TRAIT', 'EUL',    '부드럽고 눈치가 빨라 낯선 자리에서도 금방 어울려요. 겉으로는 순해 보여도 속은 끈질겨서 결국 원하는 것을 해내요.'),
('TYPE_TRAIT', 'BYEONG', '솔직하고 표현이 시원시원해요. 사람들 앞에 서는 걸 두려워하지 않고, 동아리나 모임에서 분위기 메이커가 돼요.'),
('TYPE_TRAIT', 'JEONG',  '겉은 차분하지만 속은 뜨거워요. 한 사람 한 사람을 세심하게 챙기고, 관심 있는 분야에는 깊이 몰입해요.'),
('TYPE_TRAIT', 'MU',     '말보다 행동으로 믿음을 주는 타입이에요. 쉽게 흔들리지 않고, 친구들이 고민 상담을 하러 찾아오는 사람이에요.'),
('TYPE_TRAIT', 'GI',     '현실 감각이 좋고 꼼꼼해요. 일정과 자료를 정리하는 데 능해서 팀플의 숨은 살림꾼 역할을 해요.'),
('TYPE_TRAIT', 'GYEONG', '옳고 그름이 분명하고 결단이 빨라요. 한번 내 사람이라고 정하면 끝까지 의리를 지키는 타입이에요.'),
('TYPE_TRAIT', 'SIN',    '감각이 예민하고 디테일에 강해요. 마음에 들 때까지 다듬는 완성도 높은 결과물로 인정받아요.'),
('TYPE_TRAIT', 'IM',     '호기심이 많고 스케일이 커요. 한곳에 머무르기보다 새로운 경험을 찾아 움직일 때 가장 빛나요.'),
('TYPE_TRAIT', 'GYE',    '조용히 관찰하고 깊이 생각해요. 상대의 마음을 잘 읽어서, 말없이도 필요한 걸 챙겨 주는 사람이에요.');

INSERT INTO interpretation (category, code, content) VALUES
('TYPE_STRENGTH', 'GAP',    '추진력, 리더십, 정직함'),
('TYPE_STRENGTH', 'EUL',    '적응력, 친화력, 끈기'),
('TYPE_STRENGTH', 'BYEONG', '표현력, 열정, 긍정 에너지'),
('TYPE_STRENGTH', 'JEONG',  '배려, 집중력, 섬세한 감성'),
('TYPE_STRENGTH', 'MU',     '신뢰감, 포용력, 꾸준함'),
('TYPE_STRENGTH', 'GI',     '실용성, 꼼꼼함, 돌봄'),
('TYPE_STRENGTH', 'GYEONG', '결단력, 의리, 실행력'),
('TYPE_STRENGTH', 'SIN',    '완성도, 감각, 분석력'),
('TYPE_STRENGTH', 'IM',     '포부, 유연함, 지혜'),
('TYPE_STRENGTH', 'GYE',    '공감력, 직관, 차분함');

INSERT INTO interpretation (category, code, content) VALUES
('TYPE_CAUTION', 'GAP',    '내 방식만 고집하면 팀원이 지칠 수 있어요. 가끔은 굽히는 게 더 멀리 가는 길이에요.'),
('TYPE_CAUTION', 'EUL',    '남에게 맞추다 내 의견을 놓치기 쉬워요. 싫은 건 싫다고 말하는 연습을 해 보세요.'),
('TYPE_CAUTION', 'BYEONG', '열정이 앞서 시작만 많아질 수 있어요. 마무리할 일을 하나씩 정해 두세요.'),
('TYPE_CAUTION', 'JEONG',  '혼자 속으로 끓이다 지치기 쉬워요. 서운한 건 쌓아 두지 말고 그때그때 꺼내세요.'),
('TYPE_CAUTION', 'MU',     '변화가 필요할 때 너무 오래 버틸 수 있어요. 새로운 방법도 한 번쯤 시도해 보세요.'),
('TYPE_CAUTION', 'GI',     '걱정이 많아 결정을 미루기 쉬워요. 완벽한 때를 기다리기보다 작게 먼저 시작하세요.'),
('TYPE_CAUTION', 'GYEONG', '말이 직설적이라 의도와 다르게 상처를 줄 수 있어요. 한 박자 쉬고 말해 보세요.'),
('TYPE_CAUTION', 'SIN',    '기준이 높아 나와 남 모두에게 엄격해지기 쉬워요. 80점에서 멈추는 용기도 필요해요.'),
('TYPE_CAUTION', 'IM',     '관심사가 넓어 한 가지를 끝까지 하기 어려울 수 있어요. 마감과 우선순위를 정해 두세요.'),
('TYPE_CAUTION', 'GYE',    '생각이 많아 행동이 늦어질 수 있어요. 고민은 짧게, 일단 한 걸음부터 떼 보세요.');

INSERT INTO interpretation (category, code, content) VALUES
('TYPE_LOVE', 'GAP',    '좋아하면 직진하는 타입. 든든하게 이끌어 주지만, 상대의 속도도 한 번씩 확인해 주세요.'),
('TYPE_LOVE', 'EUL',    '상대에게 맞춰 주는 다정한 연인. 내 마음도 똑같이 표현해야 관계가 오래가요.'),
('TYPE_LOVE', 'BYEONG', '표현이 확실하고 이벤트에 진심인 연인. 뜨겁게 시작하는 만큼 꾸준함도 챙겨 보세요.'),
('TYPE_LOVE', 'JEONG',  '작은 것까지 기억해 주는 섬세한 연인. 서운함을 혼자 키우지 않는 게 포인트예요.'),
('TYPE_LOVE', 'MU',     '말수는 적어도 한결같은 연인. 가끔은 말로 마음을 전해 주면 상대가 더 안심해요.'),
('TYPE_LOVE', 'GI',     '현실적으로 잘 챙겨 주는 연인. 걱정을 잔소리 대신 응원으로 바꿔 말해 보세요.'),
('TYPE_LOVE', 'GYEONG', '확실하고 의리 있는 연인. 결정이 빠른 만큼 상대의 의견을 묻는 시간을 가져 보세요.'),
('TYPE_LOVE', 'SIN',    '취향과 디테일을 맞춰 주는 연인. 상대의 작은 실수에는 너그러워지면 더 빛나요.'),
('TYPE_LOVE', 'IM',     '함께 새로운 곳을 탐험하는 자유로운 연인. 연락 텀은 미리 맞춰 두면 오해가 줄어요.'),
('TYPE_LOVE', 'GYE',    '말없이 마음을 알아채는 연인. 내 마음도 조금 더 소리 내어 말해 주세요.');

-- ---------------------------------------------------------------------
-- 궁합 해석 문장 (점수 계산 규칙: service/saju/GunghapScorer)
-- ---------------------------------------------------------------------

-- 한 줄 총평 (총점 구간)
INSERT INTO interpretation (category, code, content) VALUES
('GUNGHAP_SUMMARY', 'HIGH', '서로의 부족한 기운을 채워 주는 사이'),
('GUNGHAP_SUMMARY', 'GOOD', '함께할수록 편안해지는 든든한 사이'),
('GUNGHAP_SUMMARY', 'MID',  '다름을 알아 갈수록 깊어지는 사이'),
('GUNGHAP_SUMMARY', 'LOW',  '서로의 속도를 맞춰 가야 하는 사이');

-- 일간 관계 짧은 설명 (결과 상단 한 줄)
INSERT INTO interpretation (category, code, content) VALUES
('GUNGHAP_DAY_MASTER', 'HAP',   '두 일간이 합을 이뤄 자연스럽게 끌리는 관계'),
('GUNGHAP_DAY_MASTER', 'SAENG', '한쪽이 다른 쪽을 북돋아 주는 상생 관계'),
('GUNGHAP_DAY_MASTER', 'SAME',  '같은 기운을 가진 닮은꼴 관계'),
('GUNGHAP_DAY_MASTER', 'GEUK',  '서로 다른 방향에서 긴장을 주고받는 관계');

-- 자세한 풀이: 성향
INSERT INTO interpretation (category, code, content) VALUES
('GUNGHAP_TRAIT', 'HAP',   '성격은 달라도 묘하게 손발이 맞아요. 말하지 않아도 상대의 생각을 짐작하는 순간이 많습니다.'),
('GUNGHAP_TRAIT', 'SAENG', '한 사람이 기운을 북돋으면 다른 사람이 그 힘을 받아 펼치는 구조예요. 역할이 자연스럽게 나뉩니다.'),
('GUNGHAP_TRAIT', 'SAME',  '생각하는 방식과 속도가 비슷해 금방 친해져요. 다만 둘 다 고집을 부리면 물러설 사람이 없습니다.'),
('GUNGHAP_TRAIT', 'GEUK',  '서로에게 없는 면을 가진 사람이에요. 처음엔 낯설어도 상대 덕분에 시야가 넓어집니다.');

-- 자세한 풀이: 관계의 흐름 (일지 관계)
INSERT INTO interpretation (category, code, content) VALUES
('GUNGHAP_FLOW', 'YUKHAP', '생활의 리듬이 잘 맞물려요. 함께 지낼수록 편안함이 쌓이는 흐름입니다.'),
('GUNGHAP_FLOW', 'SAMHAP', '같은 목표를 바라볼 때 힘이 커지는 흐름이에요. 함께하는 계획을 세워 보세요.'),
('GUNGHAP_FLOW', 'SAME',   '비슷한 자리에 서 있는 두 사람이에요. 서로를 거울처럼 비춰 보게 됩니다.'),
('GUNGHAP_FLOW', 'NORMAL', '특별히 밀거나 당기는 힘 없이 담백하게 이어지는 흐름이에요. 쌓아 가는 시간이 관계를 만듭니다.'),
('GUNGHAP_FLOW', 'CHUNG',  '부딪히며 변화를 만드는 흐름이에요. 갈등이 생겨도 그만큼 서로를 크게 바꿔 놓습니다.');

-- 자세한 풀이: 조심할 점
INSERT INTO interpretation (category, code, content) VALUES
('GUNGHAP_CAUTION', 'CHUNG',        '생활 습관이나 일정이 자주 엇갈릴 수 있어요. 중요한 일은 미리 맞춰 두면 부딪힘이 줄어듭니다.'),
('GUNGHAP_CAUTION', 'GEUK',         '한쪽이 주도권을 쥐려 하면 다른 쪽이 답답해질 수 있어요. 결정은 번갈아 내려 보세요.'),
('GUNGHAP_CAUTION', 'BOTH_MISSING', '두 사람 모두에게 비어 있는 기운이 있어요. 그 부분은 주변 사람이나 습관으로 함께 채워 보세요.'),
('GUNGHAP_CAUTION', 'NONE',         '큰 걸림돌은 보이지 않아요. 익숙함에 기대어 표현을 아끼지 않도록만 신경 써 주세요.');

-- ---------------------------------------------------------------------
-- 타로 카드 (메이저 아르카나 22장)
--   관리자가 화면에서 고칠 수 있으므로 지우고 다시 넣지 않는다 → 그 번호의 카드가 없을 때만 넣는다.
--   해석 문장의 첫 문장 = 결과 화면의 한 줄 메시지, 나머지 = 자세한 해석
--   image_path 는 비워 둠 → 화면에서 기본 카드 그림(번호·이름·문양)을 보여 준다
-- ---------------------------------------------------------------------
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 0, '바보', '시작, 자유, 모험',
       '가볍게 첫발을 내딛기 좋은 날. 계산보다 호기심을 따라가 보세요. 작은 도전이 뜻밖의 길을 열어 줍니다.',
       '준비 없이 뛰어들기 쉬운 날. 들뜬 마음이 앞서면 놓치는 것이 생겨요. 한 번만 더 확인하고 움직이세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 0);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 1, '마법사', '실행, 재능, 집중',
       '가진 것으로 무엇이든 만들어 낼 수 있는 날. 머릿속 계획을 오늘 바로 행동으로 옮겨 보세요. 손에 쥔 도구가 생각보다 충분합니다.',
       '재능이 흩어지기 쉬운 날. 여러 일을 벌이기보다 하나에 집중하세요. 말보다 결과로 보여 줄 때입니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 1);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 2, '여사제', '직관, 고요, 비밀',
       '조용히 내면의 목소리에 귀 기울이는 날. 서두르지 말고 느낌을 믿어 보세요. 답은 이미 마음속에 있습니다.',
       '생각이 많아 마음이 흐려지는 날. 혼자 짐작하지 말고 확인해 보세요. 숨기던 감정을 조금은 꺼내도 괜찮습니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 2);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 3, '여황제', '풍요, 돌봄, 감성',
       '넉넉함과 따뜻함이 찾아오는 날. 나와 주변을 아낌없이 돌봐 주세요. 정성 들인 만큼 결실이 돌아옵니다.',
       '남을 챙기느라 나를 잊기 쉬운 날. 오늘은 스스로에게도 쉼을 주세요. 지나친 욕심은 잠시 내려놓으세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 3);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 4, '황제', '안정, 책임, 리더십',
       '중심을 잡고 이끌어 가는 날. 원칙을 세우면 일이 단단해집니다. 결정이 필요하다면 오늘 내리세요.',
       '고집이 벽이 되기 쉬운 날. 내 방식만 옳다고 여기지 마세요. 잠시 힘을 빼면 오히려 일이 풀립니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 4);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 5, '교황', '배움, 조언, 전통',
       '믿을 만한 조언이 힘이 되는 날. 경험 많은 사람의 말을 들어 보세요. 기본을 지키는 것이 가장 빠른 길입니다.',
       '남의 기준에 휘둘리기 쉬운 날. 익숙한 방식이 늘 정답은 아니에요. 나에게 맞는 길을 스스로 정해 보세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 5);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 6, '연인', '선택, 조화, 관계',
       '마음이 끌리는 쪽을 고르게 되는 날. 진심이 통하는 대화가 이어집니다. 중요한 선택은 가치관을 기준으로 하세요.',
       '마음이 갈팡질팡하는 날. 두 갈래 길에서 서두르지 마세요. 관계에서는 오해가 없도록 한 번 더 표현하세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 6);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 7, '전차', '전진, 의지, 승리',
       '목표를 향해 힘 있게 달려가는 날. 망설임을 접고 속도를 내 보세요. 의지가 곧 방향이 됩니다.',
       '힘이 엇갈려 앞으로 나가기 어려운 날. 무리하게 밀어붙이기보다 방향부터 점검하세요. 잠깐 멈춤도 전진의 일부입니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 7);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 8, '힘', '용기, 인내, 부드러움',
       '부드러운 힘으로 상황을 다스리는 날. 화내기보다 다정하게 다가가세요. 꾸준함이 결국 이깁니다.',
       '자신감이 흔들리는 날. 작은 실수에 너무 오래 머물지 마세요. 나를 다그치기보다 다독여 주세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 8);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 9, '은둔자', '성찰, 혼자만의 시간, 지혜',
       '혼자만의 시간이 답을 주는 날. 소란에서 한 걸음 떨어져 생각을 정리하세요. 천천히 가도 괜찮습니다.',
       '고립감이 커지기 쉬운 날. 혼자 끙끙 앓지 말고 손을 내밀어 보세요. 가까운 사람이 생각보다 가까이 있습니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 9);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 10, '운명의 수레바퀴', '변화, 기회, 흐름',
       '흐름이 바뀌며 기회가 찾아오는 날. 예상 밖의 소식에 마음을 열어 두세요. 타이밍이 나의 편입니다.',
       '흐름이 잠시 어긋나는 날. 통제할 수 없는 일에 힘을 빼지 마세요. 바퀴는 곧 다시 돌아갑니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 10);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 11, '정의', '균형, 공정, 판단',
       '공정하게 따져 보고 결정하는 날. 감정보다 사실을 기준으로 삼으세요. 정직한 선택이 좋은 결과로 돌아옵니다.',
       '균형이 기울기 쉬운 날. 한쪽 말만 듣고 판단하지 마세요. 내 책임인 부분은 깔끔하게 인정하면 편해집니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 11);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 12, '매달린 사람', '멈춤, 다른 시선, 기다림',
       '잠시 멈춰 다른 각도로 보는 날. 막힌 일은 시선을 바꾸면 풀립니다. 기다림이 손해만은 아니에요.',
       '아무것도 하지 않은 채 미루기 쉬운 날. 기다림과 회피는 달라요. 작은 것 하나라도 오늘 움직여 보세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 12);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 13, '죽음', '끝과 시작, 정리, 전환',
       '하나를 끝내고 새로 시작하는 날. 낡은 습관이나 미련을 정리하세요. 비워야 새것이 들어옵니다.',
       '끝내야 할 것을 붙잡고 있는 날. 변화가 두렵더라도 미루면 더 무거워져요. 작은 정리부터 시작하세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 13);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 14, '절제', '조화, 절충, 회복',
       '적당함이 최고의 답이 되는 날. 서로 다른 것을 잘 섞어 균형을 맞추세요. 몸과 마음의 리듬도 챙기세요.',
       '한쪽으로 치우치기 쉬운 날. 과식, 과로, 과한 말을 조심하세요. 속도를 조금 늦추면 균형이 돌아옵니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 14);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 15, '악마', '유혹, 집착, 욕망',
       '솔직한 욕망을 들여다보는 날. 원하는 것을 인정하면 다룰 수 있게 됩니다. 다만 선을 넘지 않게 조심하세요.',
       '묶여 있던 것에서 벗어나는 날. 나를 붙잡던 습관이나 관계를 끊을 힘이 생겨요. 한 걸음만 떨어져 보세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 15);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 16, '탑', '변동, 깨달음, 해방',
       '예상치 못한 변화가 찾아오는 날. 흔들려도 무너지는 건 낡은 것뿐이에요. 덕분에 진짜 중요한 것이 보입니다.',
       '변화를 애써 피하는 날. 미루던 문제가 작을 때 손보는 편이 나아요. 충격은 생각보다 크지 않습니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 16);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 17, '별', '희망, 회복, 영감',
       '희망이 다시 반짝이는 날. 지쳤던 마음이 회복되고 새로운 영감이 찾아옵니다. 바라는 것을 조용히 그려 보세요.',
       '희망이 잠시 흐려 보이는 날. 결과를 서두르지 말고 나를 믿어 주세요. 작은 기쁨부터 다시 모아 보세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 17);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 18, '달', '불안, 상상, 직감',
       '보이지 않는 것을 느끼는 날. 직감은 믿되 상상으로 불안을 키우지는 마세요. 확인하면 대부분 별일 아닙니다.',
       '안개가 걷히기 시작하는 날. 헷갈리던 일이 조금씩 분명해져요. 오해는 오늘 풀어 두면 좋습니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 18);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 19, '태양', '기쁨, 성공, 활력',
       '밝은 기운이 가득한 날. 하는 일마다 힘이 붙고 웃을 일이 생깁니다. 자신 있게 나를 드러내세요.',
       '기쁨이 조금 늦게 오는 날. 기대가 컸다면 실망할 수 있지만 흐름은 여전히 좋아요. 작은 성공부터 축하하세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 19);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 20, '심판', '부름, 재도약, 결단',
       '다시 일어설 기회가 찾아오는 날. 지난 경험을 밑거름 삼아 결단하세요. 오래 기다린 소식이 올 수 있습니다.',
       '지난 일을 자꾸 되돌아보는 날. 후회보다 배운 점을 챙기세요. 나에게 너그러워질 때 다음이 보입니다.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 20);
INSERT INTO tarot_card (card_number, name, keywords, upright_meaning, reversed_meaning, image_path)
SELECT 21, '세계', '완성, 성취, 마무리',
       '한 단계를 멋지게 마무리하는 날. 그동안의 노력이 열매를 맺습니다. 스스로에게 충분히 박수를 쳐 주세요.',
       '마지막 한 걸음이 남은 날. 거의 다 왔으니 마무리를 놓치지 마세요. 미완성인 부분을 차분히 채워 보세요.',
       NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM tarot_card WHERE card_number = 21);

-- ---------------------------------------------------------------------
-- 그룹 해석 문장 (interpretation 표: 위의 DELETE 로 매번 지우고 다시 넣는다)
-- ---------------------------------------------------------------------

-- 그룹 총평 (멤버 쌍 평균 점수 구간)
INSERT INTO interpretation (category, code, content) VALUES
('GROUP_SUMMARY', 'HIGH', '서로의 빈자리를 자연스럽게 채워 주는 모임이에요. 함께 무언가를 시작하면 생각보다 멀리 갑니다.'),
('GROUP_SUMMARY', 'GOOD', '편안하게 오래 가는 모임이에요. 가끔 새로운 자극을 더하면 사이가 더 단단해집니다.'),
('GROUP_SUMMARY', 'MID',  '서로 다른 색이 섞인 모임이에요. 역할을 나누면 다름이 오히려 힘이 됩니다.'),
('GROUP_SUMMARY', 'LOW',  '부딪히며 맞춰 가는 모임이에요. 약속과 규칙을 먼저 정해 두면 훨씬 수월해집니다.');

-- 그룹 오행 요약 낱말 (예: "실행력(목)은 넘치지만 마무리(금)가 약한 모임")
INSERT INTO interpretation (category, code, content) VALUES
('GROUP_TRAIT', 'WOOD',  '실행력'),
('GROUP_TRAIT', 'FIRE',  '열정'),
('GROUP_TRAIT', 'EARTH', '안정감'),
('GROUP_TRAIT', 'METAL', '마무리'),
('GROUP_TRAIT', 'WATER', '지혜');

-- ---------------------------------------------------------------------
-- 타로 결과 보충 (TarotService). 관리자 화면에서 고치는 카드 해석(tarot_card)과 별개로 이 파일로 관리한다.
--   TAROT_STORY : 카드 이야기 (1909년 원본 그림 속 상징). code = 카드 번호
--   TAROT_LOVE / TAROT_STUDY / TAROT_MONEY : 주제별 해석. code = 번호_U(정방향) / 번호_R(역방향)
--   TAROT_ADVICE : 오늘의 조언 한 가지. code = 번호_U / 번호_R
-- ---------------------------------------------------------------------
INSERT INTO interpretation (category, code, content) VALUES
('TAROT_STORY', '0',  '절벽 끝에서 하늘을 올려다보며 한 발을 내딛는 젊은이와 그를 따르는 흰 개. 손에 든 흰 장미는 두려움 없는 순수한 시작을 뜻해요.'),
('TAROT_STORY', '1',  '한 손은 하늘을, 한 손은 땅을 가리키는 마법사 앞에 컵·검·지팡이·동전 네 도구가 놓여 있어요. 가진 것을 모두 꺼내 현실로 만드는 힘이에요.'),
('TAROT_STORY', '2',  '검은 기둥과 흰 기둥 사이에 앉아 두루마리를 품은 여사제, 발밑에는 초승달이 있어요. 겉으로 드러나지 않는 지혜와 직관을 상징해요.'),
('TAROT_STORY', '3',  '무르익은 밀밭과 숲 사이에서 편안히 쉬는 여황제. 곁의 방패에는 금성 표시가 있어요. 사람과 일을 풍요롭게 키워 내는 힘이에요.'),
('TAROT_STORY', '4',  '숫양 머리로 장식된 돌 왕좌에 갑옷을 입고 앉은 황제. 흔들리지 않는 질서와 책임으로 세운 안정을 뜻해요.'),
('TAROT_STORY', '5',  '두 기둥 사이에서 축복을 내리는 교황과 무릎 꿇은 두 제자, 발밑의 교차한 열쇠. 대대로 전해지는 가르침과 배움을 상징해요.'),
('TAROT_STORY', '6',  '커다란 천사 아래 마주 선 두 사람, 뒤에는 생명의 나무와 지식의 나무가 있어요. 마음이 이끄는 선택과 서로의 조화를 뜻해요.'),
('TAROT_STORY', '7',  '검은 스핑크스와 흰 스핑크스가 끄는 전차 위의 전사는 고삐 없이 의지만으로 나아가요. 서로 다른 힘을 하나로 모으는 추진력이에요.'),
('TAROT_STORY', '8',  '사나운 사자의 입을 부드럽게 다루는 여인, 머리 위에는 무한을 뜻하는 기호가 떠 있어요. 힘으로 누르기보다 부드럽게 다스리는 용기예요.'),
('TAROT_STORY', '9',  '눈 덮인 산꼭대기에서 별이 든 등불을 비추는 노인. 혼자만의 시간 속에서 찾는 내면의 빛과 지혜를 상징해요.'),
('TAROT_STORY', '10', '하늘에 떠서 도는 커다란 바퀴와 그 위의 스핑크스, 네 모서리의 날개 달린 존재들. 돌고 도는 흐름 속에서 찾아오는 기회를 뜻해요.'),
('TAROT_STORY', '11', '한 손에는 칼, 한 손에는 저울을 든 정의의 인물이 정면을 똑바로 바라봐요. 치우치지 않는 판단과 그에 따르는 책임을 뜻해요.'),
('TAROT_STORY', '12', '나무에 한 발로 거꾸로 매달렸지만 얼굴은 평온하고 머리 뒤로 빛이 나요. 잠시 멈춰서 세상을 다르게 바라보는 지혜예요.'),
('TAROT_STORY', '13', '검은 깃발을 든 해골 기사가 흰 말을 타고 지나가고, 멀리 두 탑 사이로 해가 떠올라요. 하나가 끝나야 새로운 것이 시작된다는 뜻이에요.'),
('TAROT_STORY', '14', '두 잔 사이로 물을 옮겨 붓는 천사, 한 발은 물에 한 발은 땅에 두었어요. 서로 다른 것을 알맞게 섞는 균형과 회복을 뜻해요.'),
('TAROT_STORY', '15', '박쥐 날개를 단 악마 아래 두 사람이 사슬에 묶여 있지만, 사슬은 느슨해서 스스로 벗을 수 있어요. 나를 붙잡는 습관과 집착을 상징해요.'),
('TAROT_STORY', '16', '번개를 맞은 탑에서 왕관이 떨어지고 사람들이 뛰어내려요. 갑작스러운 변화가 낡은 틀을 깨고 진실을 드러내는 순간이에요.'),
('TAROT_STORY', '17', '밤하늘의 큰 별 아래에서 한 여인이 연못과 땅에 물을 부어요. 지친 마음이 다시 채워지는 희망과 회복을 뜻해요.'),
('TAROT_STORY', '18', '두 탑 사이로 뜬 달을 향해 개와 늑대가 울고, 물속에서 가재가 기어 나와요. 아직 또렷하지 않은 불안과 상상, 직감을 상징해요.'),
('TAROT_STORY', '19', '커다란 해바라기 앞에서 흰 말을 탄 아이가 두 팔을 벌리고, 하늘에는 환한 태양이 떠 있어요. 꾸밈없는 기쁨과 성공을 뜻해요.'),
('TAROT_STORY', '20', '천사가 나팔을 불자 사람들이 관에서 일어나 두 팔을 벌려요. 부름에 답하며 다시 일어서는 재도약을 상징해요.'),
('TAROT_STORY', '21', '월계관 원 안에서 춤추는 인물과 네 모서리의 존재들. 한 여정을 완성하고 다음 단계로 나아가는 성취를 뜻해요.');

INSERT INTO interpretation (category, code, content) VALUES
('TAROT_LOVE', '0_U',  '설레는 새 인연이 시작되기 좋아요. 계산하지 말고 가볍게 먼저 말을 걸어 보세요.'),
('TAROT_LOVE', '0_R',  '들뜬 마음에 성급해지기 쉬워요. 상대의 속도도 한 번 살펴보세요.'),
('TAROT_LOVE', '1_U',  '매력을 드러내기 좋은 날이에요. 내 장점을 자연스럽게 보여 주면 호감이 생겨요.'),
('TAROT_LOVE', '1_R',  '말만 앞서면 신뢰가 흔들려요. 약속한 건 꼭 지켜 주세요.'),
('TAROT_LOVE', '2_U',  '말하지 않아도 통하는 사이예요. 상대의 작은 신호에 귀 기울여 보세요.'),
('TAROT_LOVE', '2_R',  '혼자 짐작하다 오해가 쌓일 수 있어요. 궁금한 건 직접 물어보세요.'),
('TAROT_LOVE', '3_U',  '다정함이 넘치는 날이에요. 챙겨 주는 마음이 관계를 따뜻하게 해요.'),
('TAROT_LOVE', '3_R',  '챙기다 지치거나 지나친 간섭이 될 수 있어요. 나를 먼저 돌보세요.'),
('TAROT_LOVE', '4_U',  '믿음직한 모습이 빛나요. 진지한 대화로 관계를 단단하게 다지기 좋아요.'),
('TAROT_LOVE', '4_R',  '내 방식만 고집하면 상대가 답답해해요. 한 발 물러서 들어 주세요.'),
('TAROT_LOVE', '5_U',  '주변의 조언이 도움이 돼요. 믿을 만한 친구에게 고민을 털어놔 보세요.'),
('TAROT_LOVE', '5_R',  '남들 기준에 맞추느라 내 마음을 놓치기 쉬워요. 나에게 맞는 관계를 생각해 보세요.'),
('TAROT_LOVE', '6_U',  '마음이 잘 맞는 날이에요. 고백이나 중요한 대화에 좋은 타이밍이에요.'),
('TAROT_LOVE', '6_R',  '마음이 엇갈리거나 선택 앞에서 망설여져요. 서두르지 말고 내 마음부터 정리하세요.'),
('TAROT_LOVE', '7_U',  '마음먹은 대로 다가가면 결과가 따라와요. 망설이던 연락을 보내 보세요.'),
('TAROT_LOVE', '7_R',  '밀어붙이기만 하면 상대가 부담을 느껴요. 속도를 조금 늦추세요.'),
('TAROT_LOVE', '8_U',  '부드러운 배려가 마음을 열어요. 다툼이 있었다면 먼저 웃으며 다가가 보세요.'),
('TAROT_LOVE', '8_R',  '참기만 하다 서운함이 쌓일 수 있어요. 솔직하게, 그러나 부드럽게 말해 보세요.'),
('TAROT_LOVE', '9_U',  '혼자만의 시간이 필요한 날이에요. 관계를 차분히 돌아보면 답이 보여요.'),
('TAROT_LOVE', '9_R',  '너무 혼자 있으면 외로움이 커져요. 가까운 사람에게 먼저 연락해 보세요.'),
('TAROT_LOVE', '10_U', '뜻밖의 인연이나 반가운 연락이 올 수 있어요. 흐름에 마음을 열어 두세요.'),
('TAROT_LOVE', '10_R', '타이밍이 엇갈리기 쉬워요. 조급해하지 말고 다음 기회를 기다려 보세요.'),
('TAROT_LOVE', '11_U', '서로에게 공평한 관계가 오래가요. 주고받는 마음의 균형을 살펴보세요.'),
('TAROT_LOVE', '11_R', '한쪽만 애쓰는 관계일 수 있어요. 서운한 점은 정리해서 차분히 이야기하세요.'),
('TAROT_LOVE', '12_U', '관계가 잠시 멈춘 듯해도 괜찮아요. 상대 입장에서 생각해 보면 새로운 게 보여요.'),
('TAROT_LOVE', '12_R', '기다리기만 하는 관계에 지칠 수 있어요. 내 마음을 정할 때예요.'),
('TAROT_LOVE', '13_U', '지난 인연을 정리하고 새 마음을 준비하기 좋아요. 끝은 새로운 시작이에요.'),
('TAROT_LOVE', '13_R', '끝난 관계에 미련이 남아 있어요. 놓아주어야 새 인연이 들어와요.'),
('TAROT_LOVE', '14_U', '서로 맞춰 가는 노력이 빛나요. 작은 양보가 관계를 편안하게 해요.'),
('TAROT_LOVE', '14_R', '감정의 온도 차가 생기기 쉬워요. 지나치게 몰입하지 말고 균형을 찾으세요.'),
('TAROT_LOVE', '15_U', '강하게 끌리지만 집착이 될 수 있어요. 나를 잃지 않는 선을 지키세요.'),
('TAROT_LOVE', '15_R', '나를 힘들게 하던 관계에서 벗어날 힘이 생겨요. 스스로를 먼저 아껴 주세요.'),
('TAROT_LOVE', '16_U', '갑작스러운 변화나 다툼이 있을 수 있어요. 숨겨 둔 문제를 마주할 기회예요.'),
('TAROT_LOVE', '16_R', '피하고 싶던 이야기를 미루고 있어요. 작게라도 먼저 꺼내면 큰 다툼을 막아요.'),
('TAROT_LOVE', '17_U', '상처가 아물고 다시 설렘이 찾아와요. 좋은 인연을 기대해도 좋아요.'),
('TAROT_LOVE', '17_R', '기대가 크면 실망도 커요. 지금의 작은 행복부터 느껴 보세요.'),
('TAROT_LOVE', '18_U', '상대의 마음이 잘 보이지 않아 불안할 수 있어요. 짐작보다 대화가 답이에요.'),
('TAROT_LOVE', '18_R', '오해가 풀리고 마음이 또렷해져요. 솔직한 대화를 나누기 좋아요.'),
('TAROT_LOVE', '19_U', '숨기지 말고 마음을 표현하면 좋은 반응이 와요. 함께 웃을 일이 많은 날이에요.'),
('TAROT_LOVE', '19_R', '즐거움이 조금 덜하거나 서로 지쳐 있을 수 있어요. 가벼운 산책으로 기분을 바꿔 보세요.'),
('TAROT_LOVE', '20_U', '다시 연락이 닿거나 관계를 새로 시작할 기회가 와요. 진심으로 답해 보세요.'),
('TAROT_LOVE', '20_R', '지난 일을 계속 되짚으면 앞으로 나아가기 어려워요. 오늘에 집중하세요.'),
('TAROT_LOVE', '21_U', '관계가 한 단계 깊어지는 날이에요. 서로에게 고마움을 전해 보세요.'),
('TAROT_LOVE', '21_R', '마무리가 덜 된 감정이 남아 있어요. 끝맺을 건 끝맺어야 마음이 가벼워져요.');

INSERT INTO interpretation (category, code, content) VALUES
('TAROT_STUDY', '0_U',  '새 과목이나 공부법을 시작하기 좋아요. 완벽한 계획보다 첫 페이지를 여는 게 먼저예요.'),
('TAROT_STUDY', '0_R',  '준비 없이 덤비면 금방 지쳐요. 오늘 할 분량만 정하고 시작하세요.'),
('TAROT_STUDY', '1_U',  '배운 걸 직접 써먹기 좋은 날이에요. 과제나 발표에서 실력을 보여 주세요.'),
('TAROT_STUDY', '1_R',  '아는 척보다 기초가 필요해요. 헷갈리는 개념을 다시 정리하세요.'),
('TAROT_STUDY', '2_U',  '조용히 혼자 공부할 때 집중이 잘 돼요. 직감으로 고른 풀이가 맞을 수 있어요.'),
('TAROT_STUDY', '2_R',  '생각만 많고 손이 안 가요. 공부한 내용을 소리 내어 정리해 보세요.'),
('TAROT_STUDY', '3_U',  '편안한 환경에서 실력이 자라요. 좋아하는 카페나 자리에서 공부해 보세요.'),
('TAROT_STUDY', '3_R',  '너무 편해서 늘어지기 쉬워요. 타이머를 맞추고 시작하세요.'),
('TAROT_STUDY', '4_U',  '계획표대로 움직이면 성과가 나요. 일정과 목표를 구체적으로 적어 보세요.'),
('TAROT_STUDY', '4_R',  '계획이 너무 빡빡하면 무너져요. 현실적인 분량으로 다시 짜 보세요.'),
('TAROT_STUDY', '5_U',  '교수님이나 선배의 조언이 큰 힘이 돼요. 질문을 미루지 마세요.'),
('TAROT_STUDY', '5_R',  '정해진 방식이 나와 안 맞을 수 있어요. 나에게 맞는 공부법을 찾아보세요.'),
('TAROT_STUDY', '6_U',  '스터디나 팀플 궁합이 좋아요. 함께하면 이해가 빨라져요.'),
('TAROT_STUDY', '6_R',  '과목이나 진로 선택 앞에서 망설여져요. 장단점을 적어 보면 답이 보여요.'),
('TAROT_STUDY', '7_U',  '목표를 향해 밀고 나가는 힘이 좋아요. 시험 전 마지막 스퍼트에 최고예요.'),
('TAROT_STUDY', '7_R',  '여러 과목에 힘이 분산돼요. 오늘은 가장 급한 한 과목에 집중하세요.'),
('TAROT_STUDY', '8_U',  '어려운 과목도 꾸준히 하면 넘을 수 있어요. 끈기가 실력이 되는 날이에요.'),
('TAROT_STUDY', '8_R',  '스트레스로 의욕이 떨어질 수 있어요. 짧게 쉬고 다시 시작하세요.'),
('TAROT_STUDY', '9_U',  '혼자 깊이 파고들기 좋아요. 도서관이나 조용한 곳에서 집중해 보세요.'),
('TAROT_STUDY', '9_R',  '혼자 끙끙대면 시간만 가요. 막힌 부분은 친구에게 물어보세요.'),
('TAROT_STUDY', '10_U', '공부의 흐름이 바뀌는 시기예요. 새 방법이나 강의를 시도해 보세요.'),
('TAROT_STUDY', '10_R', '컨디션 기복이 커요. 잘되는 날 미리 해 두는 전략이 필요해요.'),
('TAROT_STUDY', '11_U', '노력한 만큼 공정한 결과가 나와요. 시험 준비를 꼼꼼히 마무리하세요.'),
('TAROT_STUDY', '11_R', '실수나 계산 착오를 조심하세요. 제출 전 한 번 더 검토하세요.'),
('TAROT_STUDY', '12_U', '막혔던 문제를 다른 각도에서 보면 풀려요. 잠시 쉬었다 다시 보세요.'),
('TAROT_STUDY', '12_R', '미루기가 계속되고 있어요. 5분만 시작해 보는 것부터 해 보세요.'),
('TAROT_STUDY', '13_U', '안 맞던 공부 습관을 버리고 새로 시작하기 좋아요.'),
('TAROT_STUDY', '13_R', '익숙한 방식만 붙잡고 있어요. 효과 없는 방법은 과감히 바꿔 보세요.'),
('TAROT_STUDY', '14_U', '공부와 휴식의 균형이 좋은 날이에요. 리듬을 지키면 효율이 올라요.'),
('TAROT_STUDY', '14_R', '한 과목에만 치우치기 쉬워요. 과목별 시간을 고르게 나눠 보세요.'),
('TAROT_STUDY', '15_U', '휴대폰과 게임의 유혹이 커요. 공부할 땐 알림을 꺼 두세요.'),
('TAROT_STUDY', '15_R', '나쁜 습관을 끊을 기회예요. 방해되는 앱부터 정리해 보세요.'),
('TAROT_STUDY', '16_U', '예상 못 한 과제나 일정 변경이 생길 수 있어요. 여유 시간을 남겨 두세요.'),
('TAROT_STUDY', '16_R', '불안한 부분을 외면하고 있어요. 약한 단원을 먼저 마주하세요.'),
('TAROT_STUDY', '17_U', '목표가 또렷해지고 의욕이 살아나요. 장기 계획을 세우기 좋아요.'),
('TAROT_STUDY', '17_R', '결과가 안 보여 지칠 수 있어요. 오늘 해낸 작은 것부터 칭찬해 주세요.'),
('TAROT_STUDY', '18_U', '헷갈리는 개념이 많아요. 애매한 건 확실히 짚고 넘어가세요.'),
('TAROT_STUDY', '18_R', '흐릿하던 내용이 이해되기 시작해요. 이 기세로 복습하세요.'),
('TAROT_STUDY', '19_U', '이해가 쭉쭉 되는 날이에요. 시험이나 발표에서 좋은 결과를 기대해도 좋아요.'),
('TAROT_STUDY', '19_R', '자신감이 지나치면 실수가 나와요. 마지막 검토를 꼭 하세요.'),
('TAROT_STUDY', '20_U', '다시 도전하기 좋은 날이에요. 재시험이나 보충 과제에 힘을 내 보세요.'),
('TAROT_STUDY', '20_R', '지난 실패에 머물러 있어요. 원인만 짚고 다음 계획으로 넘어가세요.'),
('TAROT_STUDY', '21_U', '한 학기의 노력이 결실을 맺어요. 정리 노트로 마무리하면 완벽해요.'),
('TAROT_STUDY', '21_R', '마무리가 덜 된 과제가 있어요. 끝까지 해내면 큰 성취감이 와요.');

INSERT INTO interpretation (category, code, content) VALUES
('TAROT_MONEY', '0_U',  '새로운 알바나 수입원을 찾아보기 좋아요. 다만 첫 지출은 신중하게.'),
('TAROT_MONEY', '0_R',  '충동구매가 걱정되는 날이에요. 결제 전에 한 번 더 생각하세요.'),
('TAROT_MONEY', '1_U',  '재능이 돈이 될 수 있어요. 과외나 외주 기회를 찾아보세요.'),
('TAROT_MONEY', '1_R',  '말만 그럴듯한 제안은 조심하세요. 조건을 꼼꼼히 확인하세요.'),
('TAROT_MONEY', '2_U',  '조용히 아끼고 모으기 좋은 날이에요. 지출을 차분히 점검해 보세요.'),
('TAROT_MONEY', '2_R',  '모르는 사이 새는 돈이 있어요. 구독 결제를 확인해 보세요.'),
('TAROT_MONEY', '3_U',  '여유가 생기는 날이에요. 나를 위한 작은 선물도 괜찮아요.'),
('TAROT_MONEY', '3_R',  '기분 따라 쓰는 돈이 늘어요. 이번 주 예산을 정해 두세요.'),
('TAROT_MONEY', '4_U',  '계획적인 소비가 안정을 줘요. 가계부를 정리하기 좋아요.'),
('TAROT_MONEY', '4_R',  '너무 빡빡하게 아끼면 지쳐요. 꼭 필요한 곳엔 쓰세요.'),
('TAROT_MONEY', '5_U',  '믿을 만한 사람의 조언을 따르면 손해가 없어요.'),
('TAROT_MONEY', '5_R',  '남들 따라 쓰는 돈을 조심하세요. 나에게 필요한지 먼저 물어보세요.'),
('TAROT_MONEY', '6_U',  '함께 쓰는 돈은 공평하게 나누면 관계도 지켜져요.'),
('TAROT_MONEY', '6_R',  '두 가지 사이에서 고민돼요. 꼭 필요한 하나만 고르세요.'),
('TAROT_MONEY', '7_U',  '목표 저축을 밀고 나가기 좋아요. 금액을 정해 자동이체를 걸어 보세요.'),
('TAROT_MONEY', '7_R',  '욕심내다 무리할 수 있어요. 큰 지출은 미뤄 두세요.'),
('TAROT_MONEY', '8_U',  '참고 아낀 만큼 쌓이는 날이에요. 작은 절약이 힘이 돼요.'),
('TAROT_MONEY', '8_R',  '스트레스로 지출이 늘 수 있어요. 돈 대신 산책으로 풀어 보세요.'),
('TAROT_MONEY', '9_U',  '지출을 돌아보기 좋은 날이에요. 이번 달 소비를 정리해 보세요.'),
('TAROT_MONEY', '9_R',  '돈 이야기를 피하고 있어요. 미룬 정산을 오늘 해 두세요.'),
('TAROT_MONEY', '10_U', '뜻밖의 수입이나 할인 기회가 올 수 있어요.'),
('TAROT_MONEY', '10_R', '들어오고 나가는 흐름이 불안정해요. 비상금을 조금 남겨 두세요.'),
('TAROT_MONEY', '11_U', '주고받을 돈을 깔끔하게 정리하기 좋아요. N빵 정산을 마무리하세요.'),
('TAROT_MONEY', '11_R', '계산 실수나 손해가 생기기 쉬워요. 영수증을 꼭 확인하세요.'),
('TAROT_MONEY', '12_U', '큰 지출은 잠시 미루는 게 좋아요. 기다리면 더 나은 조건이 와요.'),
('TAROT_MONEY', '12_R', '기회를 놓칠까 조급해져요. 정말 필요한지만 따져 보세요.'),
('TAROT_MONEY', '13_U', '안 쓰는 구독이나 습관적인 지출을 끊기 좋아요.'),
('TAROT_MONEY', '13_R', '아까워서 못 끊는 지출이 있어요. 과감히 정리하면 숨통이 트여요.'),
('TAROT_MONEY', '14_U', '수입과 지출의 균형이 좋아요. 지금 패턴을 유지하세요.'),
('TAROT_MONEY', '14_R', '한쪽으로 쏠린 소비가 보여요. 지출 항목을 골고루 살펴보세요.'),
('TAROT_MONEY', '15_U', '유혹적인 소비가 많은 날이에요. 장바구니에 담고 하루 기다리세요.'),
('TAROT_MONEY', '15_R', '나쁜 소비 습관을 끊을 수 있어요. 쇼핑 앱 알림을 정리해 보세요.'),
('TAROT_MONEY', '16_U', '예상 못 한 지출이 생길 수 있어요. 여유 자금을 확인해 두세요.'),
('TAROT_MONEY', '16_R', '미뤄 둔 문제가 커지기 전에 정리하세요. 미납된 요금이 없는지 확인하세요.'),
('TAROT_MONEY', '17_U', '저축 목표를 세우기 좋은 날이에요. 작은 금액부터 시작하세요.'),
('TAROT_MONEY', '17_R', '기대만큼 모이지 않아 실망할 수 있어요. 꾸준함이 답이에요.'),
('TAROT_MONEY', '18_U', '잘 모르는 투자나 제안은 피하세요. 모르는 건 하지 않는 게 이득이에요.'),
('TAROT_MONEY', '18_R', '헷갈리던 돈 문제가 정리돼요. 숫자를 직접 확인해 보세요.'),
('TAROT_MONEY', '19_U', '기분 좋은 수입이나 보상이 기대돼요. 고생한 나에게 작은 선물도 좋아요.'),
('TAROT_MONEY', '19_R', '들뜬 기분에 과소비할 수 있어요. 기쁨은 마음으로 즐기세요.'),
('TAROT_MONEY', '20_U', '다시 저축을 시작하기 좋은 날이에요. 새 통장을 열어 보세요.'),
('TAROT_MONEY', '20_R', '지난 지출을 후회하고 있어요. 반성은 짧게, 계획은 새로 세우세요.'),
('TAROT_MONEY', '21_U', '모으던 목표를 이루거나 정산이 깔끔하게 끝나요.'),
('TAROT_MONEY', '21_R', '마무리 안 된 정산이 있어요. 오늘 끝내 두면 마음이 편해요.');

INSERT INTO interpretation (category, code, content) VALUES
('TAROT_ADVICE', '0_U',  '해 보고 싶던 일 하나를 망설이지 말고 시작해 보세요.'),
('TAROT_ADVICE', '0_R',  '무언가 시작하기 전에 일정과 준비물을 한 번 더 확인하세요.'),
('TAROT_ADVICE', '1_U',  '가진 재능을 한 번 꺼내 보세요. 수업 중 의견 하나면 충분해요.'),
('TAROT_ADVICE', '1_R',  '말보다 행동으로 보여 주세요. 약속 하나를 꼭 지키기.'),
('TAROT_ADVICE', '2_U',  '10분이라도 조용히 혼자 생각하는 시간을 가져 보세요.'),
('TAROT_ADVICE', '2_R',  '마음속 생각 한 가지를 글로 적어 보세요.'),
('TAROT_ADVICE', '3_U',  '나를 위해 맛있는 걸 먹거나 좋아하는 일을 해 주세요.'),
('TAROT_ADVICE', '3_R',  '남 챙기기는 잠시 멈추고 나를 먼저 챙기세요.'),
('TAROT_ADVICE', '4_U',  '할 일 목록을 만들고 순서대로 하나씩 지워 나가세요.'),
('TAROT_ADVICE', '4_R',  '다른 사람의 의견을 끝까지 들어 보는 연습을 해 보세요.'),
('TAROT_ADVICE', '5_U',  '궁금했던 걸 선배나 교수님께 하나 물어보세요.'),
('TAROT_ADVICE', '5_R',  '남이 정한 방식 대신 내 방식을 하나 시도해 보세요.'),
('TAROT_ADVICE', '6_U',  '소중한 사람에게 고맙다는 말을 전해 보세요.'),
('TAROT_ADVICE', '6_R',  '미뤄 둔 선택 하나를 장단점을 적어 정리해 보세요.'),
('TAROT_ADVICE', '7_U',  '목표 하나를 정하고 끝까지 밀어붙여 보세요.'),
('TAROT_ADVICE', '7_R',  '한 번에 한 가지 일만 하세요.'),
('TAROT_ADVICE', '8_U',  '짜증이 날 때 세 번 숨 쉬고 웃으며 넘겨 보세요.'),
('TAROT_ADVICE', '8_R',  '참던 마음을 부드럽게 한 번 표현해 보세요.'),
('TAROT_ADVICE', '9_U',  '휴대폰을 내려놓고 혼자 산책해 보세요.'),
('TAROT_ADVICE', '9_R',  '오래 연락 안 한 친구에게 먼저 안부를 물어보세요.'),
('TAROT_ADVICE', '10_U', '평소와 다른 길로 가거나 새로운 메뉴를 골라 보세요.'),
('TAROT_ADVICE', '10_R', '바꿀 수 없는 일보다 지금 할 수 있는 일에 집중하세요.'),
('TAROT_ADVICE', '11_U', '미뤄 둔 정산이나 약속을 깔끔하게 정리하세요.'),
('TAROT_ADVICE', '11_R', '결정하기 전에 양쪽 이야기를 모두 들어 보세요.'),
('TAROT_ADVICE', '12_U', '막힌 일은 잠시 내려놓고 다른 시각으로 다시 보세요.'),
('TAROT_ADVICE', '12_R', '미루던 일을 딱 5분만 먼저 시작해 보세요.'),
('TAROT_ADVICE', '13_U', '방이나 사진첩에서 필요 없는 것을 하나 정리하세요.'),
('TAROT_ADVICE', '13_R', '끝난 일에 대한 미련 하나를 내려놓아 보세요.'),
('TAROT_ADVICE', '14_U', '공부와 휴식 시간을 반반 나눠 균형을 맞춰 보세요.'),
('TAROT_ADVICE', '14_R', '무엇이든 적당히. 과식, 밤샘, 과소비는 피하세요.'),
('TAROT_ADVICE', '15_U', '습관처럼 하던 것 하나(쇼츠, 야식 등)를 오늘은 쉬어 보세요.'),
('TAROT_ADVICE', '15_R', '나를 붙잡던 습관 하나를 끊겠다고 정해 보세요.'),
('TAROT_ADVICE', '16_U', '일정에 여유를 두고 갑작스러운 변화에도 유연하게 대처하세요.'),
('TAROT_ADVICE', '16_R', '피하던 문제 하나를 작게라도 마주해 보세요.'),
('TAROT_ADVICE', '17_U', '이루고 싶은 소원 하나를 적어 두세요.'),
('TAROT_ADVICE', '17_R', '스스로에게 잘하고 있다고 말해 주세요.'),
('TAROT_ADVICE', '18_U', '불안한 생각이 들면 사실과 걱정을 나눠 적어 보세요.'),
('TAROT_ADVICE', '18_R', '오해가 있던 사람과 짧게라도 대화해 보세요.'),
('TAROT_ADVICE', '19_U', '햇볕을 쬐며 걷고, 좋은 기분을 주변에 나눠 주세요.'),
('TAROT_ADVICE', '19_R', '무리하지 말고 일찍 쉬어 에너지를 채우세요.'),
('TAROT_ADVICE', '20_U', '한 번 실패했던 일에 다시 도전해 보세요.'),
('TAROT_ADVICE', '20_R', '지난 일 대신 내일 할 일 하나를 정해 보세요.'),
('TAROT_ADVICE', '21_U', '해낸 일을 돌아보며 스스로를 칭찬해 주세요.'),
('TAROT_ADVICE', '21_R', '마무리 못 한 일 하나를 끝까지 해내세요.');
