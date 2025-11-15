package classes;

import android.os.AsyncTask;
// Видалені імпорти, пов'язані з парсингом (XmlPullParser, XmlPullParserFactory)
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * Handles asynchronous data loading (networking) and delegates parsing to the Parser class.
 * Extends AsyncTask for performing network operations off the main thread.
 */
public class DataLoader extends AsyncTask<String, Void, List<String>> {

    /**
     * Interface for communicating data loading results back to the caller (e.g., an Activity).
     */
    public interface OnDataLoadedListener {
        void onDataLoaded(List<String> data);
        void onError();
    }

    private OnDataLoadedListener listener;

    /**
     * Constructor.
     * @param listener The object to notify upon completion or error.
     */
    public DataLoader(OnDataLoadedListener listener) {
        this.listener = listener;
    }

    /**
     * Performs network request and delegates data fetching and parsing on a background thread.
     * @param urls The URL string to fetch data from.
     * @return A List of formatted currency strings or null if an error occurs.
     */
    @Override
    protected List<String> doInBackground(String... urls) {
        if (urls == null || urls.length == 0) {
            return null;
        }
        InputStream stream = null;
        try {
            // 1. Networking (Fetching the stream)
            URL url = new URL(urls[0]);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setReadTimeout(10000);
            connection.setConnectTimeout(15000);
            connection.setRequestMethod("GET");
            connection.setDoInput(true);
            connection.connect();
            stream = connection.getInputStream();

            // 2. Parsing (Delegating to the separate class)
            // Create an instance of the Parser and call its parse method
            Parser parser = new Parser();
            return parser.parse(stream);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            // Ensure the stream is closed regardless of success or failure
            if (stream != null) {
                try {
                    stream.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Executes on the main thread after doInBackground completes.
     * Communicates the result back to the listener.
     * @param data The list of currency strings or null.
     */
    @Override
    protected void onPostExecute(List<String> data) {
        super.onPostExecute(data);
        if (data != null && !data.isEmpty()) {
            listener.onDataLoaded(data);
        } else {
            listener.onError();
        }
    }
}