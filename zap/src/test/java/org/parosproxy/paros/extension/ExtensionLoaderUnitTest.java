package org.parosproxy.paros.extension;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.parosproxy.paros.control.Control;
import org.parosproxy.paros.model.Model;
import org.parosproxy.paros.view.View;

class ExtensionLoaderUnitTest {

    private Model model;
    private ExtensionLoader extensionLoader;

    @BeforeEach
    void setUp() {
        model = mock(Model.class);
        extensionLoader = new ExtensionLoader(model, null);

        Control.initSingletonForTesting(model, extensionLoader);
    }

    @Test
    void shouldNotSetViewToExtensionAdaptorWhenStartLifeCycleWithoutView() throws Exception {

        ExtensionAdaptor extension = mock(ExtensionAdaptor.class);
        extensionLoader.addExtension(extension);

        extensionLoader.startLifeCycle();

        verify(extension, times(0)).setView(any());
    }

    @Test
    void shouldSetViewToExtensionAdaptorWhenStartLifeCycleWithView() throws Exception {

        View view = mock(View.class);
        extensionLoader = new ExtensionLoader(model, view);
        ExtensionAdaptor extension = mock(ExtensionAdaptor.class);
        extensionLoader.addExtension(extension);

        extensionLoader.startLifeCycle();

        verify(extension).setView(view);
    }

    @Test
    void shouldNotInitViewWhenStartingExtensionWithoutView() throws Exception {

        Extension extension = mock(Extension.class);

        extensionLoader.startLifeCycle(extension);

        verify(extension, times(0)).initView(any());
    }

    @Test
    void shouldSetViewToExtensionAdaptorWhenStartingExtensionWithView() throws Exception {

        View view = mock(View.class);
        extensionLoader = new ExtensionLoader(model, view);
        ExtensionAdaptor extension = mock(ExtensionAdaptor.class);

        extensionLoader.startLifeCycle(extension);

        verify(extension).setView(view);
    }

    @Test
    void shouldInitViewWhenStartingExtensionWithView() throws Exception {

        View view = mock(View.class);
        extensionLoader = new ExtensionLoader(model, view);
        Extension extension = mock(Extension.class);

        extensionLoader.startLifeCycle(extension);

        verify(extension).initView(view);
    }

    @Test
    void shouldStopExtensionWhenRemoved() {

        Extension extension = mock(Extension.class);
        extensionLoader.addExtension(extension);

        extensionLoader.removeExtension(extension);

        verify(extension).stop();
    }

    @Test
    void shouldDestroyExtensionWhenRemoved() {

        Extension extension = mock(Extension.class);
        extensionLoader.addExtension(extension);

        extensionLoader.removeExtension(extension);

        verify(extension).destroy();
    }

    @Test
    void shouldStopBeforeDestroyExtensionWhenRemoved() {

        Extension extension = mock(Extension.class);
        extensionLoader.addExtension(extension);
        InOrder inOrder = inOrder(extension);

        extensionLoader.removeExtension(extension);

        inOrder.verify(extension).stop();
        inOrder.verify(extension).destroy();
    }

    @Test
    void shouldGetUnsavedResourcesFromExtensions() {

        Extension extensionA = mock(Extension.class);
        given(extensionA.getUnsavedResources()).willReturn(Arrays.asList("Resource A"));
        extensionLoader.addExtension(extensionA);
        Extension extensionB = mock(Extension.class);
        given(extensionB.getUnsavedResources()).willReturn(null);
        extensionLoader.addExtension(extensionB);
        Extension extensionC = mock(Extension.class);
        given(extensionC.getUnsavedResources()).willReturn(Arrays.asList("Resource C"));
        extensionLoader.addExtension(extensionC);

        List<String> resources = extensionLoader.getUnsavedResources();

        assertThat(resources, contains("Resource A", "Resource C"));
    }

    @Test
    void shouldGetUnsavedResourcesFromExtensionsWhileHandlingErrors() {

        Extension extensionA = mock(Extension.class);
        given(extensionA.getUnsavedResources()).willAnswer(this::throwThrowable);
        extensionLoader.addExtension(extensionA);
        Extension extensionB = mock(Extension.class);
        given(extensionB.getUnsavedResources()).willReturn(null);
        extensionLoader.addExtension(extensionB);
        Extension extensionC = mock(Extension.class);
        given(extensionC.getUnsavedResources()).willReturn(Arrays.asList("Resource C"));
        extensionLoader.addExtension(extensionC);

        List<String> resources = extensionLoader.getUnsavedResources();

        assertThat(resources, contains("Resource C"));
    }

    @Test
    void shouldGetActiveActionsFromExtensions() {

        Extension extensionA = mock(Extension.class);
        given(extensionA.getActiveActions()).willReturn(Arrays.asList("Action A"));
        extensionLoader.addExtension(extensionA);
        Extension extensionB = mock(Extension.class);
        given(extensionB.getActiveActions()).willReturn(null);
        extensionLoader.addExtension(extensionB);
        Extension extensionC = mock(Extension.class);
        given(extensionC.getActiveActions()).willReturn(Arrays.asList("Action C"));
        extensionLoader.addExtension(extensionC);

        List<String> resources = extensionLoader.getActiveActions();

        assertThat(resources, contains("Action A", "Action C"));
    }

    @Test
    void shouldGetActiveActionsFromExtensionsWhileHandlingErrors() {

        Extension extensionA = mock(Extension.class);
        given(extensionA.getActiveActions()).willAnswer(this::throwThrowable);
        extensionLoader.addExtension(extensionA);
        Extension extensionB = mock(Extension.class);
        given(extensionB.getActiveActions()).willReturn(null);
        extensionLoader.addExtension(extensionB);
        Extension extensionC = mock(Extension.class);
        given(extensionC.getActiveActions()).willReturn(Arrays.asList("Action C"));
        extensionLoader.addExtension(extensionC);

        List<String> actions = extensionLoader.getActiveActions();

        assertThat(actions, contains("Action C"));
    }

    private <T> T throwThrowable(T arg) throws Throwable {
        throw new Throwable();
    }
}
