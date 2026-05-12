package org.zaproxy.zap.extension.httppanel.view.util;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import javax.swing.JTextArea;
import org.junit.jupiter.api.Test;

class HttpTextViewUtilsUnitTest {

    private static final String HEADER =
            "GET /path HTTP/1.1\r\nHost: example.com\r\nX-SomeHeader: x-some-value\r\n\r\n";
    private static final int HEADER_LENGTH = HEADER.length();
    private static final JTextArea VIEW = new JTextArea(HEADER.replace("\r\n", "\n"));
    private static final int VIEW_LENGTH = VIEW.getDocument().getLength();

    private static final String BODY = "a=b&c=d\r\nXYZ";
    private static final JTextArea VIEW_WITH_BODY = new JTextArea(VIEW.getText() + BODY);
    private static final int VIEW_WITH_BODY_LENGTH = VIEW_WITH_BODY.getDocument().getLength();

    @Test
    void shouldNotAllowUndefinedHeaderWhenGettingHeaderToViewPosition() {

        String undefinedHeader = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getHeaderToViewPosition(VIEW, undefinedHeader, 0, 0));
    }

    @Test
    void shouldNotAllowUndefinedViewWhenGettingHeaderToViewPosition() {

        JTextArea undefinedView = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getHeaderToViewPosition(undefinedView, HEADER, 0, 0));
    }

    @Test
    void shouldNotAllowNegativeStartWhenGettingHeaderToViewPosition() {

        int start = -1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, start, 0));
    }

    @Test
    void shouldReturnInvalidPositionIfStartGreaterThanLengthWhenGettingHeaderToViewPosition() {

        int pos[] =
                HttpTextViewUtils.getHeaderToViewPosition(
                        VIEW, HEADER, HEADER_LENGTH + 1, HEADER_LENGTH + 2);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowNegativeEndWhenGettingHeaderToViewPosition() {

        int end = -1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, 0, end));
    }

    @Test
    void shouldReturnInvalidPositionIfEndGreaterThanLengthWhenGettingHeaderToViewPosition() {

        int[] pos = HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, 0, HEADER_LENGTH + 1);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowStartGreaterThanEndWhenGettingHeaderToViewPosition() {

        int start = 2;
        int end = 1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, start, end));
    }

    @Test
    void shouldNotOffsetPositionsIfOnFirstHeaderLineWhenGettingHeaderToViewPosition()
            throws Exception {

        int start = 10;
        int end = 18;

        int[] pos = HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(10)));
        assertThat(pos[1], is(equalTo(18)));
        assertThat(VIEW.getText(pos[0], pos[1] - pos[0]), is(equalTo("HTTP/1.1")));
    }

    @Test
    void shouldOffsetPositionNotOnFirstLineWhenGettingHeaderToViewPosition() throws Exception {

        int start = 4;
        int end = 65;

        int[] pos = HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(4)));
        assertThat(pos[1], is(equalTo(63)));
        assertThat(
                VIEW.getText(pos[0], pos[1] - pos[0]),
                is(equalTo("/path HTTP/1.1\nHost: example.com\nX-SomeHeader: x-some-value")));
    }

    @Test
    void shouldOffsetPositionsPerEachLineHeaderWhenGettingHeaderToViewPosition() throws Exception {

        int start = 20;
        int end = 52;

        int[] pos = HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(19)));
        assertThat(pos[1], is(equalTo(50)));
        assertThat(
                VIEW.getText(pos[0], pos[1] - pos[0]),
                is(equalTo("Host: example.com\nX-SomeHeader:")));
    }

    @Test
    void shouldOffsetLastLineHeaderWhenGettingHeaderToViewPosition() throws Exception {

        int start = 0;
        int end = HEADER_LENGTH;

        int[] pos = HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(0)));
        assertThat(pos[1], is(equalTo(VIEW_LENGTH)));
        assertThat(
                VIEW.getText(pos[0], pos[1]),
                is(
                        equalTo(
                                "GET /path HTTP/1.1\nHost: example.com\nX-SomeHeader: x-some-value\n\n")));
    }

    @Test
    void shouldOffsetTillLastLineHeaderWhenGettingHeaderToViewPosition() {

        int start = HEADER_LENGTH;
        int end = HEADER_LENGTH;

        int[] pos = HttpTextViewUtils.getHeaderToViewPosition(VIEW, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(VIEW_LENGTH)));
        assertThat(pos[1], is(equalTo(VIEW_LENGTH)));
    }

    @Test
    void
            shouldReturnInvalidPositionIfOffsetStartIsGreaterThanViewLengthWhenGettingHeaderToViewPosition() {

        JTextArea view = new JTextArea("ABC");
        int start = 5;
        int end = 6;

        int[] pos = HttpTextViewUtils.getHeaderToViewPosition(view, HEADER, start, end);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void
            shouldReturnInvalidPositionIfOffsetEndIsGreaterThanViewLengthWhenGettingHeaderToViewPosition() {

        JTextArea view = new JTextArea("ABC");
        int start = 2;
        int end = 6;

        int[] pos = HttpTextViewUtils.getHeaderToViewPosition(view, HEADER, start, end);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowUndefinedViewWhenGettingViewToHeaderPosition() {

        JTextArea undefinedView = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getViewToHeaderPosition(undefinedView, 0, 0));
    }

    @Test
    void shouldNotAllowNegativeStartWhenGettingViewToHeaderPosition() {

        int start = -1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getViewToHeaderPosition(VIEW, start, 0));
    }

    @Test
    void shouldReturnInvalidPositionIfStartGreaterThanLengthWhenGettingViewToHeaderPosition() {

        int[] pos =
                HttpTextViewUtils.getViewToHeaderPosition(VIEW, VIEW_LENGTH + 1, VIEW_LENGTH + 2);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowNegativeEndWhenGettingViewToHeaderPosition() {

        int end = -1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getViewToHeaderPosition(VIEW, 0, end));
    }

    @Test
    void shouldReturnInvalidPositionIfEndGreaterThanLengthWhenGettingViewToHeaderPosition() {

        int[] pos = HttpTextViewUtils.getViewToHeaderPosition(VIEW, 0, VIEW_LENGTH + 1);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowStartGreaterThanEndWhenGettingViewToHeaderPosition() {

        int start = 2;
        int end = 1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getViewToHeaderPosition(VIEW, start, end));
    }

    @Test
    void shouldNotOffsetPositionsIfOnFirstHeaderLineWhenGettingViewToHeaderPosition() {

        int start = 10;
        int end = 18;

        int[] pos = HttpTextViewUtils.getViewToHeaderPosition(VIEW, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(10)));
        assertThat(pos[1], is(equalTo(18)));
        assertThat(HEADER.substring(pos[0], pos[1]), is(equalTo("HTTP/1.1")));
    }

    @Test
    void shouldOffsetPositionNotOnFirstLineWhenGettingViewToHeaderPosition() {

        int start = 4;
        int end = 63;

        int[] pos = HttpTextViewUtils.getViewToHeaderPosition(VIEW, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(4)));
        assertThat(pos[1], is(equalTo(65)));
        assertThat(
                HEADER.substring(pos[0], pos[1]),
                is(equalTo("/path HTTP/1.1\r\nHost: example.com\r\nX-SomeHeader: x-some-value")));
    }

    @Test
    void shouldOffsetPositionsPerEachLineHeaderHeaderWhenGettingViewToHeaderPosition() {

        int start = 19;
        int end = 50;

        int[] pos = HttpTextViewUtils.getViewToHeaderPosition(VIEW, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(20)));
        assertThat(pos[1], is(equalTo(52)));
        assertThat(
                HEADER.substring(pos[0], pos[1]),
                is(equalTo("Host: example.com\r\nX-SomeHeader:")));
    }

    @Test
    void shouldOffsetLastLineHeaderWhenGettingViewToHeaderPosition() {

        int start = 0;
        int end = VIEW_LENGTH;

        int[] pos = HttpTextViewUtils.getViewToHeaderPosition(VIEW, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(0)));
        assertThat(pos[1], is(equalTo(HEADER_LENGTH)));
        assertThat(
                HEADER.substring(pos[0], pos[1]),
                is(
                        equalTo(
                                "GET /path HTTP/1.1\r\nHost: example.com\r\nX-SomeHeader: x-some-value\r\n\r\n")));
    }

    @Test
    void shouldOffsetTillLastLineHeaderWhenGettingViewToHeaderPosition() {

        int start = VIEW_LENGTH;
        int end = VIEW_LENGTH;

        int[] pos = HttpTextViewUtils.getViewToHeaderPosition(VIEW, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(HEADER_LENGTH)));
        assertThat(pos[1], is(equalTo(HEADER_LENGTH)));
    }

    @Test
    void shouldNotAllowUndefinedHeaderWhenGettingBodyToViewPosition() {

        String undefinedHeader = null;

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        HttpTextViewUtils.getBodyToViewPosition(
                                VIEW_WITH_BODY, undefinedHeader, 0, 0));
    }

    @Test
    void shouldNotAllowUndefinedViewWhenGettingBodyToViewPosition() {

        JTextArea undefinedView = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getBodyToViewPosition(undefinedView, HEADER, 0, 0));
    }

    @Test
    void shouldNotAllowNegativeStartWhenGettingBodyToViewPosition() {

        int start = -1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getBodyToViewPosition(VIEW_WITH_BODY, HEADER, start, 0));
    }

    @Test
    void shouldReturnInvalidPositionIfStartGreaterThanLengthWhenGettingBodyToViewPosition() {

        int[] pos =
                HttpTextViewUtils.getBodyToViewPosition(
                        VIEW_WITH_BODY,
                        HEADER,
                        VIEW_WITH_BODY_LENGTH + 1,
                        VIEW_WITH_BODY_LENGTH + 2);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowNegativeEndWhenGettingBodyToViewPosition() {

        int end = -1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getBodyToViewPosition(VIEW_WITH_BODY, HEADER, 0, end));
    }

    @Test
    void shouldReturnInvalidPositionIfEndGreaterThanLengthWhenGettingBodyToViewPosition() {

        int[] pos =
                HttpTextViewUtils.getBodyToViewPosition(
                        VIEW_WITH_BODY, HEADER, 0, VIEW_WITH_BODY_LENGTH + 1);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowStartGreaterThanEndWhenGettingBodyToViewPosition() {

        int start = 2;
        int end = 1;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getBodyToViewPosition(VIEW_WITH_BODY, HEADER, start, end));
    }

    @Test
    void shouldOffsetPositionsPerEachLineHeaderWhenGettingBodyToViewPosition() throws Exception {

        int start = 0;
        int end = 12;

        int[] pos = HttpTextViewUtils.getBodyToViewPosition(VIEW_WITH_BODY, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(65)));
        assertThat(pos[1], is(equalTo(77)));
        assertThat(VIEW_WITH_BODY.getText(pos[0], pos[1] - pos[0]), is(equalTo(BODY)));
    }

    @Test
    void shouldReturnInvalidPositionIfViewHasNoHBodyLengthWhenGettingBodyToViewPosition() {

        JTextArea view = new JTextArea("AB");
        int start = 0;
        int end = 0;

        int[] pos = HttpTextViewUtils.getBodyToViewPosition(view, HEADER, start, end);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void
            shouldReturnInvalidPositionIfOffsetStartIsGreaterThanViewLengthWhenGettingBodyToViewPosition() {

        int start = 1;
        int end = 2;

        int[] pos = HttpTextViewUtils.getBodyToViewPosition(VIEW, HEADER, start, end);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void
            shouldReturnInvalidPositionIfOffsetEndIsGreaterThanViewLengthWhenGettingBodyToViewPosition() {

        int start = 0;
        int end = 1;

        int[] pos = HttpTextViewUtils.getBodyToViewPosition(VIEW, HEADER, start, end);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowUndefinedHeaderWhenGettingViewToHeaderBodyPosition() {

        String undefinedHeader = null;

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        HttpTextViewUtils.getViewToHeaderBodyPosition(
                                VIEW_WITH_BODY, undefinedHeader, 0, 0));
    }

    @Test
    void shouldNotAllowUndefinedViewWhenGettingViewToHeaderBodyPosition() {

        JTextArea undefinedView = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> HttpTextViewUtils.getViewToHeaderBodyPosition(undefinedView, HEADER, 0, 0));
    }

    @Test
    void shouldNotAllowNegativeStartWhenGettingViewToHeaderBodyPosition() {

        int start = -1;

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        HttpTextViewUtils.getViewToHeaderBodyPosition(
                                VIEW_WITH_BODY, HEADER, start, 0));
    }

    @Test
    void shouldReturnInvalidPositionIfStartGreaterThanLengthWhenGettingViewToHeaderBodyPosition() {

        int[] pos =
                HttpTextViewUtils.getViewToHeaderBodyPosition(
                        VIEW_WITH_BODY,
                        HEADER,
                        VIEW_WITH_BODY_LENGTH + 1,
                        VIEW_WITH_BODY_LENGTH + 2);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowNegativeEndWhenGettingViewToHeaderBodyPosition() {

        int end = -1;

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        HttpTextViewUtils.getViewToHeaderBodyPosition(
                                VIEW_WITH_BODY, HEADER, 0, end));
    }

    @Test
    void shouldReturnInvalidPositionIfEndGreaterThanLengthWhenGettingViewToHeaderBodyPosition() {

        int[] pos =
                HttpTextViewUtils.getViewToHeaderBodyPosition(
                        VIEW_WITH_BODY, HEADER, 0, VIEW_WITH_BODY_LENGTH + 1);

        assertThat(pos, is(equalTo(HttpTextViewUtils.INVALID_POSITION)));
    }

    @Test
    void shouldNotAllowStartGreaterThanEndWhenGettingViewToHeaderBodyPosition() {

        int start = 2;
        int end = 1;

        assertThrows(
                IllegalArgumentException.class,
                () ->
                        HttpTextViewUtils.getViewToHeaderBodyPosition(
                                VIEW_WITH_BODY, HEADER, start, end));
    }

    @Test
    void shouldNotOffsetPositionsIfOnFirstHeaderLineWhenGettingViewToHeaderBodyPosition() {

        int start = 10;
        int end = 18;

        int[] pos =
                HttpTextViewUtils.getViewToHeaderBodyPosition(VIEW_WITH_BODY, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(10)));
        assertThat(pos[1], is(equalTo(18)));
        assertThat(HEADER.substring(pos[0], pos[1]), is(equalTo("HTTP/1.1")));
    }

    @Test
    void shouldOffsetPositionNotOnFirstLineWhenGettingViewToHeaderBodyPosition() {

        int start = 4;
        int end = 63;

        int[] pos =
                HttpTextViewUtils.getViewToHeaderBodyPosition(VIEW_WITH_BODY, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(4)));
        assertThat(pos[1], is(equalTo(65)));
        assertThat(
                HEADER.substring(pos[0], pos[1]),
                is(equalTo("/path HTTP/1.1\r\nHost: example.com\r\nX-SomeHeader: x-some-value")));
    }

    @Test
    void shouldOffsetPositionsPerEachLineHeaderHeaderWhenGettingViewToHeaderBodyPosition() {

        int start = 19;
        int end = 50;

        int[] pos =
                HttpTextViewUtils.getViewToHeaderBodyPosition(VIEW_WITH_BODY, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(20)));
        assertThat(pos[1], is(equalTo(52)));
        assertThat(
                HEADER.substring(pos[0], pos[1]),
                is(equalTo("Host: example.com\r\nX-SomeHeader:")));
    }

    @Test
    void shouldOffsetLastLineHeaderWhenGettingViewToHeaderBodyPosition() {

        int start = 0;
        int end = VIEW_LENGTH;

        int[] pos =
                HttpTextViewUtils.getViewToHeaderBodyPosition(VIEW_WITH_BODY, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(0)));
        assertThat(pos[1], is(equalTo(HEADER_LENGTH)));
        assertThat(
                HEADER.substring(pos[0], pos[1]),
                is(
                        equalTo(
                                "GET /path HTTP/1.1\r\nHost: example.com\r\nX-SomeHeader: x-some-value\r\n\r\n")));
    }

    @Test
    void shouldTruncateEndOffsetIfGreaterThanLastLineHeaderWhenGettingViewToHeaderBodyPosition() {

        int start = 0;
        int end = VIEW_WITH_BODY_LENGTH;

        int[] pos =
                HttpTextViewUtils.getViewToHeaderBodyPosition(VIEW_WITH_BODY, HEADER, start, end);

        assertThat(pos.length, is(equalTo(2)));
        assertThat(pos[0], is(equalTo(0)));
        assertThat(pos[1], is(equalTo(HEADER_LENGTH)));
        assertThat(
                HEADER.substring(pos[0], pos[1]),
                is(
                        equalTo(
                                "GET /path HTTP/1.1\r\nHost: example.com\r\nX-SomeHeader: x-some-value\r\n\r\n")));
    }

    @Test
    void shouldOffsetToBodyAfterLastLineHeaderWhenGettingViewToHeaderBodyPosition() {

        int start = VIEW_LENGTH;
        int end = VIEW_WITH_BODY_LENGTH;

        int[] pos =
                HttpTextViewUtils.getViewToHeaderBodyPosition(VIEW_WITH_BODY, HEADER, start, end);

        assertThat(pos.length, is(equalTo(3)));
        assertThat(pos[0], is(equalTo(0)));
        assertThat(pos[1], is(equalTo(BODY.length())));
    }
}
