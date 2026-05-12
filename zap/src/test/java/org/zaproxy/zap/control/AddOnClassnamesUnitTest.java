package org.zaproxy.zap.control;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class AddOnClassnamesUnitTest {

    @Test
    void shouldFailToCreateAddOnClassnamesWithNullAllowed() throws Exception {

        List<String> allowed = null;

        IllegalArgumentException e =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new AddOnClassnames(allowed, Collections.emptyList()));

        assertThat(e.getMessage(), containsString("allowedClassnames"));
    }

    @Test
    void shouldFailToCreateAddOnClassnamesWithNullRestricted() throws Exception {

        List<String> restricted = null;

        IllegalArgumentException e =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new AddOnClassnames(Collections.emptyList(), restricted));

        assertThat(e.getMessage(), containsString("restrictedClassnames"));
    }

    @Test
    void shouldAllowAllWithAllAllowed() {

        assertThat(AddOnClassnames.ALL_ALLOWED.isAllowed("org.example.X"), is(equalTo(true)));
        assertThat(AddOnClassnames.ALL_ALLOWED.isAllowed("org.x.y.z.Class"), is(equalTo(true)));
    }

    @Test
    void shouldBeAllowedIfNothingAllowedNorRestricted() {

        List<String> allowed = Collections.emptyList();
        List<String> restricted = Collections.emptyList();

        AddOnClassnames addOnClassnames = new AddOnClassnames(allowed, restricted);

        assertThat(addOnClassnames.isAllowed("org.example.X"), is(equalTo(true)));
        assertThat(addOnClassnames.isAllowed("org.x.y.z.Class"), is(equalTo(true)));
    }

    @Test
    void shouldNotBeAllowedIfNotAllowed() {

        String allowedClass = "org.example.AllowedClass";
        String allowedPackage = "org.example.allowed.";
        List<String> allowed = Arrays.asList(allowedClass, allowedPackage);

        AddOnClassnames addOnClassnames = new AddOnClassnames(allowed, Collections.emptyList());

        assertThat(addOnClassnames.isAllowed(allowedClass), is(equalTo(true)));
        assertThat(addOnClassnames.isAllowed(allowedClass + "$1"), is(equalTo(true)));
        assertThat(addOnClassnames.isAllowed(allowedPackage + "ClassX"), is(equalTo(true)));
        assertThat(addOnClassnames.isAllowed(allowedPackage + "ClassY"), is(equalTo(true)));
        assertThat(addOnClassnames.isAllowed("org.example.ClassNotAllowed"), is(equalTo(false)));
        assertThat(
                addOnClassnames.isAllowed("org.example.package.not.allowed.Class"),
                is(equalTo(false)));
    }

    @Test
    void shouldBeAllowedIfNotRestricted() {

        String restrictedClass = "org.example.RestrictedClass";
        String restrictedPackage = "org.example.restricted.";
        List<String> restricted = Arrays.asList(restrictedClass, restrictedPackage);

        AddOnClassnames addOnClassnames = new AddOnClassnames(Collections.emptyList(), restricted);

        assertThat(addOnClassnames.isAllowed(restrictedClass), is(equalTo(false)));
        assertThat(addOnClassnames.isAllowed(restrictedClass + "$1"), is(equalTo(false)));
        assertThat(addOnClassnames.isAllowed(restrictedPackage + "ClassX"), is(equalTo(false)));
        assertThat(addOnClassnames.isAllowed(restrictedPackage + "ClassY"), is(equalTo(false)));
        assertThat(addOnClassnames.isAllowed("org.example.x.X"), is(equalTo(true)));
        assertThat(addOnClassnames.isAllowed("org.example.y.Y"), is(equalTo(true)));
    }

    @Test
    void shouldFailIfClassnameIsNull() throws Exception {

        String classname = null;

        assertThrows(
                NullPointerException.class, () -> AddOnClassnames.ALL_ALLOWED.isAllowed(classname));
    }
}
