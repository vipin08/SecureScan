package org.zaproxy.zap.control;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.extension.Extension;
import org.parosproxy.paros.extension.ExtensionAdaptor;

class ExtensionFactoryUnitTest {

    @Test
    void shouldLoadExtensionWithoutDependencies() {

        Extension extension = new Extension1();
        Map<Class<? extends Extension>, Extension> availableExtensions = Collections.emptyMap();

        boolean canLoad = ExtensionFactory.canBeLoaded(availableExtensions, extension);

        assertThat(canLoad, is(equalTo(true)));
    }

    @Test
    void shouldLoadExtensionWithDependencies() {

        Extension ext1 = new Extension1();
        Extension ext2 = new Extension2();
        Extension ext3 = new Extension3(ext1, ext2);
        Map<Class<? extends Extension>, Extension> availableExtensions = createMap(ext1, ext2);

        boolean canLoad = ExtensionFactory.canBeLoaded(availableExtensions, ext3);

        assertThat(canLoad, is(equalTo(true)));
    }

    @Test
    void shouldLoadExtensionWithCommonDependencies() {

        Extension ext1 = new Extension1();
        Extension ext2 = new Extension2(ext1);
        Extension ext3 = new Extension3(ext1, ext2);
        Map<Class<? extends Extension>, Extension> availableExtensions = createMap(ext1, ext2);

        boolean canLoad = ExtensionFactory.canBeLoaded(availableExtensions, ext3);

        assertThat(canLoad, is(equalTo(true)));
    }

    @Test
    void shouldNotLoadExtensionWithDirectCyclicDependencies() {

        ExtensionImpl ext1 = new Extension1();
        Extension ext2 = new Extension2(ext1);
        ext1.addDependency(ext2.getClass());
        Map<Class<? extends Extension>, Extension> availableExtensions = createMap(ext1, ext2);

        boolean canLoad = ExtensionFactory.canBeLoaded(availableExtensions, ext2);

        assertThat(canLoad, is(equalTo(false)));
    }

    @Test
    void shouldNotLoadExtensionWithIndirectCyclicDependencies() {

        ExtensionImpl ext1 = new Extension1();
        Extension ext2 = new Extension2(ext1);
        Extension ext3 = new Extension2(ext2);
        ext1.addDependency(ext3.getClass());
        Map<Class<? extends Extension>, Extension> availableExtensions =
                createMap(ext1, ext2, ext3);

        boolean canLoad = ExtensionFactory.canBeLoaded(availableExtensions, ext1);

        assertThat(canLoad, is(equalTo(false)));
    }

    @Test
    void shouldNotLoadExtensionWithMissingDependencies() {

        Extension ext1 = new Extension1();
        Extension ext2 = new Extension2(ext1);
        Map<Class<? extends Extension>, Extension> availableExtensions = Collections.emptyMap();

        boolean canLoad = ExtensionFactory.canBeLoaded(availableExtensions, ext2);

        assertThat(canLoad, is(equalTo(false)));
    }

    private static Map<Class<? extends Extension>, Extension> createMap(Extension... extensions) {
        if (extensions == null || extensions.length == 0) {
            return Collections.emptyMap();
        }

        Map<Class<? extends Extension>, Extension> map = new HashMap<>();
        for (Extension ext : extensions) {
            map.put(ext.getClass(), ext);
        }
        return map;
    }

    private static class ExtensionImpl extends ExtensionAdaptor {

        private final List<Class<? extends Extension>> dependencies = new ArrayList<>();

        ExtensionImpl(Extension... dependencies) {
            if (dependencies != null && dependencies.length != 0) {
                for (Extension ext : dependencies) {
                    this.dependencies.add(ext.getClass());
                }
            }
        }

        void addDependency(Class<? extends Extension> dependency) {
            dependencies.add(dependency);
        }

        @Override
        public List<Class<? extends Extension>> getDependencies() {
            return dependencies;
        }

        @Override
        public String getAuthor() {
            return null;
        }
    }

    private static class Extension1 extends ExtensionImpl {

        Extension1(Extension... dependencies) {
            super(dependencies);
        }
    }

    private static class Extension2 extends ExtensionImpl {

        Extension2(Extension... dependencies) {
            super(dependencies);
        }
    }

    private static class Extension3 extends ExtensionImpl {

        Extension3(Extension... dependencies) {
            super(dependencies);
        }
    }
}
