package org.zaproxy.zap.extension.callback.ui;

@Deprecated
public abstract class CustomColumn<T> {
    Class<?> columnClass;
    String name;

    public CustomColumn(Class<?> columnClass, String name) {
        this.columnClass = columnClass;
        this.name = name;
    }

    public Class<?> getColumnClass() {
        return columnClass;
    }

    public String getName() {
        return name;
    }

    public abstract Object getValue(T model);

    public Object getPrototypeValue() {
        return null;
    }
}
