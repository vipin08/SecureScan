package org.parosproxy.paros.extension;

import java.awt.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.parosproxy.paros.view.AbstractParamPanel;
import org.zaproxy.zap.extension.httppanel.DisplayedMessageChangedListener;
import org.zaproxy.zap.view.ContextPanelFactory;

public class ExtensionHookView {

    private List<AbstractPanel> workPanelList;

    private List<AbstractPanel> statusPanelList;

    private List<AbstractPanel> selectPanelList;

    private List<AbstractParamPanelEntry> sessionPanelList;

    private List<AbstractParamPanelEntry> optionPanelList;

    private List<ContextPanelFactory> contextPanelFactories;

    private List<Component> mainToolBarComponents;

    private List<DisplayedMessageChangedListener> requestPanelDisplayedMessageChangedListener;

    private List<DisplayedMessageChangedListener> responsePanelDisplayedMessageChangedListener;

    public ExtensionHookView() {}

    public void addWorkPanel(AbstractPanel panel) {
        if (workPanelList == null) {
            workPanelList = createList();
        }
        workPanelList.add(panel);
    }

    public void addSelectPanel(AbstractPanel panel) {
        if (selectPanelList == null) {
            selectPanelList = createList();
        }
        selectPanelList.add(panel);
    }

    public void addStatusPanel(AbstractPanel panel) {
        if (statusPanelList == null) {
            statusPanelList = createList();
        }
        statusPanelList.add(panel);
    }

    public void addSessionPanel(AbstractParamPanel panel) {
        addSessionPanel(List.of(), panel);
    }

    public void addSessionPanel(List<String> parents, AbstractParamPanel panel) {
        Objects.requireNonNull(parents);
        if (sessionPanelList == null) {
            sessionPanelList = createList();
        }
        sessionPanelList.add(new AbstractParamPanelEntry(parents, panel));
    }

    public void addOptionPanel(AbstractParamPanel panel) {
        addOptionPanel(List.of(), panel);
    }

    public void addOptionPanel(List<String> parents, AbstractParamPanel panel) {
        Objects.requireNonNull(parents);
        if (optionPanelList == null) {
            optionPanelList = createList();
        }
        optionPanelList.add(new AbstractParamPanelEntry(parents, panel));
    }

    List<AbstractPanel> getWorkPanel() {
        return unmodifiableList(workPanelList);
    }

    List<AbstractPanel> getSelectPanel() {
        return unmodifiableList(selectPanelList);
    }

    List<AbstractPanel> getStatusPanel() {
        return unmodifiableList(statusPanelList);
    }

    List<AbstractParamPanelEntry> getSessionPanel() {
        return unmodifiableList(sessionPanelList);
    }

    List<AbstractParamPanelEntry> getOptionsPanel() {
        return unmodifiableList(optionPanelList);
    }

    public void addContextPanelFactory(ContextPanelFactory contextPanelFactory) {
        if (contextPanelFactories == null) {
            contextPanelFactories = createList();
        }
        contextPanelFactories.add(contextPanelFactory);
    }

    List<ContextPanelFactory> getContextPanelFactories() {
        return unmodifiableList(contextPanelFactories);
    }

    public void addMainToolBarComponent(Component component) {
        if (mainToolBarComponents == null) {
            mainToolBarComponents = createList();
        }
        mainToolBarComponents.add(component);
    }

    List<Component> getMainToolBarComponents() {
        return unmodifiableList(mainToolBarComponents);
    }

    private static <T> List<T> createList() {
        return new ArrayList<>(1);
    }

    private static <T> List<T> unmodifiableList(List<T> list) {
        if (list == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(list);
    }

    public void addRequestPanelDisplayedMessageChangedListener(
            DisplayedMessageChangedListener messageChangedListener) {
        if (requestPanelDisplayedMessageChangedListener == null) {
            requestPanelDisplayedMessageChangedListener = createList();
        }
        requestPanelDisplayedMessageChangedListener.add(messageChangedListener);
    }

    List<DisplayedMessageChangedListener> getRequestPanelDisplayedMessageChangedListeners() {
        return unmodifiableList(requestPanelDisplayedMessageChangedListener);
    }

    public void addResponsePanelDisplayedMessageChangedListener(
            DisplayedMessageChangedListener messageChangedListener) {
        if (responsePanelDisplayedMessageChangedListener == null) {
            responsePanelDisplayedMessageChangedListener = createList();
        }
        responsePanelDisplayedMessageChangedListener.add(messageChangedListener);
    }

    List<DisplayedMessageChangedListener> getResponsePanelDisplayedMessageChangedListeners() {
        return unmodifiableList(responsePanelDisplayedMessageChangedListener);
    }

    static class AbstractParamPanelEntry {

        private static final String[] EMPTY_ARRAY = {};

        private final String[] parents;

        private final AbstractParamPanel panel;

        private AbstractParamPanelEntry(List<String> parents, AbstractParamPanel panel) {
            this.parents = parents.toArray(EMPTY_ARRAY);
            this.panel = panel;
        }

        String[] getParents() {
            return parents;
        }

        AbstractParamPanel getPanel() {
            return panel;
        }
    }
}
