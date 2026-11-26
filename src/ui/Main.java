package ui;

import data.ScenarioRepository;
import java.util.Scanner;
import logic.InvestigationEngine;
import model.CaseFile;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ScenarioRepository repository = new ScenarioRepository();
        InvestigationEngine engine = new InvestigationEngine();

        System.out.println("==============================================================");
        System.out.println("          FAKE NEWS DETECTIVE : 네 번째 편지는 도착하지 않았다");
        System.out.println("==============================================================");

        CaseFile case01 = repository.createCase01();
        engine.runCase(case01, scanner);

        System.out.println("\n==============================================================");
        System.out.println("                  수사를 종료합니다. 수고하셨습니다!");
        System.out.println("==============================================================");

        scanner.close();
    }
}