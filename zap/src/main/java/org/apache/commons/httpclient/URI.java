package org.apache.commons.httpclient;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Locale;
import java.util.BitSet;
import java.util.Hashtable;

import java.io.ByteArrayOutputStream;
import org.apache.commons.httpclient.util.EncodingUtil;

public class URI implements Cloneable, Comparable<Object>, Serializable {

    protected URI() {
    }

    public URI(String s, boolean escaped, String charset)
        throws URIException, NullPointerException {
        protocolCharset = charset;
        parseUriReference(s, escaped);
    }

    public URI(String s, boolean escaped)
        throws URIException, NullPointerException {
        parseUriReference(s, escaped);
    }

    @Deprecated
    public URI(char[] escaped, String charset) 
        throws URIException, NullPointerException {
        protocolCharset = charset;
        parseUriReference(new String(escaped), true);
    }

    @Deprecated
    public URI(char[] escaped) 
        throws URIException, NullPointerException {
        parseUriReference(new String(escaped), true);
    }

    @Deprecated
    public URI(String original, String charset) throws URIException {
        protocolCharset = charset;
        parseUriReference(original, false);
    }

    @Deprecated
    public URI(String original) throws URIException {
        parseUriReference(original, false);
    }

    public URI(String scheme, String schemeSpecificPart, String fragment)
        throws URIException {

        if (scheme == null) {
           throw new URIException(URIException.PARSING, "scheme required");
        }
        char[] s = scheme.toLowerCase(Locale.ROOT).toCharArray();
        if (validate(s, URI.scheme)) {
            _scheme = s; 
        } else {
            throw new URIException(URIException.PARSING, "incorrect scheme");
        }
        _opaque = encode(schemeSpecificPart, allowed_opaque_part,
                getProtocolCharset());

        _is_opaque_part = true;
        _fragment = fragment == null ? null : fragment.toCharArray(); 
        setURI();
    }

