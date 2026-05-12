package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

class UtilUnitTest {

    @Test
    void shouldPauseForGivenDuration() {

        int intendedPause = 500;

        long startTime = System.currentTimeMillis();
        Util.sleep(intendedPause);
        long endTime = System.currentTimeMillis();
        double pause = endTime - startTime;

        assertThat(pause, is(closeTo(intendedPause, 100d))); 
    }
}
