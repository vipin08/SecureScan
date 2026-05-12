package org.zaproxy.testutils;

import java.util.concurrent.Callable;
import org.assertj.swing.edt.FailOnThreadViolationRepaintManager;
import org.assertj.swing.edt.GuiActionRunnable;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.testing.AssertJSwingTestCaseTemplate;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(GuiCondition.class)
public abstract class AbstractGuiTest extends AssertJSwingTestCaseTemplate {

    @BeforeAll
    static void installEdtCheck() {
        FailOnThreadViolationRepaintManager.install();
    }

    @AfterAll
    static void uninstallEdtCheck() {
        FailOnThreadViolationRepaintManager.uninstall();
    }

    @BeforeEach
    void setup() {
        setUpRobot();
    }

    @AfterEach
    void clean() {
        cleanUp();
    }

    protected static <T> T executeInEdt(Callable<T> callable) {
        return GuiActionRunner.execute(callable);
    }

    protected static void executeInEdt(GuiActionRunnable task) {
        GuiActionRunner.execute(task);
    }
}