    public URI(String scheme, String authority, String path, String query,
               String fragment) throws URIException {

        StringBuilder buff = new StringBuilder();
        if (scheme != null) {
            buff.append(scheme);
            buff.append(':');
        }
        if (authority != null) {
            buff.append("
            buff.append(authority);
        }
        if (path != null) {  
            if ((scheme != null || authority != null)
                    && !path.startsWith("/")) {
                throw new URIException(URIException.PARSING,
                        "abs_path requested");
            }
            buff.append(path);
        }
        if (query != null) {
            buff.append('?');
            buff.append(query);
        }
        if (fragment != null) {
            buff.append('#');
            buff.append(fragment);
        }
        parseUriReference(buff.toString(), false);
    }

    public URI(String scheme, String userinfo, String host, int port)
        throws URIException {

        this(scheme, userinfo, host, port, null, null, null);
    }

    public URI(String scheme, String userinfo, String host, int port,
            String path) throws URIException {

        this(scheme, userinfo, host, port, path, null, null);
    }

    public URI(String scheme, String userinfo, String host, int port,
            String path, String query) throws URIException {

        this(scheme, userinfo, host, port, path, query, null);
    }

    public URI(String scheme, String userinfo, String host, int port,
            String path, String query, String fragment) throws URIException {

        this(scheme, (host == null) ? null 
            : ((userinfo != null) ? userinfo + '@' : "") + host 
                + ((port != -1) ? ":" + port : ""), path, query, fragment);
    }

    public URI(String scheme, String host, String path, String fragment)
        throws URIException {

        this(scheme, host, path, null, fragment);
    }

    @Deprecated
    public URI(URI base, String relative) throws URIException {
        this(base, new URI(relative));
    }

    public URI(URI base, String relative, boolean escaped) throws URIException {
        this(base, new URI(relative, escaped));
    }

    public URI(URI base, URI relative) throws URIException {

        if (base._scheme == null) {
            throw new URIException(URIException.PARSING, "base URI required");
        }
        if (base._scheme != null) {
            this._scheme = base._scheme;
            this._authority = base._authority;
            this._is_net_path = base._is_net_path; 
        }
        if (base._is_opaque_part || relative._is_opaque_part) {
            this._scheme = base._scheme;
            this._is_opaque_part = base._is_opaque_part 
                || relative._is_opaque_part;
            this._opaque = relative._opaque;
            this._fragment = relative._fragment;
            this.setURI();
            return;
        }
        boolean schemesEqual = Arrays.equals(base._scheme,relative._scheme);
        if (relative._scheme != null 
                && (!schemesEqual  || relative._authority != null)) {
            this._scheme = relative._scheme;
            this._is_net_path = relative._is_net_path;
            this._authority = relative._authority;
            if (relative._is_server) {
                this._is_server = relative._is_server;
                this._userinfo = relative._userinfo;
                this._host = relative._host;
                this._port = relative._port;
            } else if (relative._is_reg_name) {
                this._is_reg_name = relative._is_reg_name;
            }
            this._is_abs_path = relative._is_abs_path;
            this._is_rel_path = relative._is_rel_path;
            this._path = relative._path;
        } else if (base._authority != null && relative._scheme == null) {
            this._is_net_path = base._is_net_path;
            this._authority = base._authority;
            if (base._is_server) {
                this._is_server = base._is_server;
                this._userinfo = base._userinfo;
                this._host = base._host;
                this._port = base._port;
            } else if (base._is_reg_name) {
                this._is_reg_name = base._is_reg_name;
            }
        }
        if (relative._authority != null) {
            this._is_net_path = relative._is_net_path;
            this._authority = relative._authority;
            if (relative._is_server) {
                this._is_server = relative._is_server;
                this._userinfo = relative._userinfo;
                this._host = relative._host;
                this._port = relative._port;
            } else if (relative._is_reg_name) {
                this._is_reg_name = relative._is_reg_name;
            }
            this._is_abs_path = relative._is_abs_path;
            this._is_rel_path = relative._is_rel_path;
            this._path = relative._path;
        }

        if (relative._authority == null 
            && (relative._scheme == null || schemesEqual)) {
            if ((relative._path == null || relative._path.length == 0)
                && relative._query == null) {

                this._path = base._path;
                this._query = base._query;
            } else {
                this._path = resolvePath(base._path, relative._path);
            }
        }

        if (relative._query != null) {
            this._query = relative._query;
        }

        if (relative._fragment != null) {
            this._fragment = relative._fragment;
        }
        this.setURI();

        parseUriReference(new String(_uri), true);
    }

    static final long serialVersionUID = 604752400577948726L;

    protected int hash = 0;

    protected char[] _uri = null;

    protected String protocolCharset = null;

    protected static String defaultProtocolCharset = "UTF-8";

    protected static String defaultDocumentCharset = null;
    protected static String defaultDocumentCharsetByLocale = null;
    protected static String defaultDocumentCharsetByPlatform = null;

    static {
        Locale locale = Locale.getDefault();

        if (locale != null) {
            defaultDocumentCharsetByLocale =
                LocaleToCharsetMap.getCharset(locale);

            defaultDocumentCharset = defaultDocumentCharsetByLocale;
        }

        try {
            defaultDocumentCharsetByPlatform = System.getProperty("file.encoding");
        } catch (SecurityException ignore) {
        }
        if (defaultDocumentCharset == null) {

            defaultDocumentCharset = defaultDocumentCharsetByPlatform;
        }
    }

    protected char[] _scheme = null;

    protected char[] _opaque = null;

    protected char[] _authority = null;

    protected char[] _userinfo = null;

    protected char[] _host = null;

    protected int _port = -1;

    protected char[] _path = null;

    protected char[] _query = null;

    protected char[] _fragment = null;

    protected static final char[] rootPath = { '/' };

    protected static final BitSet percent = new BitSet(256);

    static {
        percent.set('%');
    }

    protected static final BitSet digit = new BitSet(256);

    static {
        for (int i = '0'; i <= '9'; i++) {
            digit.set(i);
        }
    }

    protected static final BitSet alpha = new BitSet(256);

    static {
        for (int i = 'a'; i <= 'z'; i++) {
            alpha.set(i);
        }
        for (int i = 'A'; i <= 'Z'; i++) {
            alpha.set(i);
        }
    }

    protected static final BitSet alphanum = new BitSet(256);

    static {
        alphanum.or(alpha);
        alphanum.or(digit);
    }

    protected static final BitSet hex = new BitSet(256);

    static {
        hex.or(digit);
        for (int i = 'a'; i <= 'f'; i++) {
            hex.set(i);
        }
        for (int i = 'A'; i <= 'F'; i++) {
            hex.set(i);
        }
    }

    protected static final BitSet escaped = new BitSet(256);

    static {
        escaped.or(percent);
        escaped.or(hex);
    }

    protected static final BitSet mark = new BitSet(256);

    static {
        mark.set('-');
        mark.set('_');
        mark.set('.');
        mark.set('!');
        mark.set('~');
        mark.set('*');
        mark.set('\'');
        mark.set('(');
        mark.set(')');
    }

    protected static final BitSet unreserved = new BitSet(256);

    static {
        unreserved.or(alphanum);
        unreserved.or(mark);
    }

    protected static final BitSet reserved = new BitSet(256);

    static {
        reserved.set(';');
        reserved.set('/');
        reserved.set('?');
        reserved.set(':');
        reserved.set('@');
        reserved.set('&');
        reserved.set('=');
        reserved.set('+');
        reserved.set('$');
        reserved.set(',');
    }

    protected static final BitSet uric = new BitSet(256);

    static {
        uric.or(reserved);
        uric.or(unreserved);
        uric.or(escaped);
    }

    protected static final BitSet fragment = uric;

    protected static final BitSet query = uric;

    protected static final BitSet pchar = new BitSet(256);

    static {
        pchar.or(unreserved);
        pchar.or(escaped);
        pchar.set(':');
        pchar.set('@');
        pchar.set('&');
        pchar.set('=');
        pchar.set('+');
        pchar.set('$');
        pchar.set(',');
    }

    protected static final BitSet param = pchar;

    protected static final BitSet segment = new BitSet(256);

    static {
        segment.or(pchar);
        segment.set(';');
        segment.or(param);
    }

    protected static final BitSet path_segments = new BitSet(256);

    static {
        path_segments.set('/');
        path_segments.or(segment);
    }

    protected static final BitSet abs_path = new BitSet(256);

    static {
        abs_path.set('/');
        abs_path.or(path_segments);
    }

    protected static final BitSet uric_no_slash = new BitSet(256);

    static {
        uric_no_slash.or(unreserved);
        uric_no_slash.or(escaped);
        uric_no_slash.set(';');
        uric_no_slash.set('?');
        uric_no_slash.set(';');
        uric_no_slash.set('@');
        uric_no_slash.set('&');
        uric_no_slash.set('=');
        uric_no_slash.set('+');
        uric_no_slash.set('$');
        uric_no_slash.set(',');
    }

    protected static final BitSet opaque_part = new BitSet(256);

    static {

        opaque_part.or(uric_no_slash);
        opaque_part.or(uric);
    }

    protected static final BitSet path = new BitSet(256);

    static {
        path.or(abs_path);
        path.or(opaque_part);
    }

    protected static final BitSet port = digit;

    protected static final BitSet IPv4address = new BitSet(256);

    static {
        IPv4address.or(digit);
        IPv4address.set('.');
    }

    protected static final BitSet IPv6address = new BitSet(256);

    static {
        IPv6address.or(hex); 
        IPv6address.set(':');
        IPv6address.or(IPv4address);
    }

    protected static final BitSet IPv6reference = new BitSet(256);

    static {
        IPv6reference.set('[');
        IPv6reference.or(IPv6address);
        IPv6reference.set(']');
    }

    protected static final BitSet toplabel = new BitSet(256);

    static {
        toplabel.or(alphanum);
        toplabel.set('-');
    }

    protected static final BitSet domainlabel = toplabel;

    protected static final BitSet hostname = new BitSet(256);

    static {
        hostname.or(toplabel);

        hostname.set('.');

        hostname.set('_');
    }

    protected static final BitSet host = new BitSet(256);

    static {
        host.or(hostname);

        host.or(IPv6reference); 
    }

    protected static final BitSet hostport = new BitSet(256);

    static {
        hostport.or(host);
        hostport.set(':');
        hostport.or(port);
    }

    protected static final BitSet userinfo = new BitSet(256);

    static {
        userinfo.or(unreserved);
        userinfo.or(escaped);
        userinfo.set(';');
        userinfo.set(':');
        userinfo.set('&');
        userinfo.set('=');
        userinfo.set('+');
        userinfo.set('$');
        userinfo.set(',');
    }

    public static final BitSet within_userinfo = new BitSet(256);

    static {
        within_userinfo.or(userinfo);
        within_userinfo.clear(';'); 
        within_userinfo.clear(':');
        within_userinfo.clear('@');
        within_userinfo.clear('?');
        within_userinfo.clear('/');
    }

    protected static final BitSet server = new BitSet(256);

    static {
        server.or(userinfo);
        server.set('@');
        server.or(hostport);
    }

    protected static final BitSet reg_name = new BitSet(256);

    static {
        reg_name.or(unreserved);
        reg_name.or(escaped);
        reg_name.set('$');
        reg_name.set(',');
        reg_name.set(';');
        reg_name.set(':');
        reg_name.set('@');
        reg_name.set('&');
        reg_name.set('=');
        reg_name.set('+');
    }

    protected static final BitSet authority = new BitSet(256);

    static {
        authority.or(server);
        authority.or(reg_name);
    }

    protected static final BitSet scheme = new BitSet(256);

    static {
        scheme.or(alpha);
        scheme.or(digit);
        scheme.set('+');
        scheme.set('-');
        scheme.set('.');
    }

    protected static final BitSet rel_segment = new BitSet(256);

    static {
        rel_segment.or(unreserved);
        rel_segment.or(escaped);
        rel_segment.set(';');
        rel_segment.set('@');
        rel_segment.set('&');
        rel_segment.set('=');
        rel_segment.set('+');
        rel_segment.set('$');
        rel_segment.set(',');
    }

    protected static final BitSet rel_path = new BitSet(256);

    static {
        rel_path.or(rel_segment);
        rel_path.or(abs_path);
    }

    protected static final BitSet net_path = new BitSet(256);

    static {
        net_path.set('/');
        net_path.or(authority);
        net_path.or(abs_path);
    }

    protected static final BitSet hier_part = new BitSet(256);

    static {
        hier_part.or(net_path);
        hier_part.or(abs_path);

        hier_part.or(query);
    }

    protected static final BitSet relativeURI = new BitSet(256);

    static {
        relativeURI.or(net_path);
        relativeURI.or(abs_path);
        relativeURI.or(rel_path);

        relativeURI.or(query);
    }

    protected static final BitSet absoluteURI = new BitSet(256);

    static {
        absoluteURI.or(scheme);
        absoluteURI.set(':');
        absoluteURI.or(hier_part);
        absoluteURI.or(opaque_part);
    }

    protected static final BitSet URI_reference = new BitSet(256);

    static {
        URI_reference.or(absoluteURI);
        URI_reference.or(relativeURI);
        URI_reference.set('#');
        URI_reference.or(fragment);
    }

    public static final BitSet control = new BitSet(256);

    static {
        for (int i = 0; i <= 0x1F; i++) {
            control.set(i);
        }
        control.set(0x7F);
    }

    public static final BitSet space = new BitSet(256);

    static {
        space.set(0x20);
    }

    public static final BitSet delims = new BitSet(256);

    static {
        delims.set('<');
        delims.set('>');
        delims.set('#');
        delims.set('%');
        delims.set('"');
    }

    public static final BitSet unwise = new BitSet(256);

    static {
        unwise.set('{');
        unwise.set('}');
        unwise.set('|');
        unwise.set('\\');
        unwise.set('^');
        unwise.set('[');
        unwise.set(']');
        unwise.set('`');
    }

    public static final BitSet disallowed_rel_path = new BitSet(256);

    static {
        disallowed_rel_path.or(uric);
        disallowed_rel_path.andNot(rel_path);
    }

    public static final BitSet disallowed_opaque_part = new BitSet(256);

    static {
        disallowed_opaque_part.or(uric);
        disallowed_opaque_part.andNot(opaque_part);
    }

    public static final BitSet allowed_authority = new BitSet(256);

    static {
        allowed_authority.or(authority);
        allowed_authority.clear('%');
    }

    public static final BitSet allowed_opaque_part = new BitSet(256);

    static {
        allowed_opaque_part.or(opaque_part);
        allowed_opaque_part.clear('%');
    }

    public static final BitSet allowed_reg_name = new BitSet(256);

    static {
        allowed_reg_name.or(reg_name);

        allowed_reg_name.clear('%');
    }

    public static final BitSet allowed_userinfo = new BitSet(256);

    static {
        allowed_userinfo.or(userinfo);

        allowed_userinfo.clear('%');
    }

    public static final BitSet allowed_within_userinfo = new BitSet(256);

    static {
        allowed_within_userinfo.or(within_userinfo);
        allowed_within_userinfo.clear('%');
    }

    public static final BitSet allowed_IPv6reference = new BitSet(256);

    static {
        allowed_IPv6reference.or(IPv6reference);

        allowed_IPv6reference.clear('[');
        allowed_IPv6reference.clear(']');
    }

    public static final BitSet allowed_host = new BitSet(256);

    static {
        allowed_host.or(hostname);
        allowed_host.or(allowed_IPv6reference);
    }

    public static final BitSet allowed_within_authority = new BitSet(256);

    static {
        allowed_within_authority.or(server);
        allowed_within_authority.or(reg_name);
        allowed_within_authority.clear(';');
        allowed_within_authority.clear(':');
        allowed_within_authority.clear('@');
        allowed_within_authority.clear('?');
        allowed_within_authority.clear('/');
    }

    public static final BitSet allowed_abs_path = new BitSet(256);

    static {
        allowed_abs_path.or(abs_path);

        allowed_abs_path.andNot(percent);
        allowed_abs_path.clear('+');
    }

    public static final BitSet allowed_rel_path = new BitSet(256);

    static {
        allowed_rel_path.or(rel_path);
        allowed_rel_path.clear('%');
        allowed_rel_path.clear('+');
    }

    public static final BitSet allowed_within_path = new BitSet(256);

    static {
        allowed_within_path.or(abs_path);
        allowed_within_path.clear('/');
        allowed_within_path.clear(';');
        allowed_within_path.clear('=');
        allowed_within_path.clear('?');
    }

    public static final BitSet allowed_query = new BitSet(256);

    static {
        allowed_query.or(uric);
        allowed_query.clear('%');
    }

    public static final BitSet allowed_within_query = new BitSet(256);

    static {
        allowed_within_query.or(allowed_query);
        allowed_within_query.andNot(reserved); 
    }

    public static final BitSet allowed_fragment = new BitSet(256);

    static {
        allowed_fragment.or(uric);
        allowed_fragment.clear('%');
    }

    protected boolean _is_hier_part;
    protected boolean _is_opaque_part;

    protected boolean _is_net_path;
    protected boolean _is_abs_path;
    protected boolean _is_rel_path;

    protected boolean _is_reg_name;
    protected boolean _is_server;  

    protected boolean _is_hostname;
    protected boolean _is_IPv4address;
    protected boolean _is_IPv6reference;

    protected static char[] encode(String original, BitSet allowed,
            String charset) throws URIException {
        if (original == null) {
            throw new IllegalArgumentException("Original string may not be null");
        }
        if (allowed == null) {
            throw new IllegalArgumentException("Allowed bitset may not be null");
        }
        byte[] rawdata = encodeUrl(allowed, EncodingUtil.getBytes(original, charset));
        return EncodingUtil.getAsciiString(rawdata).toCharArray();
    }

    private static final byte ESCAPE_CHAR = '%';

    private static final BitSet WWW_FORM_URL_SAFE;
    static {
        BitSet safe = new BitSet(256);
        for (int i = 'a'; i <= 'z'; i++) {
            safe.set(i);
        }
        for (int i = 'A'; i <= 'Z'; i++) {
            safe.set(i);
        }
        for (int i = '0'; i <= '9'; i++) {
            safe.set(i);
        }
        safe.set('-');
        safe.set('_');
        safe.set('.');
        safe.set('*');
        safe.set(' ');
        WWW_FORM_URL_SAFE = safe;
    }

    private static byte[] encodeUrl(BitSet urlsafe, byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        if (urlsafe == null) {
            urlsafe = WWW_FORM_URL_SAFE;
        }
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        for (final byte c : bytes) {
            int b = c;
            if (b < 0) {
                b = 256 + b;
            }
            if (urlsafe.get(b)) {
                if (b == ' ') {
                    b = '+';
                }
                buffer.write(b);
            } else {
                buffer.write(ESCAPE_CHAR);
                final char hex1 = hexChar(b >> 4);
                final char hex2 = hexChar(b);
                buffer.write(hex1);
                buffer.write(hex2);
            }
        }
        return buffer.toByteArray();
    }

    private static byte[] decodeUrl(byte[] bytes) throws URIException {
        if (bytes == null) {
            return null;
        }
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        for (int i = 0; i < bytes.length; i++) {
            final int b = bytes[i];
            if (b == '+') {
                buffer.write(' ');
            } else if (b == ESCAPE_CHAR) {
                try {
                    final int u = digit16(bytes[++i]);
                    final int l = digit16(bytes[++i]);
                    buffer.write((char) ((u << 4) + l));
                } catch (final ArrayIndexOutOfBoundsException e) {
                    throw new URIException("Invalid URL encoding: " + e.getMessage());
                }
            } else {
                buffer.write(b);
            }
        }
        return buffer.toByteArray();
    }

    private static int digit16(byte b) throws URIException {
        final int i = Character.digit((char) b, 16);
        if (i == -1) {
            throw new URIException("Invalid URL encoding: not a valid digit (radix 16): " + b);
        }
        return i;
    }

    private static char hexChar(int b) {
        return Character.toUpperCase(Character.forDigit(b & 0xF, 16));
    }

    protected static String decode(char[] component, String charset) 
        throws URIException {
        if (component == null) {
            throw new IllegalArgumentException("Component array of chars may not be null");
        }
        return decode(new String(component), charset);
    }

    protected static String decode(String component, String charset) 
        throws URIException {
        if (component == null) {
            throw new IllegalArgumentException("Component array of chars may not be null");
        }
        byte[] rawdata = decodeUrl(EncodingUtil.getAsciiBytes(component));
        return EncodingUtil.getString(rawdata, charset);
    }

    protected boolean prevalidate(String component, BitSet disallowed) {

        if (component == null) {
            return false; 
        }
        char[] target = component.toCharArray();
        for (int i = 0; i < target.length; i++) {
            if (disallowed.get(target[i])) {
                return false;
            }
        }
        return true;
    }

    protected boolean validate(char[] component, BitSet generous) {

        return validate(component, 0, -1, generous);
    }

    protected boolean validate(char[] component, int soffset, int eoffset,
            BitSet generous) {

        if (eoffset == -1) {
            eoffset = component.length - 1;
        }
        for (int i = soffset; i <= eoffset; i++) {
            if (!generous.get(component[i])) { 
                return false;
            }
        }
        return true;
    }

    protected void parseUriReference(String original, boolean escaped)
        throws URIException {

        if (original == null) {
            throw new URIException("URI-Reference required");
        }

        String tmp = original.trim();

        int length = tmp.length();

        if (length > 0) {
            char[] firstDelimiter = { tmp.charAt(0) };
            if (validate(firstDelimiter, delims)) {
                if (length >= 2) {
                    char[] lastDelimiter = { tmp.charAt(length - 1) };
                    if (validate(lastDelimiter, delims)) {
                        tmp = tmp.substring(1, length - 1);
                        length = length - 2;
                    }
                }
            }
        }

        int from = 0;

        boolean isStartedFromPath = false;
        int atColon = tmp.indexOf(':');
        int atSlash = tmp.indexOf('/');
        if ((atColon <= 0 && !tmp.startsWith("
            || (atSlash >= 0 && atSlash < atColon)) {
            isStartedFromPath = true;
        }

        int at = indexFirstOf(tmp, isStartedFromPath ? "/?#" : ":/?#", from);
        if (at == -1) { 
            at = 0;
        }

        if (at > 0 && at < length && tmp.charAt(at) == ':') {
            char[] target = tmp.substring(0, at).toLowerCase(Locale.ROOT).toCharArray();
            if (validate(target, scheme)) {
                _scheme = target;
            } else {
                throw new URIException("incorrect scheme");
            }
            from = ++at;
        }

        _is_net_path = _is_abs_path = _is_rel_path = _is_hier_part = false;
        if (0 <= at && at < length && tmp.charAt(at) == '/') {

            _is_hier_part = true;
            if (at + 2 < length && tmp.charAt(at + 1) == '/' 
                && !isStartedFromPath) {

                int next = indexFirstOf(tmp, "/?#", at + 2);
                if (next == -1) {
                    next = (tmp.substring(at + 2).length() == 0) ? at + 2 
                        : tmp.length();
                }
                parseAuthority(tmp.substring(at + 2, next), escaped);
                from = at = next;

                _is_net_path = true;
            }
            if (from == at) {

                _is_abs_path = true;
            }
        }

        if (from < length) {

            int next = indexFirstOf(tmp, "?#", from);
            if (next == -1) {
                next = tmp.length();
            }
            if (!_is_abs_path) {
                if (!escaped 
                    && prevalidate(tmp.substring(from, next), disallowed_rel_path) 
                    || escaped 
                    && validate(tmp.substring(from, next).toCharArray(), rel_path)) {

                    _is_rel_path = true;
                } else if (!escaped 
                    && prevalidate(tmp.substring(from, next), disallowed_opaque_part) 
                    || escaped 
                    && validate(tmp.substring(from, next).toCharArray(), opaque_part)) {

                    _is_opaque_part = true;
                } else {

                    _path = null;
                }
            }
            String s = tmp.substring(from, next);
            if (escaped) {
                setRawPath(s.toCharArray());
            } else {
                setPath(s);
            }
            at = next;
        }

        String charset = getProtocolCharset();

        if (0 <= at && at + 1 < length && tmp.charAt(at) == '?') {
            int next = tmp.indexOf('#', at + 1);
            if (next == -1) {
                next = tmp.length();
            }
            if (escaped) {
                _query = tmp.substring(at + 1, next).toCharArray();
                if (!validate(_query, uric)) {
                    throw new URIException("Invalid query");
                }
            } else {
                _query = encode(tmp.substring(at + 1, next), allowed_query, charset);
            }
            at = next;
        }

        if (0 <= at && at + 1 <= length && tmp.charAt(at) == '#') {
            if (at + 1 == length) { 
                _fragment = "".toCharArray();
            } else {
                _fragment = (escaped) ? tmp.substring(at + 1).toCharArray() 
                    : encode(tmp.substring(at + 1), allowed_fragment, charset);
            }
        }

        setURI();
    }

    protected int indexFirstOf(String s, String delims) {
        return indexFirstOf(s, delims, -1);
    }

    protected int indexFirstOf(String s, String delims, int offset) {
        if (s == null || s.length() == 0) {
            return -1;
        }
        if (delims == null || delims.length() == 0) {
            return -1;
        }

        if (offset < 0) {
            offset = 0;
        } else if (offset > s.length()) {
            return -1;
        }

        int min = s.length();
        char[] delim = delims.toCharArray();
        for (int i = 0; i < delim.length; i++) {
            int at = s.indexOf(delim[i], offset);
            if (at >= 0 && at < min) {
                min = at;
            }
        }
        return (min == s.length()) ? -1 : min;
    }

    protected int indexFirstOf(char[] s, char delim) {
        return indexFirstOf(s, delim, 0);
    }

    protected int indexFirstOf(char[] s, char delim, int offset) {
        if (s == null || s.length == 0) {
            return -1;
        }

        if (offset < 0) {
            offset = 0;
        } else if (offset > s.length) {
            return -1;
        }
        for (int i = offset; i < s.length; i++) {
            if (s[i] == delim) {
                return i;
            }
        }
        return -1;
    }

    public static URI fromAuthority(String authority) throws URIException {
        URI uri = new URI();
        uri.parseAuthority(authority, true);
        uri.setURI();
        uri._uri = authority.toCharArray();
        return uri;
    }

    protected void parseAuthority(String original, boolean escaped)
        throws URIException {

        _is_reg_name = _is_server =
        _is_hostname = _is_IPv4address = _is_IPv6reference = false;

        String charset = getProtocolCharset();

        boolean hasPort = true;
        int from = 0;
        int next = original.indexOf('@');
        if (next != -1) { 

            _userinfo = (escaped) ? original.substring(0, next).toCharArray() 
                : encode(original.substring(0, next), allowed_userinfo,
                        charset);
            from = next + 1;
        }
        next = original.indexOf('[', from);
        if (next >= from) {
            next = original.indexOf(']', from);
            if (next == -1) {
                throw new URIException(URIException.PARSING, "IPv6reference");
            } else {
                next++;
            }

            _host = (escaped) ? original.substring(from, next).toCharArray() 
                : encode(original.substring(from, next), allowed_IPv6reference,
                        charset);

            _is_IPv6reference = true;
        } else { 
            next = original.indexOf(':', from);
            if (next == -1) {
                next = original.length();
                hasPort = false;
            }

            _host = original.substring(from, next).toCharArray();
            if (validate(_host, IPv4address)) {

                _is_IPv4address = true;
            } else if (validate(_host, hostname)) {

                _is_hostname = true;
            } else {

                _is_reg_name = true;
            }
        }
        if (_is_reg_name) {

            _is_server = _is_hostname = _is_IPv4address =
            _is_IPv6reference = false;

            if (escaped) {
                _authority = original.toCharArray();
                if (!validate(_authority, reg_name)) {
                    throw new URIException("Invalid authority");
                }
            } else {
                _authority = encode(original, allowed_reg_name, charset);
            }
        } else {
            if (original.length() - 1 > next && hasPort 
                && original.charAt(next) == ':') { 
                from = next + 1;
                try {
                    _port = Integer.parseInt(original.substring(from));
                } catch (NumberFormatException error) {
                    throw new URIException(URIException.PARSING,
                            "invalid port number");
                }
            }

            StringBuilder buf = new StringBuilder();
            if (_userinfo != null) { 
                buf.append(_userinfo);
                buf.append('@');
            }
            if (_host != null) {
                buf.append(_host);
                if (_port != -1) {
                    buf.append(':');
                    buf.append(_port);
                }
            }
            _authority = buf.toString().toCharArray();

            _is_server = true;
        }
    }

    protected void setURI() {

        StringBuilder buf = new StringBuilder();

        if (_scheme != null) {
            buf.append(_scheme);
            buf.append(':');
        }
        if (_is_net_path) {
            buf.append("
            if (_authority != null) { 
                buf.append(_authority);
            }
        }
        if (_opaque != null && _is_opaque_part) {
            buf.append(_opaque);
        } else if (_path != null) {

            if (_path.length != 0) {
                buf.append(_path);
            }
        }
        if (_query != null) { 
            buf.append('?');
            buf.append(_query);
        }

        _uri = buf.toString().toCharArray();
        hash = 0;
    }

    public boolean isAbsoluteURI() {
        return (_scheme != null);
    }

    public boolean isRelativeURI() {
        return (_scheme == null);
    }

    public boolean isHierPart() {
        return _is_hier_part;
    }

    public boolean isOpaquePart() {
        return _is_opaque_part;
    }

    public boolean isNetPath() {
        return _is_net_path || (_authority != null);
    }

    public boolean isAbsPath() {
        return _is_abs_path;
    }

    public boolean isRelPath() {
        return _is_rel_path;
    }

    public boolean hasAuthority() {
        return (_authority != null) || _is_net_path;
    }

    public boolean isRegName() {
        return _is_reg_name;
    }

    public boolean isServer() {
        return _is_server;
    }

    public boolean hasUserinfo() {
        return (_userinfo != null);
    }

    public boolean isHostname() {
        return _is_hostname;
    }

    public boolean isIPv4address() {
        return _is_IPv4address;
    }

    public boolean isIPv6reference() {
        return _is_IPv6reference;
    }

    public boolean hasQuery() {
        return (_query != null);
    }

    public boolean hasFragment() {
        return (_fragment != null);
    }

    public static void setDefaultProtocolCharset(String charset) 
        throws DefaultCharsetChanged {

        defaultProtocolCharset = charset;
        throw new DefaultCharsetChanged(DefaultCharsetChanged.PROTOCOL_CHARSET,
                "the default protocol charset changed");
    }

    public static String getDefaultProtocolCharset() {
        return defaultProtocolCharset;
    }

    public String getProtocolCharset() {
        return (protocolCharset != null) 
            ? protocolCharset 
            : defaultProtocolCharset;
    }

    public static void setDefaultDocumentCharset(String charset) 
        throws DefaultCharsetChanged {

        defaultDocumentCharset = charset;
        throw new DefaultCharsetChanged(DefaultCharsetChanged.DOCUMENT_CHARSET,
                "the default document charset changed");
    }

    public static String getDefaultDocumentCharset() {
        return defaultDocumentCharset;
    }

    public static String getDefaultDocumentCharsetByLocale() {
        return defaultDocumentCharsetByLocale;
    }

    public static String getDefaultDocumentCharsetByPlatform() {
        return defaultDocumentCharsetByPlatform;
    }

    public char[] getRawScheme() {
        return _scheme;
    }

    public String getScheme() {
        return (_scheme == null) ? null : new String(_scheme);
    }

    public void setRawAuthority(char[] escapedAuthority) 
        throws URIException, NullPointerException {

        parseAuthority(new String(escapedAuthority), true);
        setURI();
    }

    public void setEscapedAuthority(String escapedAuthority)
        throws URIException {

        parseAuthority(escapedAuthority, true);
        setURI();
    }

    public char[] getRawAuthority() {
        return _authority;
    }

    public String getEscapedAuthority() {
        return (_authority == null) ? null : new String(_authority);
    }

    public String getAuthority() throws URIException {
        return (_authority == null) ? null : decode(_authority,
                getProtocolCharset());
    }

    public char[] getRawUserinfo() {
        return _userinfo;
    }

    public String getEscapedUserinfo() {
        return (_userinfo == null) ? null : new String(_userinfo);
    }

    public String getUserinfo() throws URIException {
        return (_userinfo == null) ? null : decode(_userinfo,
                getProtocolCharset());
    }

    public char[] getRawHost() {
        return _host;
    }

    public String getHost() throws URIException {
        if (_host != null) {
            return decode(_host, getProtocolCharset());
        } else {
            return null;
        }
    }

    public int getPort() {
        return _port;
    }

    public void setRawPath(char[] escapedPath) throws URIException {
        if (escapedPath == null || escapedPath.length == 0) {
            _path = _opaque = escapedPath;
            setURI();
            return;
        }

        escapedPath = removeFragmentIdentifier(escapedPath);
        if (_is_net_path || _is_abs_path) {
            if (escapedPath[0] != '/') {
                throw new URIException(URIException.PARSING,
                        "not absolute path");
            }
            if (!validate(escapedPath, abs_path)) {
                throw new URIException(URIException.ESCAPING,
                        "escaped absolute path not valid");
            }
            _path = escapedPath;
        } else if (_is_rel_path) {
            int at = indexFirstOf(escapedPath, '/');
            if (at == 0) {
                throw new URIException(URIException.PARSING, "incorrect path");
            }
            if (at > 0 && !validate(escapedPath, 0, at - 1, rel_segment) 
                && !validate(escapedPath, at, -1, abs_path) 
                || at < 0 && !validate(escapedPath, 0, -1, rel_segment)) {

                throw new URIException(URIException.ESCAPING,
                        "escaped relative path not valid");
            }
            _path = escapedPath;
        } else if (_is_opaque_part) {
            if (!uric_no_slash.get(escapedPath[0]) 
                && !validate(escapedPath, 1, -1, uric)) {
                throw new URIException(URIException.ESCAPING,
                    "escaped opaque part not valid");
            }
            _opaque = escapedPath;
        } else {
            throw new URIException(URIException.PARSING, "incorrect path");
        }
        setURI();
    }

    public void setEscapedPath(String escapedPath) throws URIException {
        if (escapedPath == null) {
            _path = _opaque = null;
            setURI();
            return;
        }
        setRawPath(escapedPath.toCharArray());
    }

    public void setPath(String path) throws URIException {

        if (path == null || path.length() == 0) {
            _path = _opaque = (path == null) ? null : path.toCharArray();
            setURI();
            return;
        }

        String charset = getProtocolCharset();

        if (_is_net_path || _is_abs_path) {
            _path = encode(path, allowed_abs_path, charset);
        } else if (_is_rel_path) {
            StringBuilder buff = new StringBuilder(path.length());
            int at = path.indexOf('/');
            if (at == 0) { 
                throw new URIException(URIException.PARSING,
                        "incorrect relative path");
            }
            if (at > 0) {
                buff.append(encode(path.substring(0, at), allowed_rel_path,
                            charset));
                buff.append(encode(path.substring(at), allowed_abs_path,
                            charset));
            } else {
                buff.append(encode(path, allowed_rel_path, charset));
            }
            _path = buff.toString().toCharArray();
        } else if (_is_opaque_part) {
            StringBuilder buf = new StringBuilder();
            buf.insert(0, encode(path.substring(0, 1), uric_no_slash, charset));
            buf.insert(1, encode(path.substring(1), uric, charset));
            _opaque = buf.toString().toCharArray();
        } else {
            throw new URIException(URIException.PARSING, "incorrect path");
        }
        setURI();
    }

    protected char[] resolvePath(char[] basePath, char[] relPath)
        throws URIException {

        String base = (basePath == null) ? "" : new String(basePath);

        if (relPath == null || relPath.length == 0) {
            return normalize(basePath);
        } else if (relPath[0] == '/') {
            return normalize(relPath);
        } else {
            int at = base.lastIndexOf('/');
            if (at != -1) {
                basePath = base.substring(0, at + 1).toCharArray();
            }
            StringBuilder buff = new StringBuilder(base.length() 
                + relPath.length);
            buff.append((at != -1) ? base.substring(0, at + 1) : "/");
            buff.append(relPath);
            return normalize(buff.toString().toCharArray());
        }
    }

    protected char[] getRawCurrentHierPath(char[] path) throws URIException {

        if (_is_opaque_part) {
            throw new URIException(URIException.PARSING, "no hierarchy level");
        }
        if (path == null) {
            throw new URIException(URIException.PARSING, "empty path");
        }
        String buff = new String(path);
        int first = buff.indexOf('/');
        int last = buff.lastIndexOf('/');
        if (last == 0) {
            return rootPath;
        } else if (first != last && last != -1) {
            return buff.substring(0, last).toCharArray();
        }

        return path;
    }

    public char[] getRawCurrentHierPath() throws URIException {
        return (_path == null) ? null : getRawCurrentHierPath(_path);
    }

    public String getEscapedCurrentHierPath() throws URIException {
        char[] path = getRawCurrentHierPath();
        return (path == null) ? null : new String(path);
    }

    public String getCurrentHierPath() throws URIException {
        char[] path = getRawCurrentHierPath();
        return (path == null) ? null : decode(path, getProtocolCharset());
    }

    public char[] getRawAboveHierPath() throws URIException {
        char[] path = getRawCurrentHierPath();
        return (path == null) ? null : getRawCurrentHierPath(path);
    }

    public String getEscapedAboveHierPath() throws URIException {
        char[] path = getRawAboveHierPath();
        return (path == null) ? null : new String(path);
    }

    public String getAboveHierPath() throws URIException {
        char[] path = getRawAboveHierPath();
        return (path == null) ? null : decode(path, getProtocolCharset());
    }

    public char[] getRawPath() {
        return _is_opaque_part ? _opaque : _path;
    }

    public String getEscapedPath() {
        char[] path = getRawPath();
        return (path == null) ? null : new String(path);
    }

    public String getPath() throws URIException { 
        char[] path =  getRawPath();
        return (path == null) ? null : decode(path, getProtocolCharset());
    }

    public char[] getRawName() {
        if (_path == null) { 
            return null;
        }

        int at = 0;
        for (int i = _path.length - 1; i >= 0; i--) {
            if (_path[i] == '/') {
                at = i + 1;
                break;
            }
        }
        int len = _path.length - at;
        char[] basename =  new char[len];
        System.arraycopy(_path, at, basename, 0, len);
        return basename;
    }

    public String getEscapedName() {
        char[] basename = getRawName();
        return (basename == null) ? null : new String(basename);
    }

    public String getName() throws URIException {
        char[] basename = getRawName();
        return (basename == null) ? null : decode(getRawName(),
                getProtocolCharset());
    }

    public char[] getRawPathQuery() {

        if (_path == null && _query == null) {
            return null;
        }
        StringBuilder buff = new StringBuilder();
        if (_path != null) {
            buff.append(_path);
        }
        if (_query != null) {
            buff.append('?');
            buff.append(_query);
        }
        return buff.toString().toCharArray();
    }

    public String getEscapedPathQuery() {
        char[] rawPathQuery = getRawPathQuery();
        return (rawPathQuery == null) ? null : new String(rawPathQuery);
    }

    public String getPathQuery() throws URIException {
        char[] rawPathQuery = getRawPathQuery();
        return (rawPathQuery == null) ? null : decode(rawPathQuery,
                getProtocolCharset());
    }

    public void setRawQuery(char[] escapedQuery) throws URIException {
        if (escapedQuery == null || escapedQuery.length == 0) {
            _query = escapedQuery;
            setURI();
            return;
        }

        escapedQuery = removeFragmentIdentifier(escapedQuery);
        if (!validate(escapedQuery, query)) {
            throw new URIException(URIException.ESCAPING,
                    "escaped query not valid");
        }
        _query = escapedQuery;
        setURI();
    }

    public void setEscapedQuery(String escapedQuery) throws URIException {
        if (escapedQuery == null) {
            _query = null;
            setURI();
            return;
        }
        setRawQuery(escapedQuery.toCharArray());
    }

    public void setQuery(String query) throws URIException {
        if (query == null || query.length() == 0) {
            _query = (query == null) ? null : query.toCharArray();
            setURI();
            return;
        }
        setRawQuery(encode(query, allowed_query, getProtocolCharset()));
    }

    public char[] getRawQuery() {
        return _query;
    }

    public String getEscapedQuery() {
        return (_query == null) ? null : new String(_query);
    }

    public String getQuery() throws URIException {
        return (_query == null) ? null : decode(_query, getProtocolCharset());
    }

    public void setRawFragment(char[] escapedFragment) throws URIException {
        if (escapedFragment == null || escapedFragment.length == 0) {
            _fragment = escapedFragment;
            hash = 0;
            return;
        }
        if (!validate(escapedFragment, fragment)) {
            throw new URIException(URIException.ESCAPING,
                    "escaped fragment not valid");
        }
        _fragment = escapedFragment;
        hash = 0;
    }

    public void setEscapedFragment(String escapedFragment) throws URIException {
        if (escapedFragment == null) {
            _fragment = null;
            hash = 0;
            return;
        }
        setRawFragment(escapedFragment.toCharArray());
    }

    public void setFragment(String fragment) throws URIException {
        if (fragment == null || fragment.length() == 0) {
            _fragment = (fragment == null) ? null : fragment.toCharArray();
            hash = 0;
            return;
        }
        _fragment = encode(fragment, allowed_fragment, getProtocolCharset());
        hash = 0;
    }

    public char[] getRawFragment() {
        return _fragment;
    }

    public String getEscapedFragment() {
        return (_fragment == null) ? null : new String(_fragment);
    }

    public String getFragment() throws URIException {
        return (_fragment == null) ? null : decode(_fragment,
                getProtocolCharset());
    }

    protected char[] removeFragmentIdentifier(char[] component) {
        if (component == null) { 
            return null;
        }
        int lastIndex = new String(component).indexOf('#');
        if (lastIndex != -1) {
            component = new String(component).substring(0,
                    lastIndex).toCharArray();
        }
        return component;
    }

    protected char[] normalize(char[] path) throws URIException {

        if (path == null) { 
            return null;
        }

        String normalized = new String(path);

        if (normalized.startsWith("./")) {
            normalized = normalized.substring(1);
        } else if (normalized.startsWith("../")) {
            normalized = normalized.substring(2);
        } else if (normalized.startsWith("..")) {
            normalized = normalized.substring(2);
        }

        int index = -1;
        while ((index = normalized.indexOf("/./")) != -1) {
            normalized = normalized.substring(0, index) + normalized.substring(index + 2);
        }

        if (normalized.endsWith("/.")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }

        int startIndex = 0;

        while ((index = normalized.indexOf("/../", startIndex)) != -1) {
            int slashIndex = normalized.lastIndexOf('/', index - 1);
            if (slashIndex >= 0) {
                normalized = normalized.substring(0, slashIndex) + normalized.substring(index + 3);
            } else {
                startIndex = index + 3;   
            }
        }
        if (normalized.endsWith("/..")) {
            int slashIndex = normalized.lastIndexOf('/', normalized.length() - 4);
            if (slashIndex >= 0) {
                normalized = normalized.substring(0, slashIndex + 1);
            }
        }

        while ((index = normalized.indexOf("/../")) != -1) {
            int slashIndex = normalized.lastIndexOf('/', index - 1);
            if (slashIndex >= 0) {
                break;
            } else {
                normalized = normalized.substring(index + 3);
            }
        }
        if (normalized.endsWith("/..")) {
            int slashIndex = normalized.lastIndexOf('/', normalized.length() - 4);
            if (slashIndex < 0) {
                normalized = "/";
            }
        }

        return normalized.toCharArray();
    }

    public void normalize() throws URIException {
        if (isAbsPath()) {
            _path = normalize(_path);
            setURI();
        }
    }

    protected boolean equals(char[] first, char[] second) {

        if (first == null && second == null) {
            return true;
        }
        if (first == null || second == null) {
            return false;
        }
        if (first.length != second.length) {
            return false;
        }
        for (int i = 0; i < first.length; i++) {
            if (first[i] != second[i]) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object obj) {

        if (obj == this) {
            return true;
        }
        if (!(obj instanceof URI)) {
            return false;
        }
        URI another = (URI) obj;

        if (!equals(_scheme, another._scheme)) {
            return false;
        }

        if (!equals(_opaque, another._opaque)) {
            return false;
        }

        if (!equals(_authority, another._authority)) {
            return false;
        }

        if (!equals(_path, another._path)) {
            return false;
        }

        if (!equals(_query, another._query)) {
            return false;
        }

        if (!equals(_fragment, another._fragment)) {
            return false;
        }
        return true;
    }

    private void writeObject(ObjectOutputStream oos)
        throws IOException {

        oos.defaultWriteObject();
    }

    private void readObject(ObjectInputStream ois)
        throws ClassNotFoundException, IOException {

        ois.defaultReadObject();
    }

    @Override
    public int hashCode() {
        if (hash == 0) {
            char[] c = _uri;
            if (c != null) {
                for (int i = 0, len = c.length; i < len; i++) {
                    hash = 31 * hash + c[i];
                }
            }
            c = _fragment;
            if (c != null) {
                for (int i = 0, len = c.length; i < len; i++) {
                    hash = 31 * hash + c[i];
                }
            }
        }
        return hash;
    }

    @Override
    public int compareTo(Object obj) throws ClassCastException {

        URI another = (URI) obj;
        if (!equals(_authority, another.getRawAuthority())) { 
            return -1;
        }
        return toString().compareTo(another.toString());
    }

    @Override
    public synchronized Object clone() throws CloneNotSupportedException {

        URI instance = (URI) super.clone();

        instance._uri = _uri;
        instance._scheme = _scheme;
        instance._opaque = _opaque;
        instance._authority = _authority;
        instance._userinfo = _userinfo;
        instance._host = _host;
        instance._port = _port;
        instance._path = _path;
        instance._query = _query;
        instance._fragment = _fragment;

        instance.protocolCharset = protocolCharset;

        instance._is_hier_part = _is_hier_part;
        instance._is_opaque_part = _is_opaque_part;
        instance._is_net_path = _is_net_path;
        instance._is_abs_path = _is_abs_path;
        instance._is_rel_path = _is_rel_path;
        instance._is_reg_name = _is_reg_name;
        instance._is_server = _is_server;
        instance._is_hostname = _is_hostname;
        instance._is_IPv4address = _is_IPv4address;
        instance._is_IPv6reference = _is_IPv6reference;

        return instance;
    }

    public char[] getRawURI() {
        return _uri;
    }

    public String getEscapedURI() {
        return (_uri == null) ? null : new String(_uri);
    }

    public String getURI() throws URIException {
        return (_uri == null) ? null : decode(_uri, getProtocolCharset());
    }

    public char[] getRawURIReference() {
        if (_fragment == null) { 
            return _uri;
        }
        if (_uri == null) { 
            return _fragment;
        }

        String uriReference = new String(_uri) + "#" + new String(_fragment);
        return uriReference.toCharArray();
    }

    public String getEscapedURIReference() {
        char[] uriReference = getRawURIReference();
        return (uriReference == null) ? null : new String(uriReference);
    }

    public String getURIReference() throws URIException {
        char[] uriReference = getRawURIReference();
        return (uriReference == null) ? null : decode(uriReference,
                getProtocolCharset());
    }

    @Override
    public String toString() {
        return getEscapedURI();
    }

    public static class DefaultCharsetChanged extends RuntimeException {

        public DefaultCharsetChanged(int reasonCode, String reason) {
            super(reason);
            this.reason = reason;
            this.reasonCode = reasonCode;
        }

        private static final long serialVersionUID = 1L;

        public static final int UNKNOWN = 0;

        public static final int PROTOCOL_CHARSET = 1;

        public static final int DOCUMENT_CHARSET = 2;

        private int reasonCode;

        private String reason;

        public int getReasonCode() {
            return reasonCode;
        }

        public String getReason() {
            return reason;
        }

    }

    public static class LocaleToCharsetMap {

        private static final Hashtable<String, String> LOCALE_TO_CHARSET_MAP;
        static {
            LOCALE_TO_CHARSET_MAP = new Hashtable<>();
            LOCALE_TO_CHARSET_MAP.put("ar", "ISO-8859-6");
            LOCALE_TO_CHARSET_MAP.put("be", "ISO-8859-5");
            LOCALE_TO_CHARSET_MAP.put("bg", "ISO-8859-5");
            LOCALE_TO_CHARSET_MAP.put("ca", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("cs", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("da", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("de", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("el", "ISO-8859-7");
            LOCALE_TO_CHARSET_MAP.put("en", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("es", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("et", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("fi", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("fr", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("hr", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("hu", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("is", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("it", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("iw", "ISO-8859-8");
            LOCALE_TO_CHARSET_MAP.put("ja", "Shift_JIS");
            LOCALE_TO_CHARSET_MAP.put("ko", "EUC-KR");
            LOCALE_TO_CHARSET_MAP.put("lt", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("lv", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("mk", "ISO-8859-5");
            LOCALE_TO_CHARSET_MAP.put("nl", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("no", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("pl", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("pt", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("ro", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("ru", "ISO-8859-5");
            LOCALE_TO_CHARSET_MAP.put("sh", "ISO-8859-5");
            LOCALE_TO_CHARSET_MAP.put("sk", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("sl", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("sq", "ISO-8859-2");
            LOCALE_TO_CHARSET_MAP.put("sr", "ISO-8859-5");
            LOCALE_TO_CHARSET_MAP.put("sv", "ISO-8859-1");
            LOCALE_TO_CHARSET_MAP.put("tr", "ISO-8859-9");
            LOCALE_TO_CHARSET_MAP.put("uk", "ISO-8859-5");
            LOCALE_TO_CHARSET_MAP.put("zh", "GB2312");
            LOCALE_TO_CHARSET_MAP.put("zh_TW", "Big5");
        }

        public static String getCharset(Locale locale) {

            String charset =  LOCALE_TO_CHARSET_MAP.get(locale.toString());
            if (charset != null) { 
                return charset;
            }

            charset = LOCALE_TO_CHARSET_MAP.get(locale.getLanguage());
            return charset;  
        }

    }

}
