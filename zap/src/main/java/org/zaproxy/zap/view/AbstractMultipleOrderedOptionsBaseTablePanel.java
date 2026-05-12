package org.zaproxy.zap.view;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.Orderable;

public abstract class AbstractMultipleOrderedOptionsBaseTablePanel<E extends Orderable>
        extends AbstractMultipleOptionsBaseTablePanel<E> {

    private static final long serialVersionUID = 8297404899024654579L;

    private JButton moveTopButton;
    private JButton moveUpButton;
    private JButton moveDownButton;
    private JButton moveBottomButton;

    public AbstractMultipleOrderedOptionsBaseTablePanel(
            AbstractMultipleOrderedOptionsBaseTableModel<E> model) {
        this(model, true);
    }

    protected AbstractMultipleOrderedOptionsBaseTablePanel(
            AbstractMultipleOrderedOptionsBaseTableModel<E> model, boolean allowModification) {
        super(model, allowModification);
    }

    protected void addMoveButtons() {
        addButtonSpacer();

        moveTopButton =
                new JButton(
                        Constant.messages.getString(
                                "multiple.options.panel.ordered.move.top.button.label"));
        moveTopButton.setToolTipText(
                Constant.messages.getString(
                        "multiple.options.panel.ordered.move.top.button.tooltip"));
        moveTopButton.setEnabled(false);

        moveTopButton.addActionListener(
                new ActionListener() {

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        getMultipleOptionsModel().moveTop(getSelectedRow());
                        int finalRow = getTable().convertRowIndexToView(0);
                        getTable().getSelectionModel().setSelectionInterval(finalRow, finalRow);
                    }
                });
        addButton(moveTopButton);

        moveUpButton =
                new JButton(
                        Constant.messages.getString(
                                "multiple.options.panel.ordered.move.up.button.label"));
        moveUpButton.setToolTipText(
                Constant.messages.getString(
                        "multiple.options.panel.ordered.move.up.button.tooltip"));
        moveUpButton.setEnabled(false);
        moveUpButton.addActionListener(
                new ActionListener() {

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        int row = getSelectedRow();
                        getMultipleOptionsModel().moveUp(row);
                        int finalRow = getTable().convertRowIndexToView(row - 1);
                        getTable().getSelectionModel().setSelectionInterval(finalRow, finalRow);
                    }
                });
        addButton(moveUpButton);

        moveDownButton =
                new JButton(
                        Constant.messages.getString(
                                "multiple.options.panel.ordered.move.down.button.label"));
        moveDownButton.setToolTipText(
                Constant.messages.getString(
                        "multiple.options.panel.ordered.move.down.button.tooltip"));
        moveDownButton.setEnabled(false);
        moveDownButton.addActionListener(
                new ActionListener() {

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        int row = getSelectedRow();
                        getMultipleOptionsModel().moveDown(row);
                        int finalRow = getTable().convertRowIndexToView(row + 1);
                        getTable().getSelectionModel().setSelectionInterval(finalRow, finalRow);
                    }
                });
        addButton(moveDownButton);

        moveBottomButton =
                new JButton(
                        Constant.messages.getString(
                                "multiple.options.panel.ordered.move.bottom.button.label"));
        moveBottomButton.setToolTipText(
                Constant.messages.getString(
                        "multiple.options.panel.ordered.move.bottom.button.tooltip"));
        moveBottomButton.setEnabled(false);
        moveBottomButton.addActionListener(
                new ActionListener() {

                    @Override
                    public void actionPerformed(ActionEvent e) {
                        getMultipleOptionsModel().moveBottom(getSelectedRow());
                        int finalRow =
                                getTable().convertRowIndexToView(getModel().getRowCount() - 1);
                        getTable().getSelectionModel().setSelectionInterval(finalRow, finalRow);
                    }
                });
        addButton(moveBottomButton);

        addButtonSpacer();
    }

    @Override
    protected AbstractMultipleOrderedOptionsBaseTableModel<E> getMultipleOptionsModel() {
        return (AbstractMultipleOrderedOptionsBaseTableModel<E>) super.getMultipleOptionsModel();
    }

    @Override
    public void setComponentEnabled(boolean enabled) {
        super.setComponentEnabled(enabled);

        boolean enable = enabled && getTable().getSelectionModel().getMinSelectionIndex() >= 0;
        if (enable) {
            updateMoveButtons();
        } else {
            disableMoveButtons();
        }
    }

    @Override
    protected void selectionChanged(boolean entrySelected) {
        super.selectionChanged(entrySelected);

        if (!entrySelected) {
            disableMoveButtons();
        }

        updateMoveButtons();
    }

    protected void updateMoveButtons() {
        int selectedRow = getSelectedRow();
        if (selectedRow == -1 || getModel().getRowCount() == 1) {
            disableMoveButtons();
            return;
        }

        int positionSelected = getMultipleOptionsModel().getElement(selectedRow).getOrder();
        if (positionSelected == 1) {
            moveTopButton.setEnabled(false);
            moveUpButton.setEnabled(false);
            moveDownButton.setEnabled(true);
            moveBottomButton.setEnabled(true);
        } else if (positionSelected == getModel().getRowCount()) {
            moveTopButton.setEnabled(true);
            moveUpButton.setEnabled(true);
            moveDownButton.setEnabled(false);
            moveBottomButton.setEnabled(false);
        } else {
            moveTopButton.setEnabled(true);
            moveUpButton.setEnabled(true);
            moveDownButton.setEnabled(true);
            moveBottomButton.setEnabled(true);
        }
    }

    protected void disableMoveButtons() {
        moveTopButton.setEnabled(false);
        moveUpButton.setEnabled(false);
        moveDownButton.setEnabled(false);
        moveBottomButton.setEnabled(false);
    }
}
