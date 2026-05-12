package org.zaproxy.zap.extension.dynssl;

import java.security.KeyStore;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.common.AbstractParam;

@Deprecated
public class DynSSLParam extends AbstractParam {

     static final String PARAM_ROOT_CA = "dynssl.param.rootca";

    private KeyStore rootca = null;

    private static final Logger logger = LogManager.getLogger(DynSSLParam.class);

    @Override
    protected void parse() {
        String rootcastr = getString(PARAM_ROOT_CA, null);
        if (rootcastr != null) {
            rootca = createKeyStore(rootcastr);
        }
    }

    private static KeyStore createKeyStore(String rootcastr) {
        try {
            return SslCertificateUtils.string2Keystore(rootcastr);
        } catch (final Exception e) {
            logger.error("Couldn't create Root CA KeyStore from String: {}", rootcastr, e);
        }
        return null;
    }

    public void setRootca(String rootca) {
        setRootca(createKeyStore(rootca));
    }

    public KeyStore getRootca() {
        return rootca;
    }

    public void setRootca(KeyStore rootca) {
        this.rootca = rootca;
        if (rootca != null) {
            try {
                getConfig().setProperty(PARAM_ROOT_CA, SslCertificateUtils.keyStore2String(rootca));
            } catch (final Exception e) {
                logger.error("Couldn't save Root CA parameter.", e);
            }
        }
    }
}
