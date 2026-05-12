package org.zaproxy.zap;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class VersionUnitTest {

    @Test
    void shouldThrowExceptionIfVersionIsNull() {

        String version = null;

        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> new Version(version));

        assertThat(e.getMessage(), containsString("null"));
    }

    @Test
    void shouldThrowExceptionIfVersionIsEmpty() {

        String version = "";

        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> new Version(version));

        assertThat(e.getMessage(), containsString("empty"));
    }

    @Test
    void shouldNotAcceptVersionWithOnlyMajorVersion() {

        String versionWithOnlyMajorNumber = "1";

        IllegalArgumentException e =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new Version(versionWithOnlyMajorNumber));

        assertThat(e.getMessage(), containsString("is not valid"));
    }

    @Test
    void shouldNotAcceptVersionWithOnlyMajorAndMinorVersion() {

        String versionWithOnlyMajorAndMinorNumbers = "1.0";

        IllegalArgumentException e =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new Version(versionWithOnlyMajorAndMinorNumbers));

        assertThat(e.getMessage(), containsString("is not valid"));
    }

    @Test
    void shouldAcceptVersionWithMajorMinorAndPatchNumbers() {

        String versionWithOnlyMajorMinorAndPatchNumbers = "1.0.0";

        assertDoesNotThrow(() -> new Version(versionWithOnlyMajorMinorAndPatchNumbers));
    }

    @Test
    void shouldAcceptVersionWithPreReleaseIdentifier() {

        String versionWithPreReleaseIdentifiers = "1.2.3-SNAPSHOT";

        assertDoesNotThrow(() -> new Version(versionWithPreReleaseIdentifiers));
    }

    @Test
    void shouldReturnTrueWhenEqualingToTheSameVersionNumber() {

        Version version = new Version("1.0.0");
        Version differentVersion = new Version("1.0.0");

        boolean equals = version.equals(differentVersion);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldReturnFalseWhenEqualingToDifferentVersionNumbers() {

        Version version = new Version("1.0.0");
        Version differentVersion = new Version("2.0.0");

        boolean equals = version.equals(differentVersion);

        assertThat(equals, is(equalTo(false)));
    }

    @Test
    void shouldReturnPositiveNumberWhenComparingToOlderPatchVersion() {

        Version version = new Version("2.0.1");
        Version olderVersion = new Version("2.0.0");

        int comparisonResult = version.compareTo(olderVersion);

        assertThat(comparisonResult, is(greaterThan(0)));
    }

    @Test
    void shouldReturnPositiveNumberWhenComparingToOlderMinorVersion() {

        Version version = new Version("2.1.0");
        Version olderVersion = new Version("2.0.0");

        int comparisonResult = version.compareTo(olderVersion);

        assertThat(comparisonResult, is(greaterThan(0)));
    }

    @Test
    void shouldReturnPositiveNumberWhenComparingToOlderMajorVersion() {

        Version version = new Version("3.0.0");
        Version olderVersion = new Version("2.0.0");

        int comparisonResult = version.compareTo(olderVersion);

        assertThat(comparisonResult, is(greaterThan(0)));
    }

    @Test
    void shouldReturnZeroWhenComparingToEqualVersion() {

        Version version = new Version("1.0.0");
        Version sameVersion = new Version("1.0.0");

        int comparisonResult = version.compareTo(sameVersion);

        assertThat(comparisonResult, is(equalTo(0)));
    }

    @Test
    void shouldReturnNegativeNumberWhenComparingToNewerPatchVersion() {

        Version version = new Version("1.0.0");
        Version newerVersion = new Version("1.0.1");

        int comparisonResult = version.compareTo(newerVersion);

        assertThat(comparisonResult, is(lessThan(0)));
    }

    @Test
    void shouldReturnNegativeNumberWhenComparingToNewerMinorVersion() {

        Version version = new Version("1.0.0");
        Version newerVersion = new Version("1.1.0");

        int comparisonResult = version.compareTo(newerVersion);

        assertThat(comparisonResult, is(lessThan(0)));
    }

    @Test
    void shouldReturnNegativeNumberWhenComparingToNewerMajorVersion() {

        Version version = new Version("1.0.0");
        Version newerVersion = new Version("2.0.0");

        int comparisonResult = version.compareTo(newerVersion);

        assertThat(comparisonResult, is(lessThan(0)));
    }

    @Test
    void shouldMatchExactVersion() {

        Version version = new Version("1.2.3");
        String rangeVersion = "1.2.3";

        boolean matchResult = version.matches(rangeVersion);

        assertThat(matchResult, is(equalTo(true)));
    }

    @Test
    void shouldMatchAllVersionsWithWildcardRange() {

        List<Version> versions =
                Arrays.asList(new Version("0.0.1"), new Version("0.2.0"), new Version("3.0.0"));
        String rangeVersion = "*";
        for (Version version : versions) {

            boolean matchResult = version.matches(rangeVersion);

            assertThat(matchResult, is(equalTo(true)));
        }
    }

    @Test
    void shouldMatchMinorWildcardedVersionWithEqualMajorVersion() {

        Version version = new Version("1.0.0");
        String rangeVersion = "1.*";

        boolean matchResult = version.matches(rangeVersion);

        assertThat(matchResult, is(equalTo(true)));
    }

    @Test
    void shouldMatchMinorWildcardedVersionWithEqualMajorVersionAndDifferentMinorVersion() {

        Version version = new Version("1.5.0");
        String rangeVersion = "1.*";

        boolean matchResult = version.matches(rangeVersion);

        assertThat(matchResult, is(equalTo(true)));
    }

    @Test
    void shouldMatchMinorWildcardedVersionWithEqualMajorVersionAndDifferentPatchVersion() {

        Version version = new Version("1.0.4");
        String rangeVersion = "1.*";

        boolean matchResult = version.matches(rangeVersion);

        assertThat(matchResult, is(equalTo(true)));
    }

    @Test
    void shouldMatchMinorWildcardedVersionWithEqualMajorVersionAndDifferentMinorAndPatchVersion() {

        Version version = new Version("1.9.3");
        String rangeVersion = "1.*";

        boolean matchResult = version.matches(rangeVersion);

        assertThat(matchResult, is(equalTo(true)));
    }

    @Test
    void shouldNotMatchMinorWildcardedVersionWithGreaterMajorVersion() {

        Version version = new Version("2.0.0");
        String rangeVersion = "1.*";

        boolean matchResult = version.matches(rangeVersion);

        assertThat(matchResult, is(equalTo(false)));
    }

    @Test
    void shouldReturnVersionAsString() {

        Version version = new Version("1.2.3");

        String string = version.toString();

        assertThat(string, is(equalTo("1.2.3")));
    }
}
