import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;
import org.json.JSONArray;

public class DK_HACKER_OFFICIAL {
    
    private static final String BOT_TOKEN = "YOUR_BOT_TOKEN_HERE";
    private static final String API_URL = "https://api.telegram.org/bot" + BOT_TOKEN;
    
    public static void main(String[] args) {
        System.out.println("Telegram Bot Started...");
        startPolling();
    }
    
    // Start polling for updates
    public static void startPolling() {
        int offset = 0;
        while (true) {
            try {
                String updates = getUpdates(offset);
                JSONObject response = new JSONObject(updates);
                JSONArray result = response.getJSONArray("result");
                
                for (int i = 0; i < result.length(); i++) {
                    JSONObject update = result.getJSONObject(i);
                    int updateId = update.getInt("update_id");
                    
                    if (update.has("message")) {
                        JSONObject message = update.getJSONObject("message");
                        long chatId = message.getLong("chat_id");
                        String text = message.getString("text");
                        
                        handleMessage(chatId, text);
                    }
                    
                    offset = updateId + 1;
                }
                
                Thread.sleep(1000); // Wait 1 second before next poll
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    // Handle incoming messages
    public static void handleMessage(long chatId, String text) {
        String response = "";
        
        if (text.equals("/start")) {
            response = "Welcome! I'm DK HACKER OFFICIAL bot. Use /help for commands.";
        } else if (text.equals("/help")) {
            response = "Available commands:\n/start - Start the bot\n/help - Show this help\n/info - Bot information\n/echo [text] - Echo your message";
        } else if (text.equals("/info")) {
            response = "DK HACKER OFFICIAL - Java Telegram Bot v1.0";
        } else if (text.startsWith("/echo ")) {
            response = text.substring(6);
        } else {
            response = "Command not recognized. Use /help for available commands.";
        }
        
        sendMessage(chatId, response);
    }
    
    // Send message to user
    public static void sendMessage(long chatId, String text) {
        try {
            String url = API_URL + "/sendMessage";
            URL obj = new URL(url);
            HttpURLConnection conn = (HttpURLConnection) obj.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            JSONObject params = new JSONObject();
            params.put("chat_id", chatId);
            params.put("text", text);
            
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = params.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }
            
            int responseCode = conn.getResponseCode();
            System.out.println("Message sent. Response Code: " + responseCode);
            
            conn.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Get updates from Telegram
    public static String getUpdates(int offset) throws Exception {
        String url = API_URL + "/getUpdates?offset=" + offset;
        URL obj = new URL(url);
        HttpURLConnection conn = (HttpURLConnection) obj.openConnection();
        conn.setRequestMethod("GET");
        
        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();
        
        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        conn.disconnect();
        
        return response.toString();
    }
}
