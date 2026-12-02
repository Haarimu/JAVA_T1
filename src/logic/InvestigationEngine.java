package logic;

import exception.InvalidChoiceException;
import java.util.Scanner;
import model.CaseFile;
import model.Evidence;
import model.Post;
import java.util.Set;
import java.util.HashSet;

public class InvestigationEngine {
    private int score;
    private final InputValidator validator = new InputValidator();

    public InvestigationEngine() {
        this.score = 0;
    }

    public int getScore() {
        return score;
    }

    public void runCase(CaseFile caseFile, Scanner scanner) {
        InvestigationBoard board = new InvestigationBoard(30);
        int totalDays = caseFile.getTotalDays();

        System.out.println("\n==============================================================");
        System.out.printf("사건 #%d: %s%n", caseFile.getCaseNumber(), caseFile.getTitle());
        System.out.printf("배경: %s | 의뢰인: %s | 기한: %d일%n",
                caseFile.getSetting(), caseFile.getClientName(), totalDays);
        System.out.println("브리핑: " + caseFile.getBriefing());
        System.out.println("==============================================================");

        for (int day = 1; day <= totalDays; day++) {
            if (day < totalDays) {
                playInvestigationDay(day, caseFile, board, scanner);
            } else {
                playFinalDay(day, caseFile, board, scanner);
            }
        }
    }

    private void playInvestigationDay(int day, CaseFile caseFile, InvestigationBoard board, Scanner scanner) {
        int actionsLeft = 3;
        printDayBanner(day, actionsLeft, board);
        printDailyEventMessage(day);

        while (actionsLeft > 0) {
            printStatusBar(day, actionsLeft, board);
            System.out.println("  1. 기록/증언 열람 및 키워드 단서 수집  [-1 행동]");
            System.out.println("  2. 수사 보드 보기 & 정렬               [행동 소모 없음]");
            System.out.println("  3. 단서 2개 연결하기 (빨간 실 추리)   [-1 행동]");
            System.out.println("  4. 오늘 일과를 마치고 다음 날로 이동");
            System.out.print("> 선택 (1~4): ");

            int choice = readIntInRange(scanner, 1, 4);
            switch (choice) {
                case 1:
                    collectClue(day, caseFile, board, scanner);
                    actionsLeft--;
                    break;
                case 2:
                    System.out.print("> 정렬 기준 (1: 번호순, 2: 구분순, 3: 키워드순): ");
                    int sortType = readIntInRange(scanner, 1, 3);
                    board.printBoard(sortType);
                    break;
                case 3:
                    connectClues(board, scanner);
                    actionsLeft--;
                    break;
                case 4:
                    System.out.println("\n>> " + day + "일차 수사를 마무리하고 밤을 보냅니다.");
                    return;
                default:
                    break;
            }
        }
        System.out.println("\n>> " + day + "일차 행동 기회를 모두 소진했습니다. 다음 날로 넘어갑니다.");
    }
    private int readIntInRange(Scanner scanner, int min, int max) {
        while (true) {
            String raw = scanner.nextLine();
            try {
                return validator.parseChoiceInRange(raw, min, max);
            } catch (NumberFormatException e) {
                System.out.print("숫자만 입력해 주세요 (" + min + "~" + max + "): ");
            } catch (InvalidChoiceException e) {
                System.out.print(e.getMessage() + " 다시 입력: ");
            }
        }
    }
    private void printDayBanner(int day, int actionsLeft, InvestigationBoard board) {
        System.out.println("\n==============================================================");
        System.out.printf("  DAY %d / 4  |  초기 행동: %d회  |  단서: %d개  |  연결: %d개%n",
                day, actionsLeft, board.getCollectedCount(), board.getLinkCount());
        System.out.println("==============================================================");
    }

    private void printStatusBar(int day, int actionsLeft, InvestigationBoard board) {
        System.out.println("\n--------------------------------------------------------------");
        System.out.printf("  [ %d일차 | 남은 행동: %d회 | 점수: %d점 | 단서: %d개 | 연결: %d개 ]%n",
                day, actionsLeft, score, board.getCollectedCount(), board.getLinkCount());
        System.out.println("--------------------------------------------------------------");
    }

    private void printDailyEventMessage(int day) {
        if (day == 1) {
            System.out.println("[수신/안내] 에드먼드가 세 통의 편지와 10월 14일 발송 단서를 내놓았습니다.");
        } else if (day == 2) {
            System.out.println("[수신/안내] 발신인 탐문과 가게 장부 조사 중 '다섯 통' 기록과 숨겨진 편지 단서가 수면 위로 떠오릅니다.");
        } else if (day == 3) {
            System.out.println("[수신/안내] 옛 극장 신문과 전 주인 메모, 은제 새장 장식품이 약속의 실마리를 가리킵니다.");
        }
    }

