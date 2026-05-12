package org.parosproxy.paros.security;

import java.util.ArrayList;
import java.util.Objects;

@Deprecated
public class CertData {

    private String commonName;
    private ArrayList<Name> subjectAlternativeNames;

    public CertData() {
        subjectAlternativeNames = new ArrayList<>();
    }

    public CertData(String commonName) {
        this();
        this.commonName = commonName;
        if (commonName != null) {
            addSubjectAlternativeName(new Name(Name.DNS, commonName));
        }
    }

    public String getCommonName() {
        return commonName;
    }

    public void addSubjectAlternativeName(Name subjectAlternativeName) {
        subjectAlternativeNames.add(subjectAlternativeName);
    }

    public boolean isSubjectAlternativeNameIsCritical() {
        return commonName == null;
    }

    public Name[] getSubjectAlternativeNames() {
        Name[] subjectAlternativeNamesArray = new Name[subjectAlternativeNames.size()];
        return subjectAlternativeNames.toArray(subjectAlternativeNamesArray);
    }

    @Override
    public int hashCode() {
        int result = commonName != null ? commonName.hashCode() : 0;
        result =
                31 * result
                        + (subjectAlternativeNames != null
                                ? subjectAlternativeNames.hashCode()
                                : 0);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CertData certData = (CertData) obj;
        return Objects.equals(commonName, certData.commonName)
                && Objects.equals(subjectAlternativeNames, certData.subjectAlternativeNames);
    }

    public static class Name {
        public static final int DNS = 2;
        public static final int IP_ADDRESS = 7;

        private int type;
        private String value;

        public Name(int type, String value) {
            this.type = type;
            this.value = value;
        }

        public int getType() {
            return type;
        }

        public String getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Name)) return false;

            Name name = (Name) o;

            if (getType() != name.getType()) return false;
            return getValue() != null
                    ? getValue().equals(name.getValue())
                    : name.getValue() == null;
        }

        @Override
        public int hashCode() {
            int result = getType();
            result = 31 * result + (getValue() != null ? getValue().hashCode() : 0);
            return result;
        }
    }
}
