package org.zaproxy.zap.extension.ascan;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.WithConfigsTest;

class PolicyManagerUnitTest extends WithConfigsTest {

    private static final String POLICY_EXTENSION = ".policy";

    @Test
    void shouldCreatePolicyFileIfSavingPolicy() throws Exception {

        ExtensionActiveScan activeScan = new ExtensionActiveScan();
        PolicyManager policyManager = new PolicyManager(activeScan);
        policyManager.init();

        ScanPolicy policy = new ScanPolicy();
        policy.setName("test");

        File file = new File(Constant.getPoliciesDir(), policy.getName() + POLICY_EXTENSION);

        policyManager.savePolicy(policy);

        assertTrue(file.exists());
    }

    @Test
    void shouldChangePolicyFileNameIfModifyingPolicyName() throws Exception {

        ExtensionActiveScan activeScan = new ExtensionActiveScan();
        PolicyManager policyManager = new PolicyManager(activeScan);
        policyManager.init();

        ScanPolicy policy = new ScanPolicy();
        policy.setName("test");

        File file = new File(Constant.getPoliciesDir(), policy.getName() + POLICY_EXTENSION);

        ScanPolicy newPolicy = new ScanPolicy();
        newPolicy.setName("newTest");
        File newFile = new File(Constant.getPoliciesDir(), newPolicy.getName() + POLICY_EXTENSION);
        policyManager.savePolicy(policy);

        policyManager.savePolicy(newPolicy, "test");

        assertFalse(file.exists());
        assertTrue(newFile.exists());
    }

    @Test
    void shouldChangePolicyNameIfModifyingUpperOrLowerCase() throws Exception {

        ExtensionActiveScan activeScan = new ExtensionActiveScan();
        PolicyManager policyManager = new PolicyManager(activeScan);
        policyManager.init();

        ScanPolicy policy = new ScanPolicy();
        policy.setName("test");

        File file = new File(Constant.getPoliciesDir(), policy.getName() + POLICY_EXTENSION);

        ScanPolicy newPolicy = new ScanPolicy();
        newPolicy.setName("TeSt");
        File newFile = new File(Constant.getPoliciesDir(), newPolicy.getName() + POLICY_EXTENSION);
        policyManager.savePolicy(policy);

        policyManager.savePolicy(newPolicy, "test");

        assertFalse(existsFileCaseSensitive(file.getName()));
        assertTrue(newFile.exists());
    }

    private static boolean existsFileCaseSensitive(String filename) {
        String[] files = Constant.getPoliciesDir().list();
        for (String file : files) {
            if (file.equals(filename)) {
                return true;
            }
        }
        return false;
    }
}
