package com.mywifi.hotspot;

import java.io.*;
import java.net.*;
import java.util.*;

public class HotspotEngine extends Thread {
    public static List<String> cards = new ArrayList<>(Arrays.asList("100100", "200200", "300300"));
    public static boolean isRunning = false;

    public static void runRoot(String cmd) {
        try {
            Process su = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(su.getOutputStream());
            os.writeBytes(cmd + "\nexit\n");
            os.flush();
            su.waitFor();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void startFirewall(String serverIp) {
        runRoot("iptables -t nat -F");
        runRoot("iptables -F FORWARD");
        runRoot("iptables -A FORWARD -j DROP");
        runRoot("iptables -t nat -A PREROUTING -p tcp --dport 80 -j DNAT --to-destination " + serverIp + ":8080");
    }

    public static void allowUser(String ip) {
        runRoot("iptables -I FORWARD 1 -s " + ip + " -j ACCEPT");
        runRoot("iptables -I FORWARD 1 -d " + ip + " -j ACCEPT");
        runRoot("iptables -t nat -I PREROUTING 1 -s " + ip + " -j ACCEPT");
    }

    @Override
    public void run() {
        isRunning = true;
        try (ServerSocket server = new ServerSocket(8080)) {
            while (isRunning) {
                Socket client = server.accept();
                String clientIp = client.getInetAddress().getHostAddress();
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(client.getOutputStream());
                String line = in.readLine();

                if (line != null && line.contains("card=")) {
                    String code = line.split("card=")[1].split(" ")[0];
                    if (cards.contains(code)) {
                        cards.remove(code);
                        allowUser(clientIp);
                        reply(out, "<h1 style='color:green;'>تم تفعيل الكرت بنجاح! الإنترنت يعمل الآن</h1>");
                    } else {
                        reply(out, "<h1 style='color:red;'>الكرت خاطئ أو مستخدم من قبل!</h1>");
                    }
                } else {
                    String html = "<h2>أهلاً بك في الشبكة</h2>" +
                                  "<form method='GET'>" +
                                  "<input type='text' name='card' placeholder='أدخل رقم الكرت المعتمد' style='font-size:20px;padding:10px;'/><br><br>" +
                                  "<button type='submit' style='font-size:20px;padding:10px 40px;background:#28a745;color:white;border:none;'>تفعيل</button>" +
                                  "</form>";
                    reply(out, html);
                }
                client.close();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void reply(PrintWriter out, String content) {
        out.println("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=UTF-8\r\n");
        out.println("<html><body dir='rtl' style='text-align:center;font-family:sans-serif;margin-top:60px;'>" + content + "</body></html>");
        out.flush();
    }
            }
