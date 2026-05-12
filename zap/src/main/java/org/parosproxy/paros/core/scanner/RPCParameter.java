package org.parosproxy.paros.core.scanner;

public class RPCParameter implements Comparable<RPCParameter> {
    private String name;
    private String value;
    private int beginOffset;
    private int endOffset;
    private boolean toQuote;

    public RPCParameter() {}

    public RPCParameter(
            String name, String value, int beginOffset, int endOffset, boolean toQuote) {
        super();
        this.name = name;
        this.value = value;
        this.beginOffset = beginOffset;
        this.endOffset = endOffset;
        this.toQuote = toQuote;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getBeginOffset() {
        return beginOffset;
    }

    public void setBeginOffset(int beginOffset) {
        this.beginOffset = beginOffset;
    }

    public int getEndOffset() {
        return endOffset;
    }

    public void setEndOffset(int endOffset) {
        this.endOffset = endOffset;
    }

    public boolean isToQuote() {
        return toQuote;
    }

    public void setToQuote(boolean toQuote) {
        this.toQuote = toQuote;
    }

    @Override
    public int compareTo(RPCParameter t) {
        return this.beginOffset - t.beginOffset;
    }
}
