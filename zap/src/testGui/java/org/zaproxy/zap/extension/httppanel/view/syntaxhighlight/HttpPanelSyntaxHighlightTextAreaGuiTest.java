package org.zaproxy.zap.extension.httppanel.view.syntaxhighlight;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.parosproxy.paros.Constant;
import org.zaproxy.testutils.AbstractGuiTest;
import org.zaproxy.zap.extension.httppanel.view.syntaxhighlight.menus.SyntaxMenu;
import org.zaproxy.zap.extension.search.SearchMatch;
import org.zaproxy.zap.utils.FontUtils;
import org.zaproxy.zap.utils.FontUtils.FontType;
import org.zaproxy.zap.utils.I18N;

class HttpPanelSyntaxHighlightTextAreaGuiTest extends AbstractGuiTest {

    @BeforeAll
    static void setup() {
        Constant.messages = mock(I18N.class);
        FontUtils.setDefaultFont(FontType.general, "", 12);
        FontUtils.setDefaultFont(FontType.workPanels, "", 12);
        HttpPanelSyntaxHighlightTextArea.setSyntaxMenu(mock(SyntaxMenu.class));
    }

    @Test
    void shouldUndoProgrammaticSetTextAsSingleEdit() {
        executeInEdt(
                () -> {

                    var textArea = new TestHttpPanelSyntaxHighlightTextArea();
                    textArea.setText("old");
                    textArea.setText("new");

                    textArea.undoLastAction();

                    assertThat(textArea.getText(), is(equalTo("old")));
                });
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "same")
    void shouldNotCreateUndoEntryWhenSetTextDoesNotChangeText(String text) {
        executeInEdt(
                () -> {

                    var textArea = new TestHttpPanelSyntaxHighlightTextArea();
                    textArea.setText(text);
                    textArea.setText(text);

                    textArea.undoLastAction();

                    assertThat(textArea.getText(), is(equalTo("")));
                    assertThat(textArea.canUndo(), is(equalTo(false)));
                });
    }

    @SuppressWarnings("serial")
    private static class TestHttpPanelSyntaxHighlightTextArea
            extends HttpPanelSyntaxHighlightTextArea {
        @Override
        public void search(Pattern p, List<SearchMatch> matches) {}

        @Override
        public void highlight(SearchMatch sm) {}

        @Override
        protected synchronized CustomTokenMakerFactory getTokenMakerFactory() {
            return new CustomTokenMakerFactory();
        }
    }
}
