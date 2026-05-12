package org.zaproxy.zap.model;

import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

public class TechSet {

    @Deprecated public static final TechSet AllTech = new TechSet(Tech.getTopLevel());

    private TreeSet<Tech> includeTech = new TreeSet<>();
    private TreeSet<Tech> excludeTech = new TreeSet<>();

    public TechSet() {}

    public TechSet(Tech... include) {
        this(include, (Tech[]) null);
    }

    public TechSet(Tech[] include, Tech[] exclude) {
        if (include != null) {
            for (Tech tech : include) {
                this.include(tech);
            }
        }
        if (exclude != null) {
            for (Tech tech : exclude) {
                this.exclude(tech);
            }
        }
    }

    public TechSet(Set<Tech> include) {
        this.includeTech.addAll(include);
    }

    public TechSet(TechSet techSet) {
        this.includeTech.addAll(techSet.includeTech);
        this.excludeTech.addAll(techSet.excludeTech);
    }

    public void include(Tech tech) {
        excludeTech.remove(tech);
        includeTech.add(tech);
    }

    public void includeAll(Tech tech) {
        Set<Tech> techs = getAll(tech);
        includeTech.addAll(techs);
        excludeTech.removeAll(techs);
    }

    public void exclude(Tech tech) {
        includeTech.remove(tech);
        excludeTech.add(tech);
    }

    public void excludeAll(Tech tech) {
        Set<Tech> techs = getAll(tech);
        excludeTech.addAll(techs);
        includeTech.removeAll(techs);
    }

    public boolean includes(Tech tech) {
        if (tech == null) {
            return false;
        }
        if (excludeTech.contains(tech)) {
            return false;
        } else if (includeTech.contains(tech)) {
            return true;
        } else {
            return this.includes(tech.getParent());
        }
    }

    public boolean includesAny(Tech... techs) {
        if (techs == null || techs.length == 0) {
            return false;
        }
        for (Tech tech : techs) {
            if (includes(tech)) {
                return true;
            }
        }
        return false;
    }

    public TreeSet<Tech> getIncludeTech() {
        TreeSet<Tech> copy = new TreeSet<>();
        copy.addAll(this.includeTech);
        return copy;
    }

    public TreeSet<Tech> getExcludeTech() {
        TreeSet<Tech> copy = new TreeSet<>();
        copy.addAll(this.excludeTech);
        return copy;
    }

    public void print() {
        System.out.println("TechSet: " + this.hashCode());
        for (Tech tech : includeTech) {
            System.out.println("\tInclude: " + tech);
        }
        for (Tech tech : excludeTech) {
            System.out.println("\tExclude: " + tech);
        }
    }

    public static TechSet getAllTech() {
        return new TechSet(Tech.getTopLevel());
    }

    @Override
    public int hashCode() {
        return Objects.hash(excludeTech, includeTech);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TechSet)) {
            return false;
        }
        TechSet other = (TechSet) obj;
        return Objects.equals(excludeTech, other.excludeTech)
                && Objects.equals(includeTech, other.includeTech);
    }

    static Set<Tech> getAll(Tech aTech) {
        Set<Tech> techs = new TreeSet<>();
        for (Tech tech : Tech.getAll()) {
            while (tech != null) {
                if (tech.is(aTech)) {
                    techs.add(tech);
                }
                tech = tech.getParent();
            }
        }
        return techs;
    }
}
