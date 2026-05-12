package org.zaproxy.zap.extension.httppanel.component;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.zaproxy.testutils.AbstractGuiTest;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelView;
import org.zaproxy.zap.extension.httppanel.view.HttpPanelViewModel;

class HttpPanelComponentViewsManagerGuiTest extends AbstractGuiTest {

    private static final String VIEW_NAME = "name";
    private static final String VIEW_CAPTION = "Plain View";
    private static final String CONFIG_KEY = "configKey";

    private HttpPanelComponentViewsManager manager;

    @BeforeEach
    void createManager() {
        manager = executeInEdt(() -> new HttpPanelComponentViewsManager(CONFIG_KEY));
    }

    @Test
    void shouldThrowExceptionWhenAddingNullView() {

        HttpPanelView view = null;

        assertThrows(IllegalArgumentException.class, () -> manager.addView(view));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowExceptionWhenAddingViewWithInvalidName(String name) {

        HttpPanelView view = createHttpPanelView(name);

        assertThrows(IllegalArgumentException.class, () -> manager.addView(view));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowExceptionWhenAddingViewWithInvalidCaption(String caption) {

        HttpPanelView view = createHttpPanelView(VIEW_NAME, caption);

        assertThrows(IllegalArgumentException.class, () -> manager.addView(view));
    }

    @Test
    void shouldThrowExceptionWhenAddingViewWithoutPane() {

        JComponent pane = null;
        HttpPanelView view = createHttpPanelView(VIEW_NAME, VIEW_CAPTION, pane);

        assertThrows(IllegalArgumentException.class, () -> manager.addView(view));
    }

    @Test
    void shouldThrowExceptionWhenAddingViewWithoutModel() {

        HttpPanelViewModel model = null;
        HttpPanelView view = createHttpPanelView();
        given(view.getModel()).willReturn(model);

        assertThrows(IllegalArgumentException.class, () -> manager.addView(view));
    }

    @Test
    void shouldAddValidView() {

        HttpPanelView view = createHttpPanelView();

        assertDoesNotThrow(() -> executeInEdt(() -> manager.addView(view)));
    }

    private static HttpPanelView createHttpPanelView() {
        return createHttpPanelView(VIEW_NAME);
    }

    private static HttpPanelView createHttpPanelView(String name) {
        return createHttpPanelView(name, VIEW_CAPTION);
    }

    private static HttpPanelView createHttpPanelView(String name, String caption) {
        return createHttpPanelView(name, caption, createJPanel("ViewPanel"));
    }

    private static HttpPanelView createHttpPanelView(String name, String caption, JComponent pane) {
        HttpPanelView view = mock(HttpPanelView.class);
        given(view.getName()).willReturn(name);
        given(view.getCaptionName()).willReturn(caption);
        given(view.getPane()).willReturn(pane);
        given(view.getModel()).willReturn(mock(HttpPanelViewModel.class));
        return view;
    }

    private static JPanel createJPanel(String name) {
        return executeInEdt(
                () -> {
                    JPanel panel = new JPanel();
                    panel.setName(name);
                    panel.add(new JLabel(name));
                    return panel;
                });
    }
}
