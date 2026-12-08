package com.example.unmyeong.service.fortune;

/**
 * 풀이 글을 써 주는 쪽 (실제로는 Claude API).
 * 인터페이스로 나눠 두면 테스트에서 돈이 드는 실제 호출 없이 가짜로 바꿔 끼울 수 있다.
 */
public interface FortuneWriter {

    /**
     * @param model  모델 ID (예: claude-opus-5-5)
     * @param system 지시문
     * @param user   사주 계산 결과 + 이번에 쓸 항목
     * @return 모델이 쓴 글
     * @throws AiUnavailableException API 키 없음, 네트워크·API 오류, 답변 거절, 글이 중간에 잘림
     */
    String write(String model, String system, String user);

    /** AI 풀이를 지금 만들 수 없을 때 (화면에는 "다시 시도" 안내를 띄운다) */
    class AiUnavailableException extends RuntimeException {
        public AiUnavailableException(String message) {
            super(message);
        }

        public AiUnavailableException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
