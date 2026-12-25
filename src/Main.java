package by.bru.pairs.unofficial;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.widget.*;
import android.util.Base64;
import org.json.JSONObject;
import java.io.OutputStream;

public class Main extends Activity {
    private WebView web;
    private byte[] calendar;

    private void message(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private boolean internal(Uri uri) {
        return "https".equals(uri.getScheme()) && "severingbaton12.github.io".equals(uri.getHost())
            && "/rasp/".equals(uri.getPath()) && uri.getPort() == -1;
    }

    private void external(Uri uri) {
        String scheme = uri.getScheme();
        if (!"https".equals(scheme) && !"webcal".equals(scheme)) return;
        try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
        catch (ActivityNotFoundException e) { message("Нет подходящего приложения. Скопируйте ссылку в календарь."); }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(web);
        WebSettings settings = web.getSettings();
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUserAgentString(settings.getUserAgentString() + " PairsAndroid/2");
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onReceivedTitle(WebView w, String title) {
                if ("Все расписания · пары. БРУ".equals(title))
                    android.util.Log.i("Pairs", "Catalog ready");
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest req) {
                if (!req.isForMainFrame()) return true;
                Uri uri = req.getUrl();
                if (internal(uri)) return false;
                if ("pairs-share".equals(uri.getScheme())) {
                    Uri link = Uri.parse(Uri.decode(uri.getEncodedSchemeSpecificPart()));
                    if (internal(link)) startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                        .setType("text/plain").putExtra(Intent.EXTRA_TEXT,link.toString()),"Поделиться"));
                } else external(uri);
                return true;
            }
            @Override public void onPageFinished(WebView w, String url) {
                if (!internal(Uri.parse(url))) return;
                w.evaluateJavascript("var css=document.createElement('style');css.textContent='#install,#widget{display:none!important}';document.head.append(css);" +
                    "if(!navigator.share)navigator.share=({url})=>{location.href='pairs-share:'+encodeURIComponent(url);return Promise.resolve()}",null);
            }
            @Override public void onReceivedError(WebView w, WebResourceRequest req, WebResourceError error) {
                if (req.isForMainFrame() && !isFinishing()) new AlertDialog.Builder(Main.this)
                    .setMessage("Не удалось открыть расписание. Для первого запуска нужен интернет.")
                    .setPositiveButton("Повторить",(d,i)->w.reload()).setNegativeButton("Закрыть",(d,i)->finish()).show();
            }
        });
        web.setDownloadListener((url,ua,content,mime,length) -> {
            if (!url.startsWith("blob:https://severingbaton12.github.io/")) { external(Uri.parse(url)); return; }
            // Read the calendar blob in its originating page. No native JS interface is exposed.
            web.evaluateJavascript("window.pairsFile='';fetch("+JSONObject.quote(url)+").then(r=>r.blob()).then(b=>{let f=new FileReader();f.onload=()=>window.pairsFile=f.result.split(',')[1];f.readAsDataURL(b)})",null);
            readCalendar(30);
        });
        if (state != null) {
            calendar = state.getByteArray("calendar");
            if (web.restoreState(state) != null) return;
        }
        String group = getIntent().getStringExtra("group");
        web.loadUrl(Pairs.SITE + (group == null ? "" : "#/g/" + Uri.encode(group)));
    }

    private void readCalendar(int remaining) {
        web.postDelayed(() -> web.evaluateJavascript("window.pairsFile||''", result -> {
            if (result == null || result.length() < 5) {
                if (remaining > 0) readCalendar(remaining-1);
                else message("Не удалось получить календарь");
                return;
            }
            calendar = Base64.decode(result.substring(1,result.length()-1), Base64.DEFAULT);
            startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/calendar")
                .addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"BRU.ics"),1);
        }),100);
    }

    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if (request == 1 && result == RESULT_OK && data != null && calendar != null) {
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                out.write(calendar);
            } catch (Exception e) { message("Не удалось сохранить календарь"); }
        }
        calendar = null;
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        web.saveState(state);
        state.putByteArray("calendar",calendar);
        super.onSaveInstanceState(state);
    }
    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }
}
