package org.zaproxy.zap.extension.autoupdate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import java.io.File;
import org.apache.commons.configuration.FileConfiguration;
import org.junit.jupiter.api.Test;
import org.parosproxy.paros.Constant;
import org.zaproxy.zap.utils.ZapXmlConfiguration;

class OptionsParamCheckForUpdatesUnitTest {

    @Test
    void shouldNotHaveConfigByDefault() {

        OptionsParamCheckForUpdates param = new OptionsParamCheckForUpdates();

        assertThat(param.getConfig(), is(equalTo(null)));
    }

    @Test
    void shouldParseEmptyConfig() {

        OptionsParamCheckForUpdates param = new OptionsParamCheckForUpdates();
        FileConfiguration config = new ZapXmlConfiguration();

        param.load(config);

        assertThat(param.isCheckOnStart(), is(true));
        assertThat(param.getDayLastChecked(), is(nullValue()));
        assertThat(param.getDayLastInstallWarned(), is(nullValue()));
        assertThat(param.getDayLastUpdateWarned(), is(nullValue()));
        assertThat(param.isDownloadNewRelease(), is(false));
        assertThat(param.isCheckAddonUpdates(), is(true));
        assertThat(param.isInstallAddonUpdates(), is(false));
        assertThat(param.isInstallScannerRules(), is(false));
        assertThat(param.isReportReleaseAddons(), is(false));
        assertThat(param.isReportBetaAddons(), is(false));
        assertThat(param.isReportAlphaAddons(), is(false));
        assertThat(param.getAddonDirectories(), is(empty()));
        assertThat(
                param.getDownloadDirectory(), is(equalTo(new File(Constant.FOLDER_LOCAL_PLUGIN))));
    }
}
