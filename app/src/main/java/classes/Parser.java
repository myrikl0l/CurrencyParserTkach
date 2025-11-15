package classes;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class dedicated to parsing XML data from the floatrates API.
 */
public class Parser {

    /**
     * Parses the InputStream containing XML data into a list of formatted currency strings.
     * @param stream The InputStream from the network connection.
     * @return A List of formatted currency strings.
     * @throws Exception If parsing or stream operations fail.
     */
    public List<String> parse(InputStream stream) throws Exception {
        // Initialize parser setup
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(false);
        XmlPullParser parser = factory.newPullParser();
        parser.setInput(stream, null);

        List<String> currencies = new ArrayList<>();
        String currencyName = null;
        String currencyCode = null;
        String rate = null;
        String currentTag = null;

        int eventType = parser.getEventType();
        while (eventType != XmlPullParser.END_DOCUMENT) {
            switch (eventType) {
                case XmlPullParser.START_TAG:
                    currentTag = parser.getName();
                    if (currentTag.equalsIgnoreCase("item")) {
                        // Start of a new data block, reset variables
                        currencyName = null;
                        currencyCode = null;
                        rate = null;
                    }
                    break;

                case XmlPullParser.TEXT:
                    String text = parser.getText();
                    if (text == null || text.trim().isEmpty()) {
                        break;
                    }
                    // Assign text content to the corresponding variable based on the current tag
                    if ("targetName".equalsIgnoreCase(currentTag)) {
                        currencyName = text;
                    } else if ("targetCurrency".equalsIgnoreCase(currentTag)) {
                        currencyCode = text;
                    } else if ("exchangeRate".equalsIgnoreCase(currentTag)) {
                        rate = text;
                    }
                    break;

                case XmlPullParser.END_TAG:
                    if (parser.getName().equalsIgnoreCase("item")) {
                        // When the closing tag of the data block is reached, format and add the result
                        if (currencyName != null && currencyCode != null && rate != null) {
                            String formattedString = currencyName.trim() + " (" + currencyCode.trim() + "): " + rate.trim();
                            currencies.add(formattedString);
                        }
                    }
                    currentTag = null;
                    break;
            }
            eventType = parser.next();
        }
        // It's crucial to close the stream after parsing is complete
        stream.close();
        return currencies;
    }
}