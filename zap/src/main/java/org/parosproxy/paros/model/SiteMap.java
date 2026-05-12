package org.parosproxy.paros.model;

import java.awt.EventQueue;
import java.security.InvalidParameterException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;
import org.apache.commons.httpclient.URI;
import org.apache.commons.httpclient.URIException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.parosproxy.paros.Constant;
import org.parosproxy.paros.db.DatabaseException;
import org.parosproxy.paros.network.HttpHeader;
import org.parosproxy.paros.network.HttpMalformedHeaderException;
import org.parosproxy.paros.network.HttpMessage;
import org.parosproxy.paros.network.HttpRequestHeader;
import org.parosproxy.paros.network.HttpStatusCode;
import org.parosproxy.paros.view.View;
import org.zaproxy.zap.ZAP;
import org.zaproxy.zap.eventBus.Event;
import org.zaproxy.zap.model.SessionStructure;
import org.zaproxy.zap.model.Target;
import org.zaproxy.zap.view.SiteTreeFilter;

@SuppressWarnings("serial")
public class SiteMap extends SortedTreeModel {

    private static final long serialVersionUID = 2311091007687218751L;

    private enum EventType {
        ADD,
        REMOVE
    }

    private final Map<Integer, SiteNode> hrefMap;

    private Model model = null;

    private SiteTreeFilter filter = null;

    private static final Logger LOGGER = LogManager.getLogger(SiteMap.class);

    public static SiteMap createTree(Model model) {
        SiteMap siteMap = new SiteMap(null, model);
        SiteNode root = new SiteNode(siteMap, -1, Constant.messages.getString("tab.sites"));
        siteMap.setRoot(root);
        return siteMap;
    }

    public SiteMap(SiteNode root, Model model) {
        super(root);
        this.model = model;
        this.hrefMap = new HashMap<>();
    }

    public synchronized HttpMessage pollPath(HttpMessage msg) {
        SiteNode resultNode = null;
        URI uri = msg.getRequestHeader().getURI();

        SiteNode parent = getRoot();
        String folder;

        try {
            String host = SessionStructure.getHostName(uri);

            parent = findChild(parent, host);
            if (parent == null) {
                return null;
            }
            List<String> path = SessionStructure.getTreePath(model, msg);
            if (path.isEmpty()) {

                resultNode = parent;
            }
            for (int i = 0; i < path.size(); i++) {
                folder = path.get(i);
                if (folder != null && !folder.equals("")) {
                    if (i == path.size() - 1) {
                        String leafName = SessionStructure.getLeafName(model, folder, msg);
                        resultNode = findChild(parent, leafName);
                    } else {
                        parent = findChild(parent, folder);
                        if (parent == null) {
                            return null;
                        }
                    }
                }
            }
        } catch (URIException e) {

            LOGGER.error(e.getMessage(), e);
        }

        if (resultNode == null || resultNode.getHistoryReference() == null) {
            return null;
        }

        HttpMessage nodeMsg = null;
        try {
            nodeMsg = resultNode.getHistoryReference().getHttpMessage();
        } catch (Exception e) {

            LOGGER.error(e.getMessage(), e);
        }
        return nodeMsg;
    }

    public SiteNode findNode(HttpMessage msg) {
        return this.findNode(msg, false);
    }

    public synchronized SiteNode findNode(HttpMessage msg, boolean matchStructural) {
        if (Constant.isLowMemoryOptionSet()) {
            throw new InvalidParameterException(
                    "SiteMap should not be accessed when the low memory option is set");
        }
        if (msg == null) {
            return null;
        }
        SiteNode resultNode = null;
        URI uri = msg.getRequestHeader().getURI();

        SiteNode parent = getRoot();
        String folder = "";

        try {
            String host = SessionStructure.getHostName(uri);

            parent = findChild(parent, host);
            if (parent == null) {
                return null;
            }

            List<String> path = SessionStructure.getTreePath(model, msg);
            if (path.isEmpty()) {

                resultNode = parent;
            }
            for (int i = 0; i < path.size(); i++) {
                folder = path.get(i);
                if (folder != null && !folder.equals("")) {
                    if (i == path.size() - 1) {
                        if (matchStructural) {
                            resultNode = findChild(parent, folder);
                        } else {
                            String leafName = SessionStructure.getLeafName(model, folder, msg);
                            resultNode = findChild(parent, leafName);
                        }
                    } else {
                        parent = findChild(parent, folder);
                        if (parent == null) {
                            return null;
                        }
                    }
                }
            }
        } catch (URIException e) {
            LOGGER.error(e.getMessage(), e);
        }

        return resultNode;
    }

