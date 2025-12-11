package com.google.zxing.client.result;

/* loaded from: classes.dex */
public final class URIParsedResult extends ParsedResult {
    private final String title;
    private final String uri;

    public URIParsedResult(String uri, String title) {
        super(ParsedResultType.URI);
        this.uri = massageURI(uri);
        this.title = title;
    }

    public String getURI() {
        return this.uri;
    }

    public String getTitle() {
        return this.title;
    }

    public boolean isPossiblyMaliciousURI() {
        return containsUser();
    }

    private boolean containsUser() {
        int hostStart = this.uri.indexOf(58);
        int hostStart2 = hostStart + 1;
        int uriLength = this.uri.length();
        while (hostStart2 < uriLength && this.uri.charAt(hostStart2) == '/') {
            hostStart2++;
        }
        int hostEnd = this.uri.indexOf(47, hostStart2);
        if (hostEnd < 0) {
            hostEnd = uriLength;
        }
        int at = this.uri.indexOf(64, hostStart2);
        return at >= hostStart2 && at < hostEnd;
    }

    @Override // com.google.zxing.client.result.ParsedResult
    public String getDisplayResult() {
        StringBuffer result = new StringBuffer(30);
        maybeAppend(this.title, result);
        maybeAppend(this.uri, result);
        return result.toString();
    }

    private static String massageURI(String uri) {
        String uri2 = uri.trim();
        int protocolEnd = uri2.indexOf(58);
        if (protocolEnd < 0) {
            return new StringBuffer().append("http://").append(uri2).toString();
        }
        if (isColonFollowedByPortNumber(uri2, protocolEnd)) {
            return new StringBuffer().append("http://").append(uri2).toString();
        }
        return new StringBuffer().append(uri2.substring(0, protocolEnd).toLowerCase()).append(uri2.substring(protocolEnd)).toString();
    }

    private static boolean isColonFollowedByPortNumber(String uri, int protocolEnd) {
        int nextSlash = uri.indexOf(47, protocolEnd + 1);
        if (nextSlash < 0) {
            nextSlash = uri.length();
        }
        if (nextSlash <= protocolEnd + 1) {
            return false;
        }
        for (int x = protocolEnd + 1; x < nextSlash; x++) {
            if (uri.charAt(x) < '0' || uri.charAt(x) > '9') {
                return false;
            }
        }
        return true;
    }
}
