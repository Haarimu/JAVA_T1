
package ui;

import java.util.HashSet;
import java.util.Set;

public class ClueHighlightManager {

    private final Set<String> collectedHighlights = new HashSet<>();

    // 하이라이팅 정보를 저장
    public void collect(String clueCode, int start, int end, String phrase) {
        collectedHighlights.add(
                clueCode + "_" + start + "_" + end + "_" + phrase
        );
    }

    // 이미 수집한 하이라이팅인지 확인
    public boolean isCollected(
            String clueCode, int start, int end, String phrase) {

        String key = clueCode + "_" + start + "_" + end + "_" + phrase;

        return collectedHighlights.contains(key);
    }
}

