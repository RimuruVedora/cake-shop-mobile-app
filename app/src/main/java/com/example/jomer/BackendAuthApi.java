package com.example.jomer;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class BackendAuthApi {
    private static final String PREFS = "backend_prefs";
    private static final String KEY_BASE_URL = "backend_base_url";

    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    private static final ExecutorService DETECT_EXEC = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    interface Callback {
        void onSuccess(JSONObject json);
        void onError(String message);
    }

    static String getBaseUrl(Context context) {
        String saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_BASE_URL, "");
        if (saved != null && !saved.trim().isEmpty()) {
            return normalizeBaseUrl(saved);
        }
        return BuildConfig.BACKEND_BASE_URL;
    }

    static boolean hasSavedBaseUrl(Context context) {
        String saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_BASE_URL, "");
        return saved != null && !saved.trim().isEmpty();
    }

    static String getBaseUrlForUserInput(Context context) {
        if (hasSavedBaseUrl(context)) {
            return getBaseUrl(context);
        }
        String v = BuildConfig.BACKEND_BASE_URL;
        boolean looksLikeEmulatorHost = v != null && (v.contains("10.0.2.2") || v.contains("10.0.3.2"));
        if (!isEmulator() && looksLikeEmulatorHost) {
            return "";
        }
        return v == null ? "" : v;
    }

    static void setBaseUrl(Context context, String baseUrl) {
        String normalized = normalizeBaseUrl(baseUrl);
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_BASE_URL, normalized).apply();
    }

    static void requestOtp(Context context, String email, String purpose, Callback cb) {
        JSONObject body = new JSONObject();
        try {
            body.put("email", email);
            body.put("purpose", purpose);
        } catch (JSONException e) {
            postError(cb, "Invalid request.");
            return;
        }
        postJson(context, "/api/otp/request", body, cb);
    }

    static void register(
        Context context,
        String firstName,
        String middleInitial,
        String lastName,
        int age,
        String gender,
        String contactNumber,
        String governmentId,
        String email,
        String password,
        String otp,
        Callback cb
    ) {
        JSONObject body = new JSONObject();
        try {
            body.put("firstName", firstName);
            body.put("middleInitial", middleInitial);
            body.put("lastName", lastName);
            body.put("age", age);
            body.put("gender", gender);
            body.put("contactNumber", contactNumber);
            body.put("governmentId", governmentId);
            body.put("email", email);
            body.put("password", password);
            body.put("otp", otp);
        } catch (JSONException e) {
            postError(cb, "Invalid request.");
            return;
        }
        postJson(context, "/api/auth/register", body, cb);
    }

    static void login(Context context, String email, String password, String otp, Callback cb) {
        JSONObject body = new JSONObject();
        try {
            body.put("email", email);
            body.put("password", password);
            body.put("otp", otp);
        } catch (JSONException e) {
            postError(cb, "Invalid request.");
            return;
        }
        postJson(context, "/api/auth/login", body, cb);
    }

    interface AutoDetectCallback {
        void onDetected();
        void onNotDetected();
    }

    static void autoDetectAndSaveBaseUrl(Context context, AutoDetectCallback cb) {
        String current = getBaseUrl(context);
        boolean looksLikeEmulatorHost = current.contains("10.0.2.2") || current.contains("10.0.3.2");
        if (isEmulator() || !looksLikeEmulatorHost) {
            MAIN.post(cb::onNotDetected);
            return;
        }
        DETECT_EXEC.execute(() -> {
            String found = findReachableBaseUrl(context);
            if (found != null) {
                setBaseUrl(context, found);
                MAIN.post(cb::onDetected);
                return;
            }
            MAIN.post(cb::onNotDetected);
        });
    }

    private static void postJson(Context context, String path, JSONObject body, Callback cb) {
        String baseUrl = getBaseUrl(context);
        boolean looksLikeEmulatorHost = baseUrl.contains("10.0.2.2") || baseUrl.contains("10.0.3.2");
        boolean emulator = isEmulator();

        EXEC.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(baseUrl + path);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(12000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");

                byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(bytes);
                }

                int code = conn.getResponseCode();
                String raw = readAll(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
                JSONObject json = raw == null || raw.trim().isEmpty() ? new JSONObject() : new JSONObject(raw);

                boolean ok = json.optBoolean("ok", false);
                if (!ok) {
                    String err = json.optString("error", "Request failed.");
                    postError(cb, err);
                    return;
                }
                postSuccess(cb, json);
            } catch (Exception e) {
                if (!emulator && looksLikeEmulatorHost) {
                    postError(cb, "Cannot reach server. Set URL to your PC IP (ex: http://192.168.1.5:8080)");
                    return;
                }
                postError(cb, "Cannot reach server: " + baseUrl);
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    @Nullable
    private static String readAll(@Nullable InputStream is) {
        if (is == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        } catch (Exception ignored) {
            return null;
        }
        return sb.toString();
    }

    private static void postSuccess(Callback cb, JSONObject json) {
        MAIN.post(() -> cb.onSuccess(json));
    }

    private static void postError(Callback cb, String message) {
        MAIN.post(() -> cb.onError(message));
    }

    @Nullable
    private static String findReachableBaseUrl(Context context) {
        List<String> candidates = new ArrayList<>();
        candidates.add("http://192.168.137.1:8080");

        String localIp = getLocalIpv4();
        if (localIp != null && localIp.contains(".")) {
            int lastDot = localIp.lastIndexOf('.');
            String prefix = localIp.substring(0, lastDot + 1);
            int selfOctet = -1;
            try {
                selfOctet = Integer.parseInt(localIp.substring(lastDot + 1));
            } catch (Exception ignored) {
            }

            for (int i = 1; i <= 25; i++) {
                if (i == selfOctet) {
                    continue;
                }
                candidates.add("http://" + prefix + i + ":8080");
            }
            for (int i = 100; i <= 120; i++) {
                if (i == selfOctet) {
                    continue;
                }
                candidates.add("http://" + prefix + i + ":8080");
            }
        }

        for (String baseUrl : candidates) {
            if (pingHealth(baseUrl)) {
                return baseUrl;
            }
        }
        return null;
    }

    private static boolean pingHealth(String baseUrl) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(baseUrl + "/health");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(600);
            conn.setReadTimeout(600);

            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return false;
            }
            String raw = readAll(conn.getInputStream());
            return raw != null && raw.contains("jomer-backend");
        } catch (Exception ignored) {
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    @Nullable
    private static String getLocalIpv4() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                return null;
            }
            while (interfaces.hasMoreElements()) {
                NetworkInterface nif = interfaces.nextElement();
                if (nif == null || !nif.isUp() || nif.isLoopback()) {
                    continue;
                }
                Enumeration<InetAddress> addrs = nif.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (!(addr instanceof Inet4Address)) {
                        continue;
                    }
                    if (addr.isLoopbackAddress()) {
                        continue;
                    }
                    if (!addr.isSiteLocalAddress()) {
                        continue;
                    }
                    return addr.getHostAddress();
                }
            }
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }

    private static boolean isEmulator() {
        String fingerprint = Build.FINGERPRINT == null ? "" : Build.FINGERPRINT;
        String model = Build.MODEL == null ? "" : Build.MODEL;
        String manufacturer = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER;
        String brand = Build.BRAND == null ? "" : Build.BRAND;
        String device = Build.DEVICE == null ? "" : Build.DEVICE;
        String product = Build.PRODUCT == null ? "" : Build.PRODUCT;

        return fingerprint.startsWith("generic")
            || fingerprint.startsWith("unknown")
            || model.contains("google_sdk")
            || model.contains("Emulator")
            || model.contains("Android SDK built for x86")
            || manufacturer.contains("Genymotion")
            || (brand.startsWith("generic") && device.startsWith("generic"))
            || "google_sdk".equals(product);
    }

    private static String normalizeBaseUrl(String raw) {
        String v = String.valueOf(raw).trim();
        if (v.isEmpty()) {
            return BuildConfig.BACKEND_BASE_URL;
        }
        if (!v.startsWith("http://") && !v.startsWith("https://")) {
            v = "http://" + v;
        }
        while (v.endsWith("/")) {
            v = v.substring(0, v.length() - 1);
        }
        return v;
    }

    private BackendAuthApi() {
    }
}
