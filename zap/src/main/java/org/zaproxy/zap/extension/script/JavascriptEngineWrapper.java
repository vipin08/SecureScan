package org.zaproxy.zap.extension.script;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.swing.ImageIcon;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.parosproxy.paros.view.View;

public class JavascriptEngineWrapper extends DefaultEngineWrapper {

    private static ImageIcon icon;

    @Deprecated
    public JavascriptEngineWrapper(ScriptEngine engine) {
        super(engine);
    }

    public JavascriptEngineWrapper(ScriptEngineFactory factory) {
        super(factory);
    }

    @Override
    public ImageIcon getIcon() {
        if (!View.isInitialised()) {
            return null;
        }

        if (icon == null) {
            createIcon();
        }
        return icon;
    }

    private static synchronized void createIcon() {
        if (icon == null) {
            icon =
                    new ImageIcon(
                            JavascriptEngineWrapper.class.getResource("/resource/icon/16/cup.png"));
        }
    }

    @Override
    public String getSyntaxStyle() {
        return SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT;
    }

    @Override
    public boolean isTextBased() {
        return true;
    }

    @Override
    public boolean isRawEngine() {
        return false;
    }
}
