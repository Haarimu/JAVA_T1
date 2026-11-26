package logic;

import exception.InvalidChoiceException;

public class InputValidator {

    /**
     * 원시 문자열을 min~max 범위의 정수로 변환합니다.
     * - 비어있거나 숫자가 아니면 NumberFormatException을 던집니다.
     * - 범위를 벗어나면 InvalidChoiceException을 던집니다.
     */
    public int parseChoiceInRange(String rawInput, int min, int max) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new NumberFormatException("빈 입력");
        }

        int value = Integer.parseInt(rawInput.trim());

        if (value < min || value > max) {
            throw new InvalidChoiceException(
                    String.format("선택 가능한 범위(%d~%d)를 벗어났습니다: 입력값 %d", min, max, value)
            );
        }

        return value;
    }

    /**
     * 양의 정수(예: 단서 ID) 입력 검증용 메소드입니다.
     */
    public int parsePositiveId(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new NumberFormatException("빈 입력");
        }

        int id = Integer.parseInt(rawInput.trim());
        if (id <= 0) {
            throw new InvalidChoiceException("단서 번호는 1 이상의 숫자여야 합니다: 입력값 " + id);
        }

        return id;
    }
}