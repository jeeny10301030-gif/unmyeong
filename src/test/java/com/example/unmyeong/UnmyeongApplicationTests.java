package com.example.unmyeong;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 스프링 설정이 문제없이 뜨는지 확인.
 * 테스트는 메모리 DB를 쓴다 → IntelliJ로 서버를 켜 둔 상태(파일 DB 사용 중)에서도 돌릴 수 있다.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:contexttest;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=USER,VALUE",
        "spring.jpa.show-sql=false"
})
class UnmyeongApplicationTests {

	@Test
	void contextLoads() {
	}

}
