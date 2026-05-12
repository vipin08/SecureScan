package org.zaproxy.testutils;

import java.awt.GraphicsEnvironment;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

public class GuiCondition implements ExecutionCondition {

    private static final ConditionEvaluationResult ENABLED =
            ConditionEvaluationResult.enabled("Environment not headless");
    private static final ConditionEvaluationResult DISABLED =
            ConditionEvaluationResult.disabled("Environment is headless");

    private static Boolean canRunTests;

    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
        if (!canRunGuiTests()) {
            return DISABLED;
        }
        return ENABLED;
    }

    private static boolean canRunGuiTests() {
        if (canRunTests == null) {
            if (GraphicsEnvironment.isHeadless()) {
                canRunTests = false;
            } else {
                try {

                    GraphicsEnvironment.getLocalGraphicsEnvironment();
                    canRunTests = true;
                } catch (Throwable e) {
                    canRunTests = false;
                }
            }
        }
        return canRunTests;
    }
}
