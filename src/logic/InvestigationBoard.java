package logic;

import model.Evidence;
import java.util.*;


public class InvestigationBoard implements Verifiable {
    // 수집한 증거 객체
    private final Map<Integer, Evidence> collected
            = new HashMap<>();

    // 수집한 키워드 ID
    private final Set<String> collectedKeywords
            = new HashSet<>();

    // 성공한 추리 조합 ID
    private final Set<String> solvedConnections
            = new HashSet<>();

    // 증거별 획득 키워드
    private final Map<Integer, Set<String>> evidenceKeywords
            = new HashMap<>();

    // 조합별 정답 키워드
    private final Map<String, Set<String>> correctRules
            = new HashMap<>();

    // 조합별 추리 결과
    private final Map<String, String> descriptions
            = new HashMap<>();

    public InvestigationBoard(int capacity) {
        initializeEvidence();
        initializeRules();
    }

    private void initializeEvidence() {

        evidenceKeywords.put(1,
            Set.of("K01", "K02", "K03"));

        evidenceKeywords.put(2, Set.of("K04"));
        evidenceKeywords.put(3, Set.of("K05"));
        evidenceKeywords.put(4, Set.of("K06"));
        evidenceKeywords.put(5, Set.of("K07"));
        evidenceKeywords.put(6, Set.of("K08"));
        evidenceKeywords.put(7, Set.of("K09"));
        evidenceKeywords.put(8, Set.of("K10"));
        evidenceKeywords.put(9, Set.of("K11"));
        evidenceKeywords.put(10, Set.of("K12"));
        evidenceKeywords.put(11, Set.of("K13"));
        evidenceKeywords.put(12, Set.of("K14"));
        evidenceKeywords.put(13, Set.of("K15"));
        evidenceKeywords.put(14, Set.of("K16"));
    }
    private void initializeRules() {

        addRule("C01",
            Set.of("K01", "K02"),
            "매년 동일한 날짜와 문장");

        addRule("C02",
            Set.of("K03", "K05"),
            "복수의 발신인이 존재한다.");

        addRule("C03",
            Set.of("K06", "K07", "K08"),
            "세 사람은 극장과 관련되어 있다.");

        addRule("C04",
            Set.of("K01", "K09"),
            "마지막 공연 기념일");

        addRule("C05",
            Set.of("K04", "K10"),
            "숨겨진 편지가 두 통 존재한다.");

        addRule("C06",
            Set.of("K11", "K12"),
            "자기 발송과 보물 은폐 정황");

        addRule("C07",
            Set.of("K13", "K14"),
            "기억을 보존하는 물건");

        addRule("C08",
            Set.of("K15", "K16"),
            "새장 밑면의 누름 장치");
    }

    private void addRule(
        String id,
        Set<String> required,
        String description) {

        correctRules.put(id, required);
        descriptions.put(id, description);
    }

    public boolean addEvidence(Evidence item) {

        if (item == null) {
            return false;
        }

        int id = item.getId();

        // 기획에 등록되지 않은 증거인지 검사
        if (!evidenceKeywords.containsKey(id)) {
            return false;
        }

        // 이미 수집한 증거인지 검사
        if (collected.containsKey(id)) {
            return false;
        }

        item.collect();

        // 증거 객체 저장
        collected.put(id, item);

        // 해당 증거의 키워드 획득
        collectedKeywords.addAll(
            evidenceKeywords.get(id)
        );

        return true;
    }

    public int getCollectedCount() {
        return collected.size();
    }

    public int getLinkCount() {
        return solvedConnections.size();
    }

    public Evidence findById(int id) {
        return collected.get(id);
    }

    public boolean hasEvidence(int id) {
        return collected.containsKey(id);
    }

    public boolean hasSolved(String ruleId) {
        return solvedConnections.contains(ruleId);
    }

    public Set<String> getKeywords() {
        return new TreeSet<>(collectedKeywords);
    }



    // sortType: 1 = 단서번호순, 2 = 구분순, 3 = 키워드순
    public Evidence[] getSortedEvidence(int sortType) {

        Evidence[] sorted = collected.values()
                .toArray(new Evidence[0]);

        for (int i = 0; i < sorted.length - 1; i++) {

            for (int j = i + 1; j < sorted.length; j++) {

                if (shouldSwap(sorted[i], sorted[j], sortType)) {

                    Evidence temp = sorted[i];
                    sorted[i] = sorted[j];
                    sorted[j] = temp;
                }
            }
        }

        return sorted;
    }


    private boolean shouldSwap(Evidence a, Evidence b, int sortType) {
        switch (sortType) {
            case 2:
                return a.getCategory().compareTo(b.getCategory()) > 0;
            case 3:
                return a.getKeyword().compareTo(b.getKeyword()) > 0;
            case 1:
            default:
                return a.getId() > b.getId();
        }
    }
    public void printBoard(int sortType) {

        Evidence[] sorted = getSortedEvidence(sortType);

        System.out.println("[탐정 수사 보드]");

        for (Evidence item : sorted) {
            System.out.println(item);
        }

        System.out.println("키워드: " + getKeywords());

        System.out.println(
            "성공한 조합: " + solvedConnections);
    }

    public CombineResult connect(
            String ruleId,
            Set<String> selectedKeywords) {

        if (selectedKeywords == null
                || !correctRules.containsKey(ruleId)) {

            return CombineResult.WRONG;
        }

        // 미수집 키워드 사용 방지
        if (!collectedKeywords.containsAll(selectedKeywords)) {

            return CombineResult.NOT_COLLECTED;
        }

        // 정답 조합인지 검사
        if (!verifyConnection(ruleId, selectedKeywords)) {

            return CombineResult.WRONG;
        }

        // 이미 성공한 조합인지 검사
        if (!solvedConnections.add(ruleId)) {

            return CombineResult.ALREADY_SOLVED;
        }

        return CombineResult.SUCCESS;
    }

    @Override
    public boolean verifyConnection(
            String ruleId,
            Set<String> selectedKeywords) {

        Set<String> required = correctRules.get(ruleId);
        System.out.println("[추리 검증]");
        System.out.println("문제 ID: " + ruleId);
        System.out.println("등록된 정답: " + required);
        System.out.println("선택한 키워드: " + selectedKeywords);
        System.out.println("수집한 키워드: " + collectedKeywords);

        if (required == null || selectedKeywords == null) {
            return false;
        }

        if (!collectedKeywords.containsAll(selectedKeywords)) {
            return false;
        }

        return required.equals(selectedKeywords);
    }

    @Override
    public String describeConnection(String ruleId) {

        return descriptions.getOrDefault(
            ruleId,
            "존재하지 않는 추리 조합입니다."
        );
    }

    public int getInvestigationScore() {

        return collected.size() * 2
            + solvedConnections.size() * 4;
    }

    public Map<String, Set<String>> getSolvedConnections() {

        Map<String, Set<String>> result = new TreeMap<>();

        for (String id : solvedConnections) {

            result.put(id, correctRules.get(id));
        }

        return result;
        }
}