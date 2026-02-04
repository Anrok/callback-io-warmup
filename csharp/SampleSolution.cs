using System;
using System.Collections.Generic;

class SampleSolution
{
    static void HttpGetParallel(List<string> urls, Action<List<string>> callback)
    {
        if (urls.Count == 0) { callback(new List<string>()); return; }

        var responses = new string[urls.Count]; // Pre-size the response array.
        var numOutstanding = 0;

        for (int i = 0; i < urls.Count; i++)
        {
            var index = i; // Capture for closure.
            numOutstanding++;
            HttpGet(urls[i], r =>
            {
                // As we get each response, save it in the appropriate array slot.
                responses[index] = r;
                numOutstanding--;
                // If this was the last outstanding request, we're done.
                if (numOutstanding == 0)
                {
                    callback(new List<string>(responses));
                }
            });
        }
    }

    static void HttpGetSerial(List<string> urls, Action<List<string>> callback)
    {
        var responses = new List<string>();

        void StartNext()
        {
            var i = responses.Count;
            if (i < urls.Count)
            {
                HttpGet(urls[i], r =>
                {
                    responses.Add(r);
                    StartNext();
                });
            }
            else
            {
                callback(responses);
            }
        }

        StartNext();
    }

    // Stub - in actual use, this comes from Main.cs
    static void HttpGet(string url, Action<string> callback)
    {
        throw new Exception("This is just a sample solution file");
    }
}
