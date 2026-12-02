
package logic;


import java.util.Set;

public interface Verifiable {

    boolean verifyConnection(
            String ruleId,
            Set<String> selectedKeywords
    );

    String describeConnection(String ruleId);
}
