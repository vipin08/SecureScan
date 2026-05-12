package org.zaproxy.zap.view;

import java.awt.GridBagLayout;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.ZapTextField;

@SuppressWarnings("serial")
public class DynamicFieldsPanel extends JPanel {

    private static final String[] NO_FIELDS = new String[0];

    private static final long serialVersionUID = -1129326656062554952L;

    private String[] requiredFields;

    private String[] optionalFields;

    private Map<String, ZapTextField> textFields;

    public DynamicFieldsPanel() {
        this(NO_FIELDS, NO_FIELDS);
    }

    public DynamicFieldsPanel(String[] requiredFields) {
        this(requiredFields, NO_FIELDS);
    }

    public DynamicFieldsPanel(String[] requiredFields, String[] optionalFields) {
        super(new GridBagLayout());

        setFields(requiredFields, optionalFields);
    }

    public void setFields(String[] requiredFields) {
        setFields(requiredFields, NO_FIELDS);
    }

    public void setFields(String[] requiredFields, String[] optionalFields) {
        if (requiredFields == null) {
            throw new IllegalArgumentException("Parameter requiredFields must not be null.");
        }

        if (optionalFields == null) {
            throw new IllegalArgumentException("Parameter optionalFields must not be null.");
        }

        this.requiredFields = requiredFields;
        this.optionalFields = optionalFields;

        this.textFields = new HashMap<>(requiredFields.length + optionalFields.length);

        removeAll();

        int fieldIndex = 0;
        for (String fieldName : requiredFields) {
            addRequiredField(fieldName, fieldIndex);
            fieldIndex++;
        }

        for (String fieldName : optionalFields) {
            addField(fieldName, fieldIndex);
            fieldIndex++;
        }
        add(Box.createVerticalGlue(), LayoutHelper.getGBC(0, fieldIndex, 2, 0.0d, 1.0d));

        validate();
    }

    private void addRequiredField(String fieldName, int fieldIndex) {
        addFieldImpl("* " + fieldName, fieldName, fieldIndex);
    }

    private void addField(String fieldName, int fieldIndex) {
        addFieldImpl(fieldName, fieldName, fieldIndex);
    }

    private void addFieldImpl(String labelText, String fieldName, int fieldIndex) {
        JLabel label = new JLabel(labelText + ": ");
        this.add(label, LayoutHelper.getGBC(0, fieldIndex, 1, 0.0d, 0.0d));

        ZapTextField tf = new ZapTextField();
        label.setLabelFor(tf);
        this.add(tf, LayoutHelper.getGBC(1, fieldIndex, 1, 1.0d, 0.0d));
        textFields.put(fieldName, tf);
    }

    public void clearFields() {
        this.requiredFields = NO_FIELDS;
        this.optionalFields = NO_FIELDS;

        this.textFields = Collections.emptyMap();

        removeAll();
        validate();
    }

    public Map<String, String> getFieldValues() {
        Map<String, String> values = new HashMap<>(requiredFields.length + optionalFields.length);
        for (Entry<String, ZapTextField> f : textFields.entrySet())
            values.put(f.getKey(), f.getValue().getText());
        return values;
    }

    public void bindFieldValues(Map<String, String> fieldValues) {
        for (Entry<String, ZapTextField> f : textFields.entrySet()) {
            ZapTextField field = f.getValue();
            field.setText(fieldValues.get(f.getKey()));
            field.discardAllEdits();
        }
    }

    public void validateFields() throws IllegalStateException {
        for (String rf : requiredFields)
            if (textFields.get(rf).getText().trim().isEmpty()) {
                textFields.get(rf).requestFocusInWindow();
                throw new IllegalStateException(
                        Constant.messages.getString(
                                "authentication.method.script.dialog.error.text.required", rf));
            }
    }
}
