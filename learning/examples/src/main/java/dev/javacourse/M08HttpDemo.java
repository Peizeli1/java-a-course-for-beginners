package dev.javacourse;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

/** 第 29～32 课：离线构建 HTTP 请求与流式校验和。 */
public final class M08HttpDemo {
    private M08HttpDemo() {
    }

    public static HttpRequest booksRequest(String baseUri) {
        URI uri = URI.create(baseUri);
        if (!"https".equals(uri.getScheme())
                && !("http".equals(uri.getScheme()) && "localhost".equals(uri.getHost()))) {
            throw new IllegalArgumentException("只允许 HTTPS 或本地实验地址");
        }
        return HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(2))
                .header("Accept", "application/json")
                .GET()
                .build();
    }

    static String checksum(java.io.InputStream input) throws java.io.IOException {
        try (input) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("JDK 缺少 SHA-256", error);
        }
    }

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(1))
                .build();
        HttpRequest request = booksRequest("https://example.test/books?title=Java");
        System.out.println("method=" + request.method() + ", uri=" + request.uri());
        System.out.println("timeout=" + request.timeout().orElseThrow());
        System.out.println("client=" + client.version());
        System.out.println("checksum=" + checksum(new java.io.ByteArrayInputStream("Java".getBytes(StandardCharsets.UTF_8))));
        // 示例网络默认不调用真实服务；使用本地可控服务时才执行 client.send。
    }
}
