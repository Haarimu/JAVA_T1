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

        CaseFile case01 = repository.createCase01();
        engine.runCase(case01, scanner);

        scanner.close();
    }
}