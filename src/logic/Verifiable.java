package logic;

import model.Evidence;

public interface Verifiable {
    boolean verifyConnection(Evidence a, Evidence b);

    String describeConnection(Evidence a, Evidence b);
}
