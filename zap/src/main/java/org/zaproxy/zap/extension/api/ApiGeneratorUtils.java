package org.zaproxy.zap.extension.api;

import java.util.ArrayList;
import java.util.List;
import org.parosproxy.paros.core.scanner.ScannerParam;
import org.zaproxy.zap.extension.alert.AlertAPI;
import org.zaproxy.zap.extension.anticsrf.AntiCsrfAPI;
import org.zaproxy.zap.extension.anticsrf.AntiCsrfParam;
import org.zaproxy.zap.extension.ascan.ActiveScanAPI;
import org.zaproxy.zap.extension.authentication.AuthenticationAPI;
import org.zaproxy.zap.extension.authorization.AuthorizationAPI;
import org.zaproxy.zap.extension.autoupdate.AutoUpdateAPI;
import org.zaproxy.zap.extension.autoupdate.OptionsParamCheckForUpdates;
import org.zaproxy.zap.extension.brk.BreakAPI;
import org.zaproxy.zap.extension.forceduser.ForcedUserAPI;
import org.zaproxy.zap.extension.httpsessions.HttpSessionsAPI;
import org.zaproxy.zap.extension.params.ParamsAPI;
import org.zaproxy.zap.extension.ruleconfig.RuleConfigAPI;
import org.zaproxy.zap.extension.search.SearchAPI;
import org.zaproxy.zap.extension.sessions.SessionManagementAPI;
import org.zaproxy.zap.extension.stats.StatsAPI;
import org.zaproxy.zap.extension.stats.StatsParam;
import org.zaproxy.zap.extension.users.UsersAPI;

public class ApiGeneratorUtils {

    public static List<ApiImplementor> getAllImplementors() {
        List<ApiImplementor> imps = new ArrayList<>();

        ApiImplementor api;

        imps.add(new AlertAPI(null));

        api = new AntiCsrfAPI(null);
        api.addApiOptions(new AntiCsrfParam());
        imps.add(api);

        imps.add(new SearchAPI(null));

        api = new AutoUpdateAPI(null);
        api.addApiOptions(new OptionsParamCheckForUpdates());
        imps.add(api);

        api = new CoreAPI();
        imps.add(api);

        imps.add(new ParamsAPI(null));

        api = new ActiveScanAPI(null);
        api.addApiOptions(new ScannerParam());
        imps.add(api);

        imps.add(new ContextAPI());

        imps.add(new HttpSessionsAPI(null));

        imps.add(new BreakAPI(null));

        imps.add(new AuthenticationAPI(null));

        imps.add(new AuthorizationAPI());

        imps.add(new RuleConfigAPI(null));

        imps.add(new SessionManagementAPI(null));

        imps.add(new UsersAPI(null));

        imps.add(new ForcedUserAPI(null));

        api = new StatsAPI(null);
        api.addApiOptions(new StatsParam());
        imps.add(api);

        return imps;
    }
}
