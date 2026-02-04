import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/*
    (Requires Java 21 or higher.)

    1. 'httpGet' is provided for you. Do not change that code.
    2. You have to implement 'httpGetParallel' and 'httpGetSerial'
       using 'httpGet'.
    3. Do everything with non-blocking, callback-style I/O. Do not use
       threads or futures directly.

    Expected results after implementing 'httpGetParallel':

        $ java Main.java parallel
        [12:23:03.4] Testing httpGetParallel...
        [12:23:03.4] HTTP start "https://httpbin.org/delay/1"
        [12:23:03.4] HTTP start "https://httpbin.org/delay/2"
        [12:23:03.4] HTTP start "https://httpbin.org/delay/1"
        [12:23:04.8] HTTP finish "https://httpbin.org/delay/1" -> "{\n  \"args\": {}, \n  \""
        [12:23:04.9] HTTP finish "https://httpbin.org/delay/1" -> "{\n  \"args\": {}, \n  \""
        [12:23:06.9] HTTP finish "https://httpbin.org/delay/2" -> "{\n  \"args\": {}, \n  \""
        [12:23:06.9] Got responses: [
            "{\n  \"args\": {}, \n  \"",
            "{\n  \"args\": {}, \n  \"",
            "{\n  \"args\": {}, \n  \""
        ]

    Expected results after implementing 'httpGetSerial':

        $ java Main.java serial
        [12:23:23.3] Testing httpGetSerial...
        [12:23:23.3] HTTP start "https://httpbin.org/delay/1"
        [12:23:24.7] HTTP finish "https://httpbin.org/delay/1" -> "{\n  \"args\": {}, \n  \""
        [12:23:24.7] HTTP start "https://httpbin.org/delay/2"
        [12:23:27.0] HTTP finish "https://httpbin.org/delay/2" -> "{\n  \"args\": {}, \n  \""
        [12:23:27.0] HTTP start "https://httpbin.org/delay/1"
        [12:23:28.4] HTTP finish "https://httpbin.org/delay/1" -> "{\n  \"args\": {}, \n  \""
        [12:23:28.4] Got responses: [
            "{\n  \"args\": {}, \n  \"",
            "{\n  \"args\": {}, \n  \"",
            "{\n  \"args\": {}, \n  \""
        ]

    (Your timestamps might be different.)
*/
public class Main {

    /**
     * This method should initiate parallel HTTP GET requests for all URLs in
     * the 'urls' list. After all requests are complete, call 'callback' with
     * a list of response bodies, matching the order of the 'urls' list.
     */
    static void httpGetParallel(List<String> urls, Consumer<List<String>> callback) {
        // - You have to write this code.
        // - You can use 'httpGet', but don't use threads or futures directly.
        // - It is a non-blocking method, so it should return soon after kicking
        //   things off.
        throw new AssertionError("todo");
    }

    /**
     * This method should make HTTP GET requests for the URLs in the 'urls'
     * list one at a time. After the last request is complete, call 'callback'
     * with a list of response bodies, matching the order of the 'urls' list.
     */
    static void httpGetSerial(List<String> urls, Consumer<List<String>> callback) {
        // - You have to write this code.
        // - You can use 'httpGet', but don't use threads or futures directly.
        // - It is a non-blocking method, so it should return soon after kicking
        //   things off.
        throw new AssertionError("todo");
    }

    // ---------------------------------------------------------------------------------
    // Don't change anything below this.

    /**
     * A callback-style method to make an HTTP GET request. This method does not
     * block -- it will return after starting the HTTP request, but will not wait
     * for it to finish. When the request is complete, your passed-in 'callback'
     * will be called with the response body text. For simplicity, we're ignoring errors.
     *
     * Example (single HTTP request):
     *     httpGet("https://example.org/", response -> {
     *         System.out.println("Got response: " + quote(response));
     *     });
     *
     * Example (two HTTP requests, one after another):
     *     httpGet("https://example.org/", response1 -> {
     *         System.out.println("Got first response: " + quote(response1));
     *         String targetUrl = extractFirstLink(response1);
     *         httpGet(targetUrl, response2 -> {
     *             System.out.println("Got second response: " + quote(response2));
     *         });
     *     });
     */
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    static void httpGet(String url, Consumer<String> callback) {
        log("HTTP start " + quote(url));
        // Use a thread to simulate a callback-style API. This is just an internal
        // implementation detail of 'httpGet'. In this exercise, you should do
        // everything with callbacks. Do not use threads or futures directly.
        Thread.ofPlatform().start(() -> {
            try {
                var request = HttpRequest.newBuilder(URI.create(url)).build();
                var body = httpClient.send(request, HttpResponse.BodyHandlers.ofString()).body();
                var truncated = body.substring(0, Math.min(20, body.length()));
                synchronized (callbackLock) {
                    log("HTTP finish " + quote(url) + " -> " + quote(truncated));
                    callback.accept(truncated);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private static void log(String message) {
        String time = LocalTime.now().format(TIME_FORMAT);
        System.out.println("[" + time + "] " + message);
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    private static final Object callbackLock = new Object();

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Expecting exactly one argument, got: " + args.length);
            System.exit(1);
        }
        String mode = args[0];

        // httpbin.org provides several convenient test endpoints. We're using
        // httpbin.org/delay/N, which just waits N seconds before responding.
        List<String> urls = List.of(
            "https://httpbin.org/delay/1",
            "https://httpbin.org/delay/2",
            "https://httpbin.org/delay/1"
        );

        Consumer<List<String>> logResponses = responses -> {
            log("Got responses: " + stringListToReadable(responses));
        };

        synchronized (callbackLock) {
            if (mode.equals("parallel")) {
                log("Testing httpGetParallel...");
                httpGetParallel(urls, logResponses);
            } else if (mode.equals("serial")) {
                log("Testing httpGetSerial...");
                httpGetSerial(urls, logResponses);
            } else {
                System.out.println("Expecting \"serial\" or \"parallel\", got " + quote(mode));
                System.exit(1);
            }
        }
    }

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.S");

    private static String stringListToReadable(List<String> list) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            sb.append("    ").append(quote(list.get(i)));
            if (i < list.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }
}