    private void collectClue(int day, CaseFile caseFile, InvestigationBoard board, Scanner scanner) {
        System.out.println("\n[조사 자료]");
        Post[] posts = caseFile.getPosts();
        for (int i = 0; i < posts.length; i++) {
            System.out.println(" - " + posts[i].toString());
            System.out.println("   " + posts[i].getDetailSummary());
        }

        System.out.println("\n[수집할 키워드 단서 선택]");
        Evidence[] list = caseFile.getEvidences();
        for (int i = 0; i < list.length; i++) {
            String dayHint = (list[i].getUnlockDay() <= day) ? "조사 가능" : (list[i].getUnlockDay() + "일차 이후 심화 단서");
            System.out.printf("%d. [%s] 키워드 <%s> - %s (%s)%n",
                    (i + 1), list[i].getOriginChannel(), list[i].getKeyword(), list[i].getDescription(), dayHint);
        }
        System.out.print("수집할 단서 번호를 입력하세요: ");
        int idx = readIntInRange(scanner, 1, list.length) - 1;

        Evidence target = list[idx];
        if (board.addEvidence(target)) {
            int gained = (target.getUnlockDay() <= day) ? 50 : 30;
            score += gained;
            System.out.printf("단서 <%s>를 수사 보드에 수집했습니다! (+%d점)%n", target.getKeyword(), gained);
        } else {
            System.out.println("이미 수집된 단서입니다.");
        }
    }


    private void connectClues(
            InvestigationBoard board, Scanner scanner) {

        board.printBoard(1);

        if (board.getKeywords().size() < 2) {
            System.out.println("키워드를 2개 이상 수집해야 합니다.");
            return;
        }

        System.out.print("조합 번호 입력 (C01~C08): ");
        String ruleId = scanner.nextLine().trim().toUpperCase();

        System.out.print("연결할 키워드 개수 (2~3개): ");
        int count = readIntInRange(scanner, 2, 3);

        Set<String> selectedKeywords = new HashSet<>();

        for (int i = 0; i < count; i++) {

            System.out.print((i + 1) + "번째 키워드 ID: ");

            String keyword =
                    scanner.nextLine().trim().toUpperCase();

            if (!selectedKeywords.add(keyword)) {
                System.out.println("같은 키워드는 중복 선택할 수 없습니다.");
                return;
            }
        }

        CombineResult result =
                board.connect(ruleId, selectedKeywords);

        switch (result) {

            case SUCCESS:
                score += 4;
                System.out.println(
                        board.describeConnection(ruleId));
                System.out.println("추리 성공! (+4점)");
                break;

            case ALREADY_SOLVED:
                System.out.println("이미 성공한 조합입니다.");
                break;

            case NOT_COLLECTED:
                System.out.println("수집하지 않은 키워드입니다.");
                break;

            case WRONG:
                System.out.println("올바른 조합이 아닙니다.");
                break;
        }
    }


    private int readPositiveId(Scanner scanner) {
        while (true) {
            String raw = scanner.nextLine();
            try {
                return validator.parsePositiveId(raw);
            } catch (NumberFormatException e) {
                System.out.print("단서 번호는 숫자로 입력해 주세요: ");
            } catch (InvalidChoiceException e) {
                System.out.print(e.getMessage() + " 다시 입력: ");
            }
        }
    }

    private void playFinalDay(int day, CaseFile caseFile, InvestigationBoard board, Scanner scanner) {
        System.out.printf("%n=== [ %d일차: 의뢰인(%s)에게 최종 진실 전달 ] ===%n", day, caseFile.getClientName());
        board.printBoard(1);

        String[] options = caseFile.getTruthOptions();
        System.out.println("의뢰인에게 전달할 사건의 진실을 선택하세요:");
        for (int i = 0; i < options.length; i++) {
            System.out.printf("%d. %s%n", (i + 1), options[i]);
        }
        System.out.print("> 선택 번호: ");
        int pick = readIntInRange(scanner, 1, options.length) - 1;

        if (pick == caseFile.getCorrectTruthIndex()) {
            score += 250;
            System.out.println("\n[진실 도달] 단서들이 하나로 이어졌습니다! (+250점)");
        } else {
            System.out.println("\n[추리 재검토 필요] 단서들의 연결 고리를 다시 맞춰볼 여지가 있습니다.");
        }
        System.out.println("결말 해설: " + caseFile.getEndingSummary());
        System.out.printf("최종 누적 점수: %d점 (수집 단서 %d개 / 연결선 %d개)%n",
                score, board.getCollectedCount(), board.getLinkCount());
    }

}