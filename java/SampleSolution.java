import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SampleSolution {

    static void httpGetParallel(List<String> urls, Consumer<List<String>> callback) {
        if (urls.isEmpty()) {
            callback.accept(List.of());
            return;
        };

        var responses = new String[urls.size()]; // Pre-size the response array.
        int[] numOutstandingBox = {0}; // "Box" the integer in an array so lambdas to mutate it.

        for (int i = 0; i < urls.size(); i++) {
            final int index = i;
            numOutstandingBox[0]++;
            httpGet(urls.get(i), r -> {
                // As we get each response, save it in the appropriate array slot.
                responses[index] = r;
                numOutstandingBox[0]--;
                // If this was the last outstanding request, we're done.
                if (numOutstandingBox[0] == 0) {
                    callback.accept(List.of(responses));
                }
            });
        }
    }

    static void httpGetSerial(List<String> urls, Consumer<List<String>> callback) {
        var responses = new ArrayList<String>();

        var startNext = new Runnable() {
            public void run() {
                int i = responses.size();
                if (i < urls.size()) {
                    httpGet(urls.get(i), r -> {
                        responses.add(r);
                        run();
                    });
                } else {
                    callback.accept(responses);
                }
            }
        };

        startNext.run();
    }

    // Stub - in actual use, this comes from Main.java
    static void httpGet(String url, Consumer<String> callback) {
        throw new AssertionError("This is just a sample solution file");
    }
}
