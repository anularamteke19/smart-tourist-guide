package com.SmartTouristGuide;



import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.net.*;

@WebServlet("/TranslateServlet")
public class TranslateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String text = req.getParameter("text");
        String from = req.getParameter("from");
        String to   = req.getParameter("to");

        if (text == null) text = "";
        if (from == null) from = "en";
        if (to == null)   to   = "en";

        // Build MyMemory API URL (server-side proxy avoids CORS)
        String apiUrl = "https://api.mymemory.translated.net/get?q=" + URLEncoder.encode(text, "UTF-8")
                        + "&langpair=" + URLEncoder.encode(from + "|" + to, "UTF-8");

        HttpURLConnection con = null;
        StringBuilder sb = new StringBuilder();
        try {
            URL url = new URL(apiUrl);
            con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(10000);
            con.setReadTimeout(10000);
            con.setRequestProperty("User-Agent", "Java-Translate-Proxy");

            int status = con.getResponseCode();
            InputStream stream = (status >= 200 && status < 400) ? con.getInputStream() : con.getErrorStream();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
        } catch (IOException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            // return a small JSON error object
            String safe = e.getMessage() == null ? "unknown" : e.getMessage().replace("\"", "'");
            resp.getWriter().write("{\"error\":\"" + safe + "\"}");
            return;
        } finally {
            if (con != null) con.disconnect();
        }

        // Forward the raw JSON we received from MyMemory back to client
        resp.getWriter().write(sb.toString());
    }
}
