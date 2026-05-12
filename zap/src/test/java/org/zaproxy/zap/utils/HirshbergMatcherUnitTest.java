package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class HirshbergMatcherUnitTest {

    private static final String EMPTY_STRING = "";
    private static final String NON_EMPTY_STRING = "Non Empty String";

    @Test
    void shouldFailToGetLCSIfStringAIsNull() {

        HirshbergMatcher matcher = new HirshbergMatcher();
        String strA = null;
        String strB = NON_EMPTY_STRING;

        assertThrows(NullPointerException.class, () -> matcher.getLCS(strA, strB));
    }

    @Test
    void shouldFailToGetLCSIfStringBIsNull() {

        HirshbergMatcher matcher = new HirshbergMatcher();
        String strA = NON_EMPTY_STRING;
        String strB = null;

        assertThrows(NullPointerException.class, () -> matcher.getLCS(strA, strB));
    }

    @Test
    void shouldReturnEmptyStringWhenGettingLCSIfStringAIsEmpty() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        String lcs = matcher.getLCS(EMPTY_STRING, NON_EMPTY_STRING);

        assertThat(lcs, is(equalTo(EMPTY_STRING)));
    }

    @Test
    void shouldReturnEmptyStringWhenGettingLCSIfStringBIsEmpty() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        String lcs = matcher.getLCS(NON_EMPTY_STRING, EMPTY_STRING);

        assertThat(lcs, is(equalTo(EMPTY_STRING)));
    }

    @Test
    void shouldReturnEmptyStringWhenGettingLCSOfEmptyStrings() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        String lcs = matcher.getLCS(EMPTY_STRING, EMPTY_STRING);

        assertThat(lcs, is(equalTo(EMPTY_STRING)));
    }

    @Test
    void shouldReturnLCSWhenGettingLCSOfCommonStrings() {

        String stringA = "GTCGTTCGGAATGCCGTTGCTCTGTAAA";
        String stringB = "ACCGGTCGAGTGCGCGGAAGCCGGCCGAA";
        HirshbergMatcher matcher = new HirshbergMatcher();

        String lcs = matcher.getLCS(stringA, stringB);

        assertThat(lcs, is(equalTo("GTCGTCGGAAGCCGGCCGAA")));
    }

    @Test
    void shouldReturnSameLCSWhenSwitchingPositionsOfCommonStrings() {

        String stringA = "human";
        String stringB = "chimpanzee";
        HirshbergMatcher matcher = new HirshbergMatcher();

        String lcs1 = matcher.getLCS(stringA, stringB);
        String lcs2 = matcher.getLCS(stringB, stringA);

        assertThat(lcs1, is(equalTo(lcs2)));
        assertThat(lcs2, is(equalTo("hman")));
    }

    @Test
    void shouldReturnLCSEqualToStringsIfStringsAreEqual() {

        String stringA = "ABC";
        String stringB = stringA;
        HirshbergMatcher matcher = new HirshbergMatcher();

        String lcs = matcher.getLCS(stringA, stringB);

        assertThat(lcs, is(equalTo(stringB)));
    }

    @Test
    void shouldReturnEmptyStringWhenGettingLCSOfUncommonStrings() {

        String stringA = "man";
        String stringB = "pig";
        HirshbergMatcher matcher = new HirshbergMatcher();

        String lcs = matcher.getLCS(stringA, stringB);

        assertThat(lcs, is(equalTo(EMPTY_STRING)));
    }

    @Test
    void shouldReturnMinMatchRatioIfStringAIsNull() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(null, NON_EMPTY_STRING);

        assertThat(ratio, is(equalTo(HirshbergMatcher.MIN_RATIO)));
    }

    @Test
    void shouldReturnMinMatchRatioIfStringBIsNull() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(NON_EMPTY_STRING, null);

        assertThat(ratio, is(equalTo(HirshbergMatcher.MIN_RATIO)));
    }

    @Test
    void shouldReturnMaxMatchRatioIfBothStringsAreNull() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(null, null);

        assertThat(ratio, is(equalTo(HirshbergMatcher.MAX_RATIO)));
    }

    @Test
    void shouldReturnMinMatchRatioIfStringAIsEmpty() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(EMPTY_STRING, NON_EMPTY_STRING);

        assertThat(ratio, is(equalTo(HirshbergMatcher.MIN_RATIO)));
    }

    @Test
    void shouldReturnMinMatchRatioIfStringBIsEmpty() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(NON_EMPTY_STRING, EMPTY_STRING);

        assertThat(ratio, is(equalTo(HirshbergMatcher.MIN_RATIO)));
    }

    @Test
    void shouldReturnMaxMatchRatioIfBothStringsAreEmpty() {

        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(EMPTY_STRING, EMPTY_STRING);

        assertThat(ratio, is(equalTo(HirshbergMatcher.MAX_RATIO)));
    }

    @Test
    void shouldReturnCorrectMatchRatioForCommonStrings() {

        String stringA = "capital";
        String stringB = "apple";
        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(stringA, stringB);

        assertThat(ratio, is(closeTo(0.4285, 0.001)));
    }

    @Test
    void shouldReturnMaxMatchRatioForEqualStrings() {

        String stringA = "ca";
        String stringB = stringA;
        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(stringA, stringB);

        assertThat(ratio, is(equalTo(HirshbergMatcher.MAX_RATIO)));
    }

    @Test
    void shouldReturnZeroMatchRatioForUncommonStrings() {

        String stringA = "ABC";
        String stringB = "XYZ";
        HirshbergMatcher matcher = new HirshbergMatcher();

        double ratio = matcher.getMatchRatio(stringA, stringB);

        assertThat(ratio, is(equalTo(0.0)));
    }
}
