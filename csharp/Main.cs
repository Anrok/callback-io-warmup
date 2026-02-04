#:property PublishAot=false

using System;
using System.Collections.Generic;
using System.Net.Http;
using System.Text.Encodings.Web;
using System.Text.Json;
using System.Threading;

/*
    (Requires .NET 9.0 or higher.)

    1. 'HttpGet' is provided for you. Do not change that code.
    2. You have to implement 'HttpGetParallel' and 'HttpGetSerial'
       using 'HttpGet'.
    3. Do everything with non-blocking, callback-style I/O. Do not use
       async/await, Task.Wait(), Task.Result, or other blocking constructs.

    Expected results after implementing 'HttpGetParallel':

        $ dotnet Main.cs parallel
        [12:23:03.4] Testing HttpGetParallel...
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

    Expected results after implementing 'HttpGetSerial':

        $ dotnet Main.cs serial
        [12:23:23.3] Testing HttpGetSerial...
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
class Program
{
    // This method should initiate parallel HTTP GET requests for all URLs in
    // the 'urls' list. After all requests are complete, call 'callback' with
    // a list of response bodies, matching the order of the 'urls' list.
    static void HttpGetParallel(List<string> urls, Action<List<string>> callback)
    {
        // - You have to write this code.
        // - You can use 'HttpGet', but don't use async/await, Task.Wait(),
        //   Task.Result, or other blocking constructs.
        // - It is a non-blocking method, so it should return soon after kicking
        //   things off.
        throw new Exception("todo");
    }

    // This method should make HTTP GET requests for the URLs in the 'urls'
    // list one at a time. After the last request is complete, call 'callback'
    // with a list of response bodies, matching the order of the 'urls' list.
    static void HttpGetSerial(List<string> urls, Action<List<string>> callback)
    {
        // - You have to write this code.
        // - You can use 'HttpGet', but don't use async/await, Task.Wait(),
        //   Task.Result, or other blocking constructs.
        // - It is a non-blocking method, so it should return soon after kicking
        //   things off.
        throw new Exception("todo");
    }

    // ---------------------------------------------------------------------------------
    // Don't change anything below this.

    // A callback-style method to make an HTTP GET request. This method does not
    // block -- it will return after starting the HTTP request, but will not wait
    // for it to finish. When the request is complete, your passed-in 'callback'
    // will be called with the response body text. For simplicity, we're ignoring errors.
    //
    // Example (single HTTP request):
    //     HttpGet("https://example.org/", response => {
    //         Console.WriteLine($"Got response: {Quote(response)}");
    //     });
    //
    // Example (two HTTP requests, one after another):
    //     HttpGet("https://example.org/", response1 => {
    //         Console.WriteLine($"Got first response: {Quote(response1)}");
    //         var targetUrl = ExtractFirstLink(response1);
    //         HttpGet(targetUrl, response2 => {
    //             Console.WriteLine($"Got second response: {Quote(response2)}");
    //         });
    //     });
    static void HttpGet(string url, Action<string> callback)
    {
        Log($"HTTP start {Quote(url)}");
        // Use a thread to simulate a callback-style API. This is just an internal
        // implementation detail of 'HttpGet'. In this exercise, you should do
        // everything with callbacks. Do not use async/await or blocking constructs.
        new Thread(() =>
        {
            var body = HttpClientInstance.GetStringAsync(url).Result;
            var truncated = body.Substring(0, Math.Min(20, body.Length));
            lock (CallbackLock)
            {
                Log($"HTTP finish {Quote(url)} -> {Quote(truncated)}");
                callback(truncated);
            }
        }).Start();
    }

    static void Log(string message)
    {
        var time = DateTime.Now.ToString("HH:mm:ss.f");
        Console.WriteLine($"[{time}] {message}");
    }

    static string Quote(string s)
    {
        return JsonSerializer.Serialize(s, JsonOptions);
    }

    private static readonly object CallbackLock = new object();
    private static readonly HttpClient HttpClientInstance = new HttpClient();

    static void Main(string[] args)
    {
        if (args.Length != 1)
        {
            Console.WriteLine($"Expecting exactly one argument, got: {args.Length}");
            Environment.Exit(1);
        }
        var mode = args[0];

        // httpbin.org provides several convenient test endpoints. We're using
        // httpbin.org/delay/N, which just waits N seconds before responding.
        var urls = new List<string>
        {
            "https://httpbin.org/delay/1",
            "https://httpbin.org/delay/2",
            "https://httpbin.org/delay/1"
        };

        Action<List<string>> logResponses = responses =>
        {
            Log("Got responses: " + ToJsonMultiline(responses));
        };

        lock (CallbackLock)
        {
            if (mode == "parallel")
            {
                Log("Testing HttpGetParallel...");
                HttpGetParallel(urls, logResponses);
            }
            else if (mode == "serial")
            {
                Log("Testing HttpGetSerial...");
                HttpGetSerial(urls, logResponses);
            }
            else
            {
                Console.WriteLine($"Expecting \"serial\" or \"parallel\", got {Quote(mode)}");
                Environment.Exit(1);
            }
        }
    }

    static string ToJsonMultiline(object o)
    {
        return JsonSerializer.Serialize(o, JsonOptionsMultiline);
    }

    private static readonly JsonSerializerOptions JsonOptions = new JsonSerializerOptions
    {
        Encoder = JavaScriptEncoder.UnsafeRelaxedJsonEscaping
    };

    private static readonly JsonSerializerOptions JsonOptionsMultiline = new JsonSerializerOptions(JsonOptions)
    {
        WriteIndented = true,
        IndentSize = 4,
    };
}
