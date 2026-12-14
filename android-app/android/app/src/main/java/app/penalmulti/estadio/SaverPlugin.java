package app.penalmulti.estadio;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.WebView;
import androidx.core.content.FileProvider;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * Saves a file the page made (progress backup, progress report) to Downloads/CanchaKids
 * and opens the Android share sheet for it. Also prints the page (Android lets the parent
 * pick "Save as PDF"). Nothing leaves the device unless the parent picks an app to share with.
 */
@CapacitorPlugin(name = "Saver")
public class SaverPlugin extends Plugin {

    private static String safeName(String name) {
        String n = name == null ? "" : name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (n.isEmpty() || n.startsWith(".")) n = "cancha-kids" + n;
        return n.length() > 80 ? n.substring(n.length() - 80) : n;
    }

    @PluginMethod
    public void share(PluginCall call) {
        String name = safeName(call.getString("name"));
        String mime = call.getString("mime", "application/octet-stream");
        String title = call.getString("title", "Compartir");
        String data = call.getString("data");
        if (data == null) {
            call.reject("Falta el contenido");
            return;
        }
        try {
            byte[] bytes = Base64.decode(data, Base64.DEFAULT);
            Context ctx = getContext();
            File dir = new File(ctx.getCacheDir(), "share");
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("No se pudo crear la carpeta");
            File file = new File(dir, name);
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(bytes);
            }

            boolean saved = false;
            if (Build.VERSION.SDK_INT >= 29) {
                try {
                    ContentResolver resolver = ctx.getContentResolver();
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME, name);
                    values.put(MediaStore.Downloads.MIME_TYPE, mime);
                    values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/CanchaKids");
                    Uri target = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                    if (target != null) {
                        try (OutputStream os = resolver.openOutputStream(target)) {
                            if (os != null) {
                                os.write(bytes);
                                saved = true;
                            }
                        }
                    }
                } catch (Exception ignored) {
                    saved = false;
                }
            }

            boolean shared = false;
            try {
                Uri uri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", file);
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType(mime);
                send.putExtra(Intent.EXTRA_STREAM, uri);
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                Intent chooser = Intent.createChooser(send, title);
                chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                getActivity().startActivity(chooser);
                shared = true;
            } catch (Exception ignored) {
                shared = false;
            }

            if (!saved && !shared) {
                call.reject("No se pudo guardar ni compartir");
                return;
            }
            JSObject ret = new JSObject();
            ret.put("saved", saved);
            ret.put("shared", shared);
            call.resolve(ret);
        } catch (Exception e) {
            call.reject("No se pudo guardar: " + e.getMessage());
        }
    }

    @PluginMethod
    public void print(PluginCall call) {
        String name = call.getString("name", "Cancha Kids");
        getActivity().runOnUiThread(() -> {
            try {
                PrintManager pm = (PrintManager) getActivity().getSystemService(Context.PRINT_SERVICE);
                WebView wv = getBridge().getWebView();
                PrintDocumentAdapter adapter = wv.createPrintDocumentAdapter(name);
                pm.print(name, adapter, new PrintAttributes.Builder().build());
                call.resolve();
            } catch (Exception e) {
                call.reject("No se pudo abrir la impresión: " + e.getMessage());
            }
        });
    }
}
