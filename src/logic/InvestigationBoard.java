package logic;

import model.Evidence;

public class InvestigationBoard implements Verifiable {
    private final Evidence[] collected;
    private int collectedCount;

    private final int[] linkStartIds;
    private final int[] linkEndIds;
    private int linkCount;

    public InvestigationBoard(int capacity) {
        this.collected = new Evidence[capacity];
        this.collectedCount = 0;
        this.linkStartIds = new int[capacity];
        this.linkEndIds = new int[capacity];
        this.linkCount = 0;
    }

    public boolean addEvidence(Evidence item) {
        if (item == null || collectedCount >= collected.length) {
            return false;
        }
        for (int i = 0; i < collectedCount; i++) {
            if (collected[i].getId() == item.getId()) {
                return false;
            }
        }
        item.collect();
        collected[collectedCount++] = item;
        return true;
    }

    public int getCollectedCount() {
        return collectedCount;
    }

    public int getLinkCount() {
        return linkCount;
    }

    public Evidence findById(int id) {
        for (int i = 0; i < collectedCount; i++) {
            if (collected[i].getId() == id) {
                return collected[i];
            }
        }
        return null;
    }

    // sortType: 1 = 단서번호순, 2 = 구분순, 3 = 키워드순
    public void printBoard(int sortType) {
        Evidence[] sorted = new Evidence[collectedCount];
        System.arraycopy(collected, 0, sorted, 0, collectedCount);

        for (int i = 0; i < sorted.length - 1; i++) {
            for (int j = i + 1; j < sorted.length; j++) {
                if (shouldSwap(sorted[i], sorted[j], sortType)) {
                    Evidence temp = sorted[i];
                    sorted[i] = sorted[j];
                    sorted[j] = temp;
                }
            }
        }

        System.out.println("\n==================== [ 탐정 수사 보드 ] ====================");
        if (collectedCount == 0) {
            System.out.println("  수집된 단서가 없습니다. 키워드를 먼저 모아보세요.");
        } else {
            for (int i = 0; i < collectedCount; i++) {
                System.out.println("  " + sorted[i].toString());
            }
        }

        System.out.println("--------------- [ 연결선 (RED THREAD BOARD) ] ---------------");
        if (linkCount == 0) {
            System.out.println("  아직 빨간 실로 연결된 단서가 없습니다.");
        } else {
            for (int i = 0; i < linkCount; i++) {
                Evidence a = findById(linkStartIds[i]);
                Evidence b = findById(linkEndIds[i]);
                String kwA = (a != null) ? a.getKeyword() : "";
                String kwB = (b != null) ? b.getKeyword() : "";
                System.out.printf("  [단서 #%d <%s>] ===( RED THREAD #%d )===> [단서 #%d <%s>]%n",
                        linkStartIds[i], kwA, (i + 1), linkEndIds[i], kwB);
            }
        }
        System.out.println("==============================================================");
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

    public boolean connect(int id1, int id2) {
        Evidence a = findById(id1);
        Evidence b = findById(id2);
        if (a == null || b == null || id1 == id2 || linkCount >= linkStartIds.length) {
            return false;
        }
        // 추가 코드: 이미 존재하는 연결인지 검사
        for (int i = 0; i < linkCount; i++) {
            if ((linkStartIds[i] == id1 && linkEndIds[i] == id2)
                    || (linkStartIds[i] == id2 && linkEndIds[i] == id1)) {
                return false;
            }
        }

        linkStartIds[linkCount] = id1;
        linkEndIds[linkCount] = id2;
        linkCount++;
        return true;
    }

    @Override
    public boolean verifyConnection(Evidence a, Evidence b) {
        if (a == null || b == null) {
            return false;
        }
        // TODO: 시나리오별 핵심 연결 쌍 규칙 정교화 (예: 장부(5통) + 숨겨진 편지(2통), 신문(10/14) + 새장)
        return a.isKeyClue() && b.isKeyClue();
    }

    @Override
    public String describeConnection(Evidence a, Evidence b) {
        if (verifyConnection(a, b)) {
            return "핵심 단서끼리 맞물렸습니다! 숨겨진 정황에 한 걸음 다가갔습니다.";
        }
        return "연결선은 그어졌지만, 아직 결정적인 모순/핵심 단서 조합으로 확인되지 않았습니다.";
    }
}