    public synchronized SiteNode findNode(URI uri) {

        SiteNode node = this.findNode(uri, null, null);
        if (node != null) {
            return node;
        }
        return this.findNode(uri, "GET", null);
    }

    public synchronized SiteNode findNode(URI uri, String method, String postData) {
        if (Constant.isLowMemoryOptionSet()) {
            throw new InvalidParameterException(
                    "SiteMap should not be accessed when the low memory option is set");
        }
        SiteNode resultNode = null;
        String folder = "";

        try {
            String host = SessionStructure.getHostName(uri);

            resultNode = findChild(getRoot(), host);
            if (resultNode == null) {
                return null;
            }

            List<String> path = SessionStructure.getTreePath(model, uri);
            for (int i = 0; i < path.size(); i++) {
                folder = path.get(i);

                if (folder != null && !folder.equals("")) {
                    if (method != null && i == path.size() - 1) {
                        String leafName =
                                SessionStructure.getLeafName(model, folder, uri, method, postData);
                        resultNode = findChild(resultNode, leafName);
                    } else {
                        resultNode = findChild(resultNode, folder);
                        if (resultNode == null) {
                            return null;
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }

        return resultNode;
    }

    public synchronized SiteNode findClosestParent(HttpMessage msg) {
        if (msg == null) {
            return null;
        }
        return this.findClosestParent(msg.getRequestHeader().getURI());
    }

    public synchronized SiteNode findClosestParent(URI uri) {
        if (uri == null) {
            return null;
        }
        SiteNode lastParent = null;
        SiteNode parent = getRoot();
        String folder = "";

        try {
            String host = SessionStructure.getHostName(uri);

            parent = findChild(parent, host);
            if (parent == null) {
                return null;
            }
            lastParent = parent;

            List<String> path = SessionStructure.getTreePath(model, uri);
            for (int i = 0; i < path.size(); i++) {
                folder = path.get(i);
                if (folder != null && !folder.equals("")) {
                    if (i == path.size() - 1) {
                        lastParent = parent;
                    } else {
                        parent = findChild(parent, folder);
                        if (parent == null) {
                            break;
                        }
                        lastParent = parent;
                    }
                }
            }
        } catch (URIException e) {
            LOGGER.error(e.getMessage(), e);
        }

        return lastParent;
    }

    public synchronized SiteNode addPath(HistoryReference ref) {
        if (Constant.isLowMemoryOptionSet()) {
            throw new InvalidParameterException(
                    "SiteMap should not be accessed when the low memory option is set");
        }

        if (isReferenceCached(ref)) {
            return hrefMap.get(ref.getHistoryId());
        }

        HttpMessage msg = null;
        try {
            msg = ref.getHttpMessage();
        } catch (Exception e) {

            LOGGER.error(e.getMessage(), e);
            return null;
        }

        return addPath(ref, msg);
    }

    public SiteNode addPath(HistoryReference ref, HttpMessage msg) {
        return this.addPath(ref, msg, false);
    }

    public SiteNode addPath(HistoryReference ref, HttpMessage msg, boolean newOnly) {
        if (Constant.isLowMemoryOptionSet()) {
            throw new InvalidParameterException(
                    "SiteMap should not be accessed when the low memory option is set");
        }

        if (View.isInitialised() && Constant.isDevMode() && !EventQueue.isDispatchThread()) {

            LOGGER.error(
                    "SiteMap.addPath not on EDT {}",
                    Thread.currentThread().getName(),
                    new Exception());
        }

        if (isReferenceCached(ref)) {
            return hrefMap.get(ref.getHistoryId());
        }

        URI uri = msg.getRequestHeader().getURI();
        LOGGER.debug("addPath {}", uri);

        SiteNode parent = getRoot();
        SiteNode leaf = null;
        String folder = "";
        boolean isNew = false;

        try {

            String host = SessionStructure.getHostName(uri);

            parent = findAndAddChild(parent, host, ref, msg);

            List<String> path = SessionStructure.getTreePath(model, msg);
            for (int i = 0; i < path.size(); i++) {
                folder = path.get(i);
                if (folder != null && !folder.equals("")) {
                    if (newOnly) {

                        String leafName = SessionStructure.getLeafName(model, folder, msg);
                        isNew = (findChild(parent, leafName) == null);
                    }
                    if (i == path.size() - 1) {
                        leaf = findAndAddLeaf(parent, folder, ref, msg);
                        ref.setSiteNode(leaf);
                    } else {
                        parent = findAndAddChild(parent, folder, ref, msg);
                    }
                }
            }
            if (leaf == null) {

                parent.setHistoryReference(ref);
                leaf = parent;
            }

        } catch (Exception e) {

            LOGGER.error("Exception adding {} {}", uri, e.getMessage(), e);
        }

        hrefMap.putIfAbsent(ref.getHistoryId(), leaf);

        if (!newOnly || isNew) {
            return leaf;
        }
        return null;
    }

    private boolean isReferenceCached(HistoryReference ref) {

        return false;
    }

    private SiteNode findAndAddChild(
            SiteNode parent, String nodeName, HistoryReference baseRef, HttpMessage baseMsg)
            throws URIException,
                    HttpMalformedHeaderException,
                    NullPointerException,
                    DatabaseException {
        LOGGER.debug("findAndAddChild {} / {}", parent.getNodeName(), nodeName);
        if (isReferenceCached(baseRef)) {
            return hrefMap.get(baseRef.getHistoryId());
        }
        SiteNode result = findChild(parent, nodeName);
        if (result == null) {
            SiteNode newNode = null;
            if (!baseRef.getCustomIcons().isEmpty()) {
                newNode = new SiteNode(this, baseRef.getHistoryType(), nodeName);
                newNode.setCustomIcons(baseRef.getCustomIcons(), baseRef.getClearIfManual());
            } else {
                newNode = new SiteNode(this, baseRef.getHistoryType(), nodeName);
            }

            int pos = parent.getChildCount();
            for (int i = 0; i < parent.getChildCount(); i++) {
                if (((SiteNode) parent.getChildAt(i)).isParentOf(nodeName)) {
                    pos = i;
                    break;
                }
            }

            result = newNode;
            result.setHistoryReference(
                    createReference(createTreeNodePath(parent, newNode), baseRef, baseMsg));

            insertNodeInto(newNode, parent, pos);

            newNode.setIncludedInScope(model.getSession().isIncludedInScope(newNode), true);
            newNode.setExcludedFromScope(model.getSession().isExcludedFromScope(newNode), true);
            hrefMap.put(result.getHistoryReference().getHistoryId(), result);

            applyFilter(newNode);
            handleEvent(
                    parent,
                    result,
                    EventType.ADD,
                    getAddEventParameters(HistoryReference.TYPE_TEMPORARY, baseMsg));
        }

        if (baseRef.getSiteNode() == null) {
            baseRef.setSiteNode(result);
        }
        return result;
    }

    private static TreeNode[] createTreeNodePath(SiteNode parent, SiteNode child) {
        TreeNode[] parentPath = parent.getPath();
        TreeNode[] path = new TreeNode[parentPath.length + 1];
        System.arraycopy(parentPath, 0, path, 0, parentPath.length);
        path[path.length - 1] = child;
        return path;
    }

    private SiteNode findChild(SiteNode parent, String nodeName) {

        LOGGER.debug("findChild {} / {}", parent.getNodeName(), nodeName);

        for (int i = 0; i < parent.getChildCount(); i++) {
            SiteNode child = (SiteNode) parent.getChildAt(i);
            if (child.getNodeName().equals(nodeName)) {
                return child;
            }
        }
        return null;
    }

    private SiteNode findAndAddLeaf(
            SiteNode parent, String nodeName, HistoryReference ref, HttpMessage msg) {

        LOGGER.debug("findAndAddLeaf {} / {}", parent.getNodeName(), nodeName);

        String leafName = SessionStructure.getLeafName(model, nodeName, msg);
        SiteNode node = findChild(parent, leafName);
        if (node == null) {
            node = new SiteNode(this, ref.getHistoryType(), leafName, nodeName);
            if (!ref.getCustomIcons().isEmpty()) {
                node.setCustomIcons(ref.getCustomIcons(), ref.getClearIfManual());
            }
            node.setHistoryReference(ref);

            hrefMap.put(ref.getHistoryId(), node);

            int pos = parent.getChildCount();
            for (int i = 0; i < parent.getChildCount(); i++) {
                if (((SiteNode) parent.getChildAt(i)).isParentOf(nodeName)) {
                    pos = i;
                    break;
                }
            }

            if (ref.getSiteNode() == null) {
                ref.setSiteNode(node);
            }

            insertNodeInto(node, parent, pos);

            node.setIncludedInScope(model.getSession().isIncludedInScope(node), true);
            node.setExcludedFromScope(model.getSession().isExcludedFromScope(node), true);

            this.applyFilter(node);

            handleEvent(
                    parent, node, EventType.ADD, getAddEventParameters(ref.getHistoryType(), msg));
        } else if (hrefMap.get(ref.getHistoryId()) != node) {

            if (msg.getResponseHeader().getStatusCode() == HttpStatusCode.OK
                    || msg.getResponseHeader().getStatusCode()
                            == node.getHistoryReference().getStatusCode()) {
                node.setHistoryReference(ref);
                ref.setSiteNode(node);
            } else {
                node.getPastHistoryReference().add(ref);
                ref.setSiteNode(node);
            }
            hrefMap.put(ref.getHistoryId(), node);
        }
        return node;
    }

    private Map<String, String> getAddEventParameters(int hrefType, HttpMessage msg) {
        if (hrefType != HistoryReference.TYPE_TEMPORARY) {
            String contentType = msg.getResponseHeader().getNormalisedContentTypeValue();
            if (contentType != null) {
                return Map.of("contentType", contentType);
            }
        }
        return Map.of();
    }

    public HistoryReference createReference(
            SiteNode node, HistoryReference baseRef, HttpMessage base)
            throws HttpMalformedHeaderException,
                    DatabaseException,
                    URIException,
                    NullPointerException {
        return createReference(node.getPath(), baseRef, base);
    }

    private HistoryReference createReference(
            TreeNode[] path, HistoryReference baseRef, HttpMessage base)
            throws HttpMalformedHeaderException,
                    DatabaseException,
                    URIException,
                    NullPointerException {
        StringBuilder sb = new StringBuilder();
        String nodeName;
        String uriPath = baseRef.getURI().getPath();
        if (uriPath == null) {
            uriPath = "";
        }
        String[] origPath = uriPath.split("/");
        for (int i = 1; i < path.length; i++) {

            nodeName = ((SiteNode) path[i]).getNodeName();
            if (((SiteNode) path[i]).isDataDriven()) {

                if (origPath.length > i - 1) {
                    LOGGER.debug(
                            "Replace Data Driven element {} with {}", nodeName, origPath[i - 1]);
                    sb.append(origPath[i - 1]);
                } else {
                    LOGGER.error(
                            "Failed to determine original node name for element {} {} original request: {}",
                            i,
                            nodeName,
                            baseRef.getURI());
                    sb.append(nodeName);
                }
            } else {
                sb.append(nodeName);
            }
            if (i < path.length - 1) {
                sb.append('/');
            }
        }
        HttpMessage newMsg = base.cloneRequest();

        URI uri = new URI(sb.toString(), false);
        newMsg.getRequestHeader().setURI(uri);
        newMsg.getRequestHeader().setMethod(HttpRequestHeader.GET);
        newMsg.getRequestBody().setBody("");
        newMsg.getRequestHeader().setHeader(HttpHeader.CONTENT_TYPE, null);
        newMsg.getRequestHeader().setHeader(HttpHeader.CONTENT_LENGTH, null);

        HistoryReference historyRef =
                new HistoryReference(model.getSession(), HistoryReference.TYPE_TEMPORARY, newMsg);

        return historyRef;
    }

    public SiteNode getSiteNode(int href) {
        return hrefMap.get(href);
    }

    public void removeHistoryReference(int historyId) {
        hrefMap.remove(historyId);
    }

    public void setFilter(SiteTreeFilter filter) {
        this.filter = filter;
        SiteNode root = getRoot();
        setFilter(filter, root);

        root.setFiltered(false);
    }

    private boolean setFilter(SiteTreeFilter filter, SiteNode node) {
        boolean filtered = !filter.matches(node);
        for (int i = 0; i < node.getChildCount(); i++) {
            if (!setFilter(filter, (SiteNode) node.getChildAt(i))) {

                filtered = false;
            }
        }
        node.setFiltered(filtered);
        return filtered;
    }

    public void clearFilter() {
        this.filter = null;
        clearFilter(getRoot());
    }

    private void clearFilter(SiteNode node) {
        node.setFiltered(false);
        for (int i = 0; i < node.getChildCount(); i++) {
            clearFilter((SiteNode) node.getChildAt(i));
        }
    }

    protected void applyFilter(SiteNode node) {
        if (filter != null) {
            boolean filtered = this.setFilter(filter, node);
            SiteNode parent = node.getParent();
            if (parent != null && !filtered && parent.isFiltered()) {

                this.clearParentFilter(parent);
            }
        } else {
            node.setFiltered(false);
        }
    }

    private void clearParentFilter(SiteNode parent) {
        if (parent != null) {
            parent.setFiltered(false);
            clearParentFilter(parent.getParent());
        }
    }

    @Override
    public void removeNodeFromParent(MutableTreeNode node) {
        SiteNode parent = (SiteNode) node.getParent();
        super.removeNodeFromParent(node);
        handleEvent(parent, (SiteNode) node, EventType.REMOVE, Map.of());
    }

    private void handleEvent(
            SiteNode parent, SiteNode node, EventType eventType, Map<String, String> parameters) {
        switch (eventType) {
            case ADD:
                publishEvent(SiteMapEventPublisher.SITE_NODE_ADDED_EVENT, node, parameters);
                if (parent == getRoot()) {
                    publishEvent(SiteMapEventPublisher.SITE_ADDED_EVENT, node, parameters);
                }
                break;
            case REMOVE:
                publishEvent(SiteMapEventPublisher.SITE_NODE_REMOVED_EVENT, node, parameters);
                if (parent == getRoot()) {
                    publishEvent(SiteMapEventPublisher.SITE_REMOVED_EVENT, node, parameters);
                }
        }
    }

    private static void publishEvent(String event, SiteNode node, Map<String, String> parameters) {
        ZAP.getEventBus()
                .publishSyncEvent(
                        SiteMapEventPublisher.getPublisher(),
                        new Event(
                                SiteMapEventPublisher.getPublisher(),
                                event,
                                new Target(node),
                                parameters));
    }

    @Override
    public SiteNode getRoot() {
        return (SiteNode) this.root;
    }
}

@SuppressWarnings("serial")
class SortedTreeModel extends DefaultTreeModel {

    private static final long serialVersionUID = 4130060741120936997L;
    private Comparator<SiteNode> comparator;

    public SortedTreeModel(TreeNode node, SiteNodeStringComparator siteNodeStringComparator) {
        super(node);
        this.comparator = siteNodeStringComparator;
    }

    public SortedTreeModel(TreeNode node) {
        super(node);
        this.comparator = new SiteNodeStringComparator();
    }

    public SortedTreeModel(
            TreeNode node, boolean asksAllowsChildren, Comparator<SiteNode> aComparator) {
        super(node, asksAllowsChildren);
        this.comparator = aComparator;
    }

    public void insertNodeInto(SiteNode child, SiteNode parent) {
        int index = findIndexFor(child, parent);
        super.insertNodeInto(child, parent, index);
    }

    public void insertNodeInto(SiteNode child, SiteNode parent, int i) {

        insertNodeInto(child, parent);
    }

    private int findIndexFor(SiteNode child, SiteNode parent) {
        int childCount = parent.getChildCount();
        if (childCount == 0) {
            return 0;
        }
        if (childCount == 1) {
            return comparator.compare(child, (SiteNode) parent.getChildAt(0)) <= 0 ? 0 : 1;
        }
        return findIndexFor(child, parent, 0, childCount - 1);
    }

    private int findIndexFor(SiteNode child, SiteNode parent, int idx1, int idx2) {
        if (idx1 == idx2) {
            return comparator.compare(child, (SiteNode) parent.getChildAt(idx1)) <= 0
                    ? idx1
                    : idx1 + 1;
        }
        int half = (idx1 + idx2) / 2;
        if (comparator.compare(child, (SiteNode) parent.getChildAt(half)) <= 0) {
            return findIndexFor(child, parent, idx1, half);
        }
        return findIndexFor(child, parent, half + 1, idx2);
    }
}
