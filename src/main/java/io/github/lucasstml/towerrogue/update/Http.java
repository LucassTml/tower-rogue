package io.github.lucasstml.towerrogue.update;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Set;

/**
 * Downloads from GitHub: https only, and redirects are followed by hand so that every hop is checked
 * against the list of hosts.
 *
 * <p>For tests, {@code -Dtowerrogue.update.base=http://127.0.0.1:<port>} replaces GitHub with a server
 * on this machine. Any other address in that property is ignored.
 */
final class Http {
    private static final Set<String> HOSTS = Set.of("github.com", "api.github.com",
            "objects.githubusercontent.com", "release-assets.githubusercontent.com");
    private static final int REDIRECTS = 5;

    /** The local test server, or null in real use. */
    private final URI test = testServer(System.getProperty("towerrogue.update.base"));

    static URI testServer(String text) {
        if (text == null) return null;
        try {
            URI u = new URI(text);
            boolean local = "http".equals(u.getScheme()) && "127.0.0.1".equals(u.getHost()) && u.getPort() > 0 && u.getUserInfo() == null;
            return local && (u.getPath().isEmpty() || u.getPath().equals("/")) ? u : null;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    boolean testing() {
        return test != null;
    }

    private URI address(String host, String path) {
        return test != null ? test.resolve(path) : URI.create("https://" + host + path);
    }

    private boolean allowed(URI u) {
        if (u.getHost() == null || u.getUserInfo() != null) return false;
        if (test != null) return u.getScheme().equals("http") && u.getHost().equals(test.getHost()) && u.getPort() == test.getPort();
        return u.getScheme().equals("https") && HOSTS.contains(u.getHost()) && (u.getPort() == -1 || u.getPort() == 443);
    }

    /** A small text, at most {@code limit} bytes. */
    String text(String host, String path, int limit) throws UpdateException {
        HttpURLConnection c = open(host, path);
        try (InputStream in = c.getInputStream()) {
            byte[] data = in.readNBytes(limit + 1);
            if (data.length > limit) throw new UpdateException("The server sent something unexpected.");
            return new String(data, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw offline(e);
        } finally {
            c.disconnect();
        }
    }

    /** Stores a file of exactly {@code size} bytes. */
    void download(String host, String path, Path file, long size, UpdateSource.Progress progress) throws UpdateException {
        HttpURLConnection c = open(host, path);
        try (InputStream in = c.getInputStream(); OutputStream out = Files.newOutputStream(file, StandardOpenOption.CREATE_NEW)) {
            byte[] buffer = new byte[65536];
            long done = 0;
            for (int n = in.read(buffer); n >= 0; n = in.read(buffer)) {
                done += n;
                if (done > size) break;
                out.write(buffer, 0, n);
                progress.at("Downloading", done / (double) size);
            }
            if (done != size) throw new UpdateException("The download came out damaged. Nothing was changed.");
        } catch (IOException e) {
            throw new UpdateException("The download broke off. Nothing was changed.", e);
        } finally {
            c.disconnect();
        }
    }

    private HttpURLConnection open(String host, String path) throws UpdateException {
        URI at = address(host, path);
        try {
            for (int hop = 0; hop <= REDIRECTS; hop++) {
                if (at.getScheme() == null || !allowed(at)) throw new UpdateException("The server pointed to an unknown address.");
                HttpURLConnection c = (HttpURLConnection) at.toURL().openConnection();
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(10_000);
                c.setReadTimeout(20_000);
                c.setUseCaches(false);
                c.setRequestProperty("User-Agent", "TwiceCursed");
                c.setRequestProperty("Accept", host.startsWith("api.") ? "application/vnd.github+json" : "*/*");
                int code = c.getResponseCode();
                if (code == 200) return c;
                String next = c.getHeaderField("Location");
                c.disconnect();
                // A private repository looks exactly like a missing one to visitors without a login.
                if (code == 404) throw UpdateException.answered("No update information: private, or nothing released yet.");
                if (code == 403 || code == 429) throw UpdateException.answered("GitHub wants a break. Try again later.");
                if (code < 300 || code > 399 || next == null) throw new UpdateException("The update server has a problem. Try again later.");
                at = at.resolve(new URI(next));
            }
        } catch (IOException e) {
            throw offline(e);
        } catch (URISyntaxException e) {
            throw new UpdateException("The server sent something unexpected.", e);
        }
        throw new UpdateException("The server sent something unexpected.");
    }

    private static UpdateException offline(IOException e) {
        return new UpdateException("Could not reach the update server.", e);
    }
}
