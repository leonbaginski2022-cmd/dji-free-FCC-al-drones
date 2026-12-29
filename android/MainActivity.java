package app.usbcheck.local;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.*;
import java.io.*;
import java.util.Locale;
import org.json.*;

public final class MainActivity extends Activity {
    private WebView page;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        page = new WebView(this);
        page.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                return insets.consumeSystemWindowInsets();
            }
        });
        setContentView(page);
        WebSettings settings = page.getSettings();
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setBlockNetworkLoads(true);
        settings.setJavaScriptEnabled(true);
        page.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }
        });
        page.addJavascriptInterface(new ReaderBridge(), "UsbReader");
        try (InputStream stream = getAssets().open("Test-USB.html");
                ByteArrayOutputStream data = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = stream.read(buf)) != -1) data.write(buf, 0, len);
            page.loadDataWithBaseURL("https://usb.invalid/", data.toString("UTF-8"),
                "text/html", "UTF-8", null);
        } catch (IOException e) {
            throw new IllegalStateException("Brak lokalnego interfejsu USB", e);
        }
    }

    public final class ReaderBridge {
        @JavascriptInterface public String scan() throws JSONException {
            UsbManager usb = (UsbManager) getSystemService(USB_SERVICE);
            if (usb == null) return "[]";
            JSONArray list = new JSONArray();
            UsbAccessory[] accessories = usb.getAccessoryList();
            if (accessories != null) {
                for (UsbAccessory a : accessories) {
                    String name = ((a.getManufacturer() == null ? "" : a.getManufacturer()) + " "
                        + (a.getModel() == null ? "" : a.getModel())).trim();
                    list.put(new JSONObject().put("title", "Akcesorium USB · " + name)
                            .put("kind", "akcesorium USB (AOA)"));
                }
            }
            for (UsbDevice d : usb.getDeviceList().values()) {
                String ids = String.format(Locale.ROOT, "VID: %04X   PID: %04X",
                        d.getVendorId(), d.getProductId());
                String label = d.getProductName();
                list.put(new JSONObject().put("title", (label == null ? "" : label + " · ") + ids)
                        .put("kind", "telefon jako host").put("ids", ids));
            }
            return list.toString();
        }
        @JavascriptInterface public void copyReport(String text) {
            if (text == null || text.length() > 512 || !text.startsWith("Test USB ")) return;
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Test USB", text));
        }
    }
    @Override protected void onDestroy() {
        page.removeJavascriptInterface("UsbReader");
        page.destroy();
        super.onDestroy();
    }
}
