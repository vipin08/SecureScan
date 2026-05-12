package org.zaproxy.zap.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import org.junit.jupiter.api.Test;

class StructuralNodeModifierUnitTest {

    @Test
    void shouldCreateFromStringWithoutPattern() {

        var data = "{\"name\":\"name\", \"type\":\"StructuralParameter\"}";

        var snm = new StructuralNodeModifier(data);

        assertThat(snm.getName(), is(equalTo("name")));
        assertThat(snm.getType(), is(equalTo(StructuralNodeModifier.Type.StructuralParameter)));
        assertThat(snm.getPattern(), is(nullValue()));
    }
}
