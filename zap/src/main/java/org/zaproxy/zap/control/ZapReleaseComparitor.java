package org.zaproxy.zap.control;

import java.util.Comparator;
import org.parosproxy.paros.Constant;

public class ZapReleaseComparitor implements Comparator<ZapRelease> {

    @Override
    public int compare(ZapRelease zr1, ZapRelease zr2) {

        if (zr1 == null) {
            if (zr2 == null) {
                return 0;
            }
            return 1;
        } else if (zr2 == null) {
            return -1;
        }
        if (zr1.getVersion().equals(zr2.getVersion())) {

            return 0;
        }

        if (Constant.isDevBuild(zr1.getVersion())) {
            return 1;
        }
        if (Constant.isDevBuild(zr2.getVersion())) {
            return -1;
        }
        if (Constant.isDailyBuild(zr1.getVersion())) {
            if (Constant.isDailyBuild(zr2.getVersion())) {

                return zr1.getVersion().compareTo(zr2.getVersion());
            } else {

                return 1;
            }
        }
        if (Constant.isDailyBuild(zr2.getVersion())) {

            return -1;
        }

        String[] zr1Array = zr1.getVersion().split("\\.");
        String[] zr2Array = zr2.getVersion().split("\\.");

        for (int i = 0; i < zr1Array.length; i++) {
            if (i >= zr2Array.length) {

                return 1;
            }
            if (zr1Array[i].equals(zr2Array[i])) {

                continue;
            }
            Integer zr1Int = null;
            Integer zr2Int = null;
            try {
                zr1Int = Integer.parseInt(zr1Array[i]);
            } catch (NumberFormatException e) {

            }
            try {
                zr2Int = Integer.parseInt(zr2Array[i]);
            } catch (NumberFormatException e) {

            }
            if (zr1Int != null) {
                if (zr2Int != null) {

                    return zr1Int - zr2Int;
                } else {
                    if (zr2Array[i].equals(Constant.ALPHA_VERSION)
                            || zr2Array[i].equals(Constant.BETA_VERSION)) {

                        return 1;
                    } else {
                        throw new IllegalArgumentException("Invalid release number: " + zr2);
                    }
                }
            } else if (zr2Int != null) {

                if (zr1Array[i].equals(Constant.ALPHA_VERSION)
                        || zr1Array[i].equals(Constant.BETA_VERSION)) {

                    return -1;
                } else {
                    throw new IllegalArgumentException(
                            "Invalid release number: " + zr1.getVersion());
                }
            } else {

                if (zr1Array[i].equals(Constant.ALPHA_VERSION)) {
                    return -1;
                } else if (zr1Array[i].equals(Constant.BETA_VERSION)) {
                    return +1;
                } else {
                    throw new IllegalArgumentException(
                            "Invalid release number: " + zr1.getVersion());
                }
            }
        }

        return -1;
    }
}
