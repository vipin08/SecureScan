package org.zaproxy.zap.view.messagelocation;

import java.awt.Color;
import java.util.Random;
import org.zaproxy.zap.extension.httppanel.Message;
import org.zaproxy.zap.model.MessageLocation;

public class TextMessageLocationHighlightsManager implements MessageLocationHighlightsManager {

    private Random random = new Random();

    @Override
    public void init(Message message) {}

    @Override
    public TextMessageLocationHighlight getHighlight(MessageLocation messageLocation) {
        return new TextMessageLocationHighlight(
                Color.getHSBColor(
                                random.nextFloat(),
                                Math.max(random.nextFloat(), 0.50f),
                                Math.max(random.nextFloat(), 0.65f))
                        .brighter());
    }
}
