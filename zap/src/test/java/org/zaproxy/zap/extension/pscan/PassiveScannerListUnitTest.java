package org.zaproxy.zap.extension.pscan;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.zaproxy.zap.extension.pscan.scanner.RegexAutoTagScanner;

@SuppressWarnings("removal")
class PassiveScannerListUnitTest {

    private PassiveScannerList psl;

    @BeforeEach
    void setUp() throws Exception {
        psl = new PassiveScannerList();
    }

    @Test
    void shouldHaveNoScannersByDefault() {
        assertThat(psl.list(), is(empty()));
    }

    @Test
    void shouldAddPassiveScanner() {

        PassiveScanner scanner = mock(PassiveScanner.class);

        boolean scannerAdded = psl.add(scanner);

        assertThat(psl.list(), contains(scanner));
        assertThat(scannerAdded, is(equalTo(true)));
    }

    @Test
    void shouldIgnorePassiveScannerWithSameName() {

        PassiveScanner scanner1 = mock(PassiveScanner.class);
        when(scanner1.getName()).thenReturn("PassiveScanner 1");
        PassiveScanner otherScannerWithSameName = mock(PassiveScanner.class);
        when(otherScannerWithSameName.getName()).thenReturn("PassiveScanner 1");

        psl.add(scanner1);
        boolean otherScannerAdded = psl.add(otherScannerWithSameName);

        assertThat(psl.list(), contains(scanner1));
        assertThat(otherScannerAdded, is(equalTo(false)));
    }

    @Test
    void shouldRemovePassiveScanner() {

        PassiveScanner scanner1 = mock(PassiveScanner.class);
        psl.add(scanner1);
        PassiveScanner scanner2 = mock(TestPassiveScanner.class);
        when(scanner2.getName()).thenReturn("TestPassiveScanner");
        psl.add(scanner2);

        PassiveScanner removedScanner = psl.removeScanner(scanner2.getClass().getName());

        assertThat(psl.list(), contains(scanner1));
        assertThat(removedScanner, is(sameInstance(scanner2)));
    }

    @Test
    void shouldNotRemovePassiveScannerNotAdded() {

        PassiveScanner scanner = mock(PassiveScanner.class);

        PassiveScanner removedScanner = psl.removeScanner(scanner.getClass().getName());

        assertThat(removedScanner, is(nullValue()));
    }

    @Test
    void shouldSetAutoTagScanners() {

        List<RegexAutoTagScanner> scanners = new ArrayList<>();
        RegexAutoTagScanner scanner1 = mock(RegexAutoTagScanner.class);
        when(scanner1.getName()).thenReturn("RegexAutoTagScanner 1");
        scanners.add(scanner1);
        RegexAutoTagScanner scanner2 = mock(RegexAutoTagScanner.class);
        when(scanner2.getName()).thenReturn("RegexAutoTagScanner 2");
        scanners.add(scanner2);

        psl.setAutoTagScanners(scanners);

        assertThat(psl.list(), contains(scanner1, scanner2));
    }

    @Test
    void shouldRemovePreviousAutoTagScannersButNotPassiveScanners() {

        RegexAutoTagScanner scanner1 = mock(RegexAutoTagScanner.class);
        when(scanner1.getName()).thenReturn("RegexAutoTagScanner 1");
        psl.add(scanner1);
        PassiveScanner scanner2 = mock(PassiveScanner.class);
        when(scanner2.getName()).thenReturn("PassiveScanner 1");
        psl.add(scanner2);
        List<RegexAutoTagScanner> scanners = new ArrayList<>();
        RegexAutoTagScanner scanner3 = mock(RegexAutoTagScanner.class);
        when(scanner3.getName()).thenReturn("RegexAutoTagScanner 2");
        scanners.add(scanner3);

        psl.setAutoTagScanners(scanners);

        assertThat(psl.list(), contains(scanner2, scanner3));
    }

    @Test
    void shouldIgnoreAutoTagScannerWithSameName() {

        List<RegexAutoTagScanner> scanners = new ArrayList<>();
        RegexAutoTagScanner scanner1 = mock(RegexAutoTagScanner.class);
        when(scanner1.getName()).thenReturn("RegexAutoTagScanner 1");
        scanners.add(scanner1);
        RegexAutoTagScanner otherScannerWithSameName = mock(RegexAutoTagScanner.class);
        when(otherScannerWithSameName.getName()).thenReturn("RegexAutoTagScanner 1");
        scanners.add(otherScannerWithSameName);

        psl.setAutoTagScanners(scanners);

        assertThat(psl.list(), contains(scanner1));
    }

    @Test
    void shouldAllowToChangeListWhileIterating() {

        PassiveScanner scanner1 = mock(PassiveScanner.class);
        psl.add(scanner1);
        RegexAutoTagScanner scanner2 = mock(RegexAutoTagScanner.class);
        when(scanner2.getName()).thenReturn("RegexAutoTagScanner");
        psl.add(scanner2);

        assertDoesNotThrow(
                () ->
                        psl.list()
                                .forEach(
                                        e -> {
                                            psl.removeScanner(e.getClass().getName());
                                            psl.add(e);
                                        }));
        assertThat(psl.list(), contains(scanner1, scanner2));
    }

    @Test
    void shouldAllowToChangeListWhileIteratingAfterSettingAutoTagScanners() {

        PassiveScanner scanner1 = mock(PassiveScanner.class);
        psl.add(scanner1);
        RegexAutoTagScanner scanner2 = mock(RegexAutoTagScanner.class);
        when(scanner2.getName()).thenReturn("RegexAutoTagScanner");
        List<RegexAutoTagScanner> autoTagScanners = new ArrayList<>();
        autoTagScanners.add(scanner2);
        psl.setAutoTagScanners(autoTagScanners);

        assertDoesNotThrow(
                () ->
                        psl.list()
                                .forEach(
                                        e -> {
                                            psl.removeScanner(e.getClass().getName());
                                            psl.add(e);
                                        }));
        assertThat(psl.list(), contains(scanner1, scanner2));
    }

    private static interface TestPassiveScanner extends PassiveScanner {

    }
}
