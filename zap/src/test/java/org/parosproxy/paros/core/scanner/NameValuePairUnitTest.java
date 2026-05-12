package org.parosproxy.paros.core.scanner;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import org.junit.jupiter.api.Test;

class NameValuePairUnitTest {

    private static final String NAME = "name";
    private static final String VALUE = "value";

    @Test
    void shouldCreateNameValuePair() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);

        assertThat(nameValuePair.getName(), is(equalTo(NAME)));
        assertThat(nameValuePair.getValue(), is(equalTo(VALUE)));
        assertThat(nameValuePair.getType(), is(equalTo(1)));
        assertThat(nameValuePair.getPosition(), is(equalTo(2)));
    }

    @Test
    void shouldCreateNameValuePairWithNegativeTypeAndPosition() {

        NameValuePair nameValuePair = new NameValuePair(-1, NAME, VALUE, -2);

        assertThat(nameValuePair.getType(), is(equalTo(-1)));
        assertThat(nameValuePair.getPosition(), is(equalTo(-2)));
    }

    @Test
    void shouldCreateNameValuePairWithNullNameAndValue() {

        NameValuePair nameValuePair = new NameValuePair(1, null, null, 2);

        assertThat(nameValuePair.getName(), is(nullValue()));
        assertThat(nameValuePair.getValue(), is(nullValue()));
    }

    @Test
    void shouldSetName() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        String name = "AnotherName";

        nameValuePair.setName(name);

        assertThat(nameValuePair.getName(), is(equalTo(name)));
    }

    @Test
    void shouldSetValue() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        String value = "AnotherValue";

        nameValuePair.setValue(value);

        assertThat(nameValuePair.getValue(), is(equalTo(value)));
    }

    @Test
    void shouldSetPosition() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        int position = 10;

        nameValuePair.setPosition(position);

        assertThat(nameValuePair.getPosition(), is(equalTo(position)));
    }

    @Test
    void shouldProduceConsistentHashCodes() {

        NameValuePair[] nameValuePairs = {
            new NameValuePair(1, NAME, VALUE, 2),
            new NameValuePair(3, NAME, null, 4),
            new NameValuePair(5, null, VALUE, 6),
            new NameValuePair(-341, null, null, -950)
        };
        int[] expectedHashCodes = {1834755624, 1722784887, 112902163, 0};
        for (int i = 0; i < nameValuePairs.length; i++) {

            assertThat(nameValuePairs[i].hashCode(), is(equalTo(expectedHashCodes[i])));
        }
    }

    @Test
    void shouldBeEqualToItself() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);

        boolean equals = nameValuePair.equals(nameValuePair);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldBeEqualToDifferentNameValuePairWithSameContents() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        NameValuePair otherEqualNameValuePair = new NameValuePair(1, NAME, VALUE, 2);

        boolean equals = nameValuePair.equals(otherEqualNameValuePair);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldBeEqualToDifferentNameValuePairWithNullNames() {

        NameValuePair nameValuePair = new NameValuePair(1, null, VALUE, 2);
        NameValuePair otherEqualNameValuePair = new NameValuePair(1, null, VALUE, 2);

        boolean equals = nameValuePair.equals(otherEqualNameValuePair);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldBeEqualToDifferentNameValuePairWithNullValues() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, null, 2);
        NameValuePair otherEqualNameValuePair = new NameValuePair(1, NAME, null, 2);

        boolean equals = nameValuePair.equals(otherEqualNameValuePair);

        assertThat(equals, is(equalTo(true)));
    }

    @Test
    void shouldNotBeEqualToNull() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);

        boolean equals = nameValuePair.equals(null);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToNameValuePairWithJustDifferentName() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        NameValuePair otherNameValuePair = new NameValuePair(1, "OtherName", VALUE, 2);

        boolean equals = nameValuePair.equals(otherNameValuePair);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToNameValuePairWithJustDifferentNullName() {

        NameValuePair nameValuePair = new NameValuePair(1, null, VALUE, 2);
        NameValuePair otherNameValuePair = new NameValuePair(1, NAME, VALUE, 2);

        boolean equals = nameValuePair.equals(otherNameValuePair);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToNameValuePairWithJustDifferentValue() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        NameValuePair otherNameValuePair = new NameValuePair(1, NAME, "OtherValue", 2);

        boolean equals = nameValuePair.equals(otherNameValuePair);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToNameValuePairWithJustDifferentNullValue() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, null, 2);
        NameValuePair otherNameValuePair = new NameValuePair(1, NAME, VALUE, 2);

        boolean equals = nameValuePair.equals(otherNameValuePair);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToNameValuePairWithJustDifferentType() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        NameValuePair otherNameValuePair = new NameValuePair(8, NAME, VALUE, 2);

        boolean equals = nameValuePair.equals(otherNameValuePair);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToNameValuePairWithJustDifferentPosition() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        NameValuePair otherNameValuePair = new NameValuePair(1, NAME, VALUE, 5);

        boolean equals = nameValuePair.equals(otherNameValuePair);

        assertThat(equals, is(false));
    }

    @Test
    void shouldNotBeEqualToExtendedNameValuePair() {

        NameValuePair nameValuePair = new NameValuePair(1, NAME, VALUE, 2);
        NameValuePair otherNameValuePair = new NameValuePair(1, NAME, VALUE, 2) {

                };

        boolean equals = nameValuePair.equals(otherNameValuePair);

        assertThat(equals, is(false));
    }

    @Test
    void shouldProduceConsistentStringRepresentations() {

        NameValuePair[] nameValuePairs = {
            new NameValuePair(1, NAME, VALUE, 2),
            new NameValuePair(3, NAME, null, 4),
            new NameValuePair(5, null, VALUE, 6),
            new NameValuePair(7, null, null, 8)
        };
        String[] expectedStringRepresentations = {
            "[Position=2, Type=1, Name=" + NAME + ", Value=" + VALUE + "]",
            "[Position=4, Type=3, Name=" + NAME + "]",
            "[Position=6, Type=5, Value=" + VALUE + "]",
            "[Position=8, Type=7]"
        };
        for (int i = 0; i < nameValuePairs.length; i++) {

            assertThat(nameValuePairs[i].toString(), is(equalTo(expectedStringRepresentations[i])));
        }
    }

    @Test
    void shouldOrderByTypeFirst() {

        NameValuePair p1 = new NameValuePair(1, NAME, VALUE, 1);
        NameValuePair p2 = new NameValuePair(2, NAME, VALUE, 1);

        assertThat(p1.compareTo(p2), is(equalTo(1)));
        assertThat(p2.compareTo(p1), is(equalTo(-1)));
    }

    @Test
    void shouldOrderByTypeThenPosition() {

        NameValuePair p1 = new NameValuePair(1, NAME, VALUE, 1);
        NameValuePair p2 = new NameValuePair(1, NAME, VALUE, 2);

        assertThat(p1.compareTo(p2), is(equalTo(1)));
        assertThat(p2.compareTo(p1), is(equalTo(-1)));
    }

    @Test
    void shouldOrderByTypeThenPositionThenName() {

        NameValuePair pA = new NameValuePair(1, "A", VALUE, 1);
        NameValuePair pB = new NameValuePair(1, "B", VALUE, 1);
        NameValuePair pNull = new NameValuePair(1, null, VALUE, 1);

        assertThat(pA.compareTo(pB), is(equalTo(1)));
        assertThat(pB.compareTo(pA), is(equalTo(-1)));
        assertThat(pA.compareTo(pNull), is(equalTo(1)));
        assertThat(pNull.compareTo(pA), is(equalTo(-1)));
    }

    @Test
    void shouldOrderByTypeThenPositionThenNameThenValue() {

        NameValuePair pA = new NameValuePair(1, NAME, "A", 1);
        NameValuePair pB = new NameValuePair(1, NAME, "B", 1);
        NameValuePair pNull = new NameValuePair(1, NAME, null, 1);

        assertThat(pA.compareTo(pB), is(equalTo(1)));
        assertThat(pB.compareTo(pA), is(equalTo(-1)));
        assertThat(pA.compareTo(pNull), is(equalTo(1)));
        assertThat(pNull.compareTo(pA), is(equalTo(-1)));
    }
}
