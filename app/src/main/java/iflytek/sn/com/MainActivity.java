package iflytek.sn.com;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

public class MainActivity extends Activity {

    static final String TOKEN = "YOUR_XF_TOKEN";
    static final String USERID = "YOUR_CHILD_XXJ_USER_ID";
    static final String CHILDID = "1484653";

    static final String[] KEYS = {"url_guard_control", "app_shouhu_control", "look_up_word_control", "text_translation_control", "device_config_control"};
    static final String[] NAMES = {"网址守护", "应用守护", "查词开关", "翻译开关", "USB 传输"};
    static final String[] FIELDS = {"status", "status", "status", "status", "usbConfigStatus"};

    static final String[][] APPS = {
            {"作业帮", "com.baidu.homework", "102176"},
            {"微信", "com.tencent.mm", "100550"},
            {"QQ", "com.tencent.mobileqq", "100558"},
            {"WPS Office", "cn.wps.moffice_eng", "103323"},
            {"画世界Pro", "net.huanci.hsjpro", "91210"}
    };

    static final int C_BLUE = 0xFF1565C0;
    static final int C_BLUE2 = 0xFF1E88E5;
    static final int C_BG = 0xFFEAF3FF;
    static final int C_TXT = 0xFF15345B;
    static final int C_LINE = 0xFFBBDEFB;

    static String sn = "", productId = "", modelId = "", romVer = "", romVerCode = "";
    static String pendingMd5 = "";
    static int curPage = 1;
    static String last1 = "结果：", last2 = "结果：", last3 = "状态：点“刷新状态”查看";

    Handler ui = new Handler(Looper.getMainLooper());
    LinearLayout page1, page2, page3;
    TextView out1, out2, out3;
    EditText snEdit, detailEdit;
    LinearLayout appBox, snHistBox;
    Button[] tabBtns = new Button[3];

    interface Cb { void onResult(String r); }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    GradientDrawable bg(int color, int rad) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(rad));
        return d;
    }

    GradientDrawable bgline(int color, int rad, int lineColor) {
        GradientDrawable d = bg(color, rad);
        d.setStroke(dp(1), lineColor);
        return d;
    }

    Button mkBtn(String t) {
        Button b = new Button(this);
        b.setText(t);
        b.setTextColor(0xFFFFFFFF);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackgroundDrawable(bg(C_BLUE, 8));
        b.setPadding(dp(10), dp(4), dp(10), dp(4));
        return b;
    }

    Button mkGhost(String t) {
        Button b = mkBtn(t);
        b.setBackgroundDrawable(bgline(0xFFFFFFFF, 8, C_LINE));
        b.setTextColor(C_BLUE);
        return b;
    }

    void styleInput(EditText e, String hint) {
        e.setHint(hint);
        e.setTextColor(C_TXT);
        e.setHintTextColor(0xFF8AA9C9);
        e.setBackgroundDrawable(bgline(0xFFFFFFFF, 8, C_LINE));
        e.setPadding(dp(10), dp(8), dp(10), dp(8));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        final boolean land = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(land ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        root.setBackgroundColor(C_BG);

        TextView header = new TextView(this);
        header.setText("讯飞管控");
        header.setTextColor(0xFFFFFFFF);
        header.setTextSize(20);
        header.setGravity(Gravity.CENTER);
        header.setPadding(dp(10), dp(12), dp(10), dp(12));
        header.setBackgroundColor(C_BLUE);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(land ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        tabs.setPadding(dp(6), dp(6), dp(6), dp(6));

        String[] tabText = {"① SN验证", "② 安装软件", "③ 远程控制"};
        for (int i = 0; i < 3; i++) {
            final int idx = i + 1;
            Button tb = mkGhost(tabText[i]);
            tb.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showPage(idx); }
            });
            tabBtns[i] = tb;
            LinearLayout.LayoutParams lp = land
                    ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))
                    : new LinearLayout.LayoutParams(0, dp(48), 1);
            lp.setMargins(dp(3), dp(3), dp(3), dp(3));
            tabs.addView(tb, lp);
        }

        ScrollView sv = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12), dp(10), dp(12), dp(10));
        sv.addView(content);

        if (land) {
            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            left.setBackgroundColor(C_BG);
            left.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            left.addView(tabs, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(left, new LinearLayout.LayoutParams(dp(220), ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(sv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        } else {
            root.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(tabs, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        }

        page1 = new LinearLayout(this);
        page1.setOrientation(LinearLayout.VERTICAL);
        TextView h1 = new TextView(this);
        h1.setText("输入 SN，验证并弹出设备版本");
        h1.setTextColor(C_TXT);
        h1.setTextSize(15);
        h1.setPadding(0, dp(4), 0, dp(8));
        page1.addView(h1);
        snEdit = new EditText(this);
        styleInput(snEdit, "设备 SN");
        snEdit.setText(sn);
        page1.addView(snEdit);
        Button vb = mkBtn("验证 SN");
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        vlp.setMargins(0, dp(8), 0, dp(6));
        page1.addView(vb, vlp);
        out1 = new TextView(this);
        out1.setText(last1);
        out1.setTextColor(C_TXT);
        page1.addView(out1);
        TextView h1b = new TextView(this);
        h1b.setText("历史 SN（点一下填入）");
        h1b.setTextColor(C_TXT);
        h1b.setTextSize(15);
        h1b.setPadding(0, dp(8), 0, dp(2));
        page1.addView(h1b);
        snHistBox = new LinearLayout(this);
        snHistBox.setOrientation(LinearLayout.VERTICAL);
        page1.addView(snHistBox);
        vb.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { verifySn(); }
        });
        loadHistory();

        page2 = new LinearLayout(this);
        page2.setOrientation(LinearLayout.VERTICAL);
        TextView h2 = new TextView(this);
        h2.setText("已安装应用（点卸载）");
        h2.setTextColor(C_TXT);
        h2.setTextSize(15);
        page2.addView(h2);
        Button listBtn = mkBtn("刷新已安装列表");
        page2.addView(listBtn, vlp);
        appBox = new LinearLayout(this);
        appBox.setOrientation(LinearLayout.VERTICAL);
        page2.addView(appBox);
        TextView h2a = new TextView(this);
        h2a.setText("应用列表（点一下直接安装）");
        h2a.setTextColor(C_TXT);
        h2a.setTextSize(15);
        h2a.setPadding(0, dp(10), 0, dp(2));
        page2.addView(h2a);
        for (int i = 0; i < APPS.length; i++) {
            final String aid = APPS[i][2];
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(2), 0, dp(2));
            TextView nm = new TextView(this);
            nm.setText(APPS[i][0] + "  " + APPS[i][1]);
            nm.setTextColor(C_TXT);
            nm.setTextSize(14);
            nm.setGravity(Gravity.CENTER_VERTICAL);
            nm.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1));
            Button bb = mkBtn("安装");
            bb.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { installDetail(aid); }
            });
            row.addView(nm);
            row.addView(bb, new LinearLayout.LayoutParams(dp(72), dp(44)));
            page2.addView(row);
        }
        TextView h2b = new TextView(this);
        h2b.setText("按 appDetailId 安装");
        h2b.setTextColor(C_TXT);
        h2b.setTextSize(15);
        h2b.setPadding(0, dp(10), 0, dp(2));
        page2.addView(h2b);
        detailEdit = new EditText(this);
        styleInput(detailEdit, "appDetailId，例如 102176");
        page2.addView(detailEdit);
        Button ib = mkBtn("安装");
        page2.addView(ib, vlp);
        Button ub = mkBtn("自定义上传 APK（选文件→MD5→appDetect→安装）");
        page2.addView(ub, vlp);
        out2 = new TextView(this);
        out2.setText(last2);
        out2.setTextColor(C_TXT);
        page2.addView(out2);
        listBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { loadApps(); }
        });
        ib.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { installByDetail(); }
        });
        ub.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickApk(); }
        });

        page3 = new LinearLayout(this);
        page3.setOrientation(LinearLayout.VERTICAL);
        TextView h3 = new TextView(this);
        h3.setText("远程控制（点“开/关”，下面显示当前状态）");
        h3.setTextColor(C_TXT);
        h3.setTextSize(15);
        page3.addView(h3);
        Button rb = mkBtn("刷新状态");
        page3.addView(rb, vlp);
        rb.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { refreshStatus(); }
        });
        Button lockb = mkBtn("一键锁机（今天直接设为不可用）");
        page3.addView(lockb, vlp);
        lockb.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { lockToday(); }
        });
        Button unlockb = mkBtn("一键解锁（今天全天可用）");
        page3.addView(unlockb, vlp);
        unlockb.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { unlockToday(); }
        });
        for (int i = 0; i < KEYS.length; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(2), 0, dp(2));
            TextView nm = new TextView(this);
            nm.setText(NAMES[i]);
            nm.setTextColor(C_TXT);
            nm.setTextSize(15);
            nm.setGravity(Gravity.CENTER_VERTICAL);
            nm.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1));
            Button on = mkBtn("开");
            Button off = mkGhost("关");
            on.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { setSwitch(idx, 1); }
            });
            off.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { setSwitch(idx, 0); }
            });
            row.addView(nm);
            row.addView(on, new LinearLayout.LayoutParams(dp(72), dp(44)));
            row.addView(off, new LinearLayout.LayoutParams(dp(72), dp(44)));
            page3.addView(row);
        }
        {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(2), 0, dp(2));
            TextView nm = new TextView(this);
            nm.setText("护眼守护");
            nm.setTextColor(C_TXT);
            nm.setTextSize(15);
            nm.setGravity(Gravity.CENTER_VERTICAL);
            nm.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1));
            Button on = mkBtn("开");
            Button off = mkGhost("关");
            on.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { setEyeShield(1); }
            });
            off.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { setEyeShield(0); }
            });
            row.addView(nm);
            row.addView(on, new LinearLayout.LayoutParams(dp(72), dp(44)));
            row.addView(off, new LinearLayout.LayoutParams(dp(72), dp(44)));
            page3.addView(row);
        }
        out3 = new TextView(this);
        out3.setText(last3);
        out3.setTextColor(C_TXT);
        out3.setPadding(0, dp(8), 0, 0);
        page3.addView(out3);

        content.addView(page1);
        content.addView(page2);
        content.addView(page3);
        showPage(curPage);
        setContentView(root);
    }

    void showPage(int n) {
        curPage = n;
        page1.setVisibility(n == 1 ? View.VISIBLE : View.GONE);
        page2.setVisibility(n == 2 ? View.VISIBLE : View.GONE);
        page3.setVisibility(n == 3 ? View.VISIBLE : View.GONE);
        for (int i = 0; i < 3; i++) {
            if (i == n - 1) {
                tabBtns[i].setBackgroundDrawable(bg(C_BLUE, 8));
                tabBtns[i].setTextColor(0xFFFFFFFF);
            } else {
                tabBtns[i].setBackgroundDrawable(bgline(0xFFFFFFFF, 8, C_LINE));
                tabBtns[i].setTextColor(C_BLUE);
            }
        }
    }

    String httpPost(String path, String body, String usn) {
        try {
            URL u = new URL("https://api.xunfeixxj.com" + path);
            HttpURLConnection c = (HttpURLConnection) u.openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(25000);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            c.setRequestProperty("Authorization", "Bearer " + TOKEN);
            String base = (usn != null && usn.length() > 0)
                    ? "{\"userid\":\"" + USERID + "\",\"sn\":\"" + usn + "\"}"
                    : "{\"userid\":\"" + USERID + "\"}";
            c.setRequestProperty("base", base);
            OutputStream os = c.getOutputStream();
            os.write(body.getBytes("UTF-8"));
            os.flush();
            os.close();
            int code = c.getResponseCode();
            InputStream is = code >= 400 ? c.getErrorStream() : c.getInputStream();
            if (is == null) return "HTTP " + code;
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            is.close();
            return bo.toString("UTF-8");
        } catch (Exception e) {
            return "ERR " + e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    void call(final String path, final String body, final String usn, final Cb cb) {
        new Thread(new Runnable() {
            public void run() {
                final String r = httpPost(path, body, usn);
                ui.post(new Runnable() { public void run() { cb.onResult(r); } });
            }
        }).start();
    }

    void verifySn() {
        final String s = snEdit.getText().toString().trim();
        if (s.length() == 0) { toast("先填 SN"); return; }
        out1.setText("验证中…");
        call("/parentmanage/info/getDeviceInfoBySn", "{\"deviceSn\":\"" + s + "\"}", s, new Cb() {
            public void onResult(String r) {
                try {
                    JSONObject j = new JSONObject(r);
                    JSONObject d = j.optJSONObject("data");
                    if (d != null && d.length() > 0) {
                        sn = s;
                        productId = d.optString("productId");
                        modelId = d.optString("modelId");
                        romVer = d.optString("deviceRomVerName");
                        romVerCode = d.optString("deviceRomVer");
                        saveHistory(s);
                        String msg = "SN: " + s + "\nproductId: " + productId + "\nmodelId: " + modelId
                                + "\ndeviceRomVerName: " + romVer + "\ndeviceRomVer: " + romVerCode;
                        last1 = msg;
                        out1.setText(msg);
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("设备版本")
                                .setMessage(msg)
                                .setPositiveButton("好", null).show();
                    } else {
                        last1 = "未找到该 SN 的设备：" + r;
                        out1.setText(last1);
                        toast("未找到该 SN 的设备");
                    }
                } catch (Exception e) {
                    last1 = "解析失败：" + r;
                    out1.setText(last1);
                }
            }
        });
    }

    void loadApps() {
        if (sn.length() == 0) { toast("先在①验证 SN"); return; }
        out2.setText("加载应用列表…");
        call("/appcenterV2/app/personal/queryDownloadAppList", "{}", sn, new Cb() {
            public void onResult(String r) {
                try {
                    JSONObject j = new JSONObject(r);
                    JSONArray a = j.optJSONObject("data").optJSONArray("installedAppList");
                    appBox.removeAllViews();
                    if (a == null) { last2 = "无数据: " + r; out2.setText(last2); return; }
                    last2 = "已安装 " + a.length() + " 个";
                    out2.setText(last2);
                    for (int i = 0; i < a.length(); i++) {
                        JSONObject o = a.getJSONObject(i);
                        final String ac = o.optString("appCode");
                        String an = o.optString("appName");
                        String av = o.optString("appVersionName");
                        LinearLayout row = new LinearLayout(MainActivity.this);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        TextView tv = new TextView(MainActivity.this);
                        tv.setText(an + " " + av + " (" + ac + ")");
                        tv.setTextColor(C_TXT);
                        tv.setGravity(Gravity.CENTER_VERTICAL);
                        tv.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1));
                        Button bb = mkGhost("卸载");
                        bb.setOnClickListener(new View.OnClickListener() {
                            public void onClick(View v) { uninstall(ac); }
                        });
                        row.addView(tv);
                        row.addView(bb, new LinearLayout.LayoutParams(dp(72), dp(44)));
                        appBox.addView(row);
                    }
                } catch (Exception e) {
                    last2 = "解析失败: " + r;
                    out2.setText(last2);
                }
            }
        });
    }

    void uninstall(String appCode) {
        out2.setText("卸载 " + appCode + " …");
        String body = "{\"appCode\":\"" + appCode + "\",\"supportAsync\":true}";
        call("/appcenter/handle/uninstallAppV2", body, sn, new Cb() {
            public void onResult(String r) { last2 = "卸载结果: " + r; out2.setText(last2); }
        });
    }

    void installByDetail() {
        if (sn.length() == 0) { toast("先在①验证 SN"); return; }
        String id = detailEdit.getText().toString().trim();
        if (id.length() == 0) { toast("填 appDetailId"); return; }
        installDetail(id);
    }

    void installDetail(final String id) {
        if (sn.length() == 0) { toast("先在①验证 SN"); return; }
        String body = "{\"appDetailId\":" + id
                + ",\"setGuardianMode\":true,\"supportAsync\":true"
                + ",\"sn\":\"" + sn + "\",\"productId\":\"" + productId + "\""
                + ",\"modelId\":\"" + modelId + "\",\"romVer\":\"" + romVer + "\""
                + ",\"installSource\":1,\"operationInfo\":\"\"}";
        out2.setText("安装 appDetailId=" + id + " 中…");
        call("/appcenter/handle/installApp", body, sn, new Cb() {
            public void onResult(String r) { last2 = "安装结果: " + r; out2.setText(last2); }
        });
    }

    void pickApk() {
        try {
            Intent it = new Intent(Intent.ACTION_GET_CONTENT);
            it.setType("*/*");
            startActivityForResult(Intent.createChooser(it, "选择 APK"), 1001);
        } catch (Exception e) { toast("无法打开文件选择: " + e); }
    }

    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1001 && res == RESULT_OK && data != null && data.getData() != null) {
            doUpload(data.getData());
        }
    }

    void doUpload(final Uri uri) {
        out2.setText("读取 APK 并算 md5…");
        new Thread(new Runnable() {
            public void run() {
                String md5 = "";
                String err = "";
                try {
                    InputStream in = getContentResolver().openInputStream(uri);
                    MessageDigest md = MessageDigest.getInstance("MD5");
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
                    in.close();
                    byte[] dg = md.digest();
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < dg.length; i++) sb.append(String.format("%02x", dg[i]));
                    md5 = sb.toString();
                } catch (Exception e) { err = e.toString(); }
                final String fmd5 = md5;
                final String ferr = err;
                ui.post(new Runnable() {
                    public void run() {
                        if (ferr.length() > 0) { out2.setText("读文件失败: " + ferr); return; }
                        pendingMd5 = fmd5;
                        out2.setText("md5=" + fmd5 + "，送检中…");
                        String body = "{\"appFileMd5\":\"" + fmd5 + "\",\"appFilePath\":\"" + uri.toString() + "\"}";
                        call("/appcenterV2/parentUpload/appDetect", body, sn, new Cb() {
                            public void onResult(String r) { detectResult(r); }
                        });
                    }
                });
            }
        }).start();
    }

    void detectResult(String r0) {
        try {
            JSONObject j = new JSONObject(r0);
            JSONObject d = j.optJSONObject("data");
            final long did = d.optLong("detectId");
            out2.setText("detectId=" + did + "，查询检测结果…");
            new Thread(new Runnable() {
                public void run() {
                    String last = "";
                    for (int i = 0; i < 6; i++) {
                        try { Thread.sleep(3000); } catch (Exception e) {}
                        last = httpPost("/appcenterV2/parentUpload/getAppDetectResult",
                                "{\"detectId\":" + did + "}", sn);
                        if (last.contains("detectStatus") && !last.contains("detectStatus\":0")) break;
                    }
                    final String ff = last;
                    ui.post(new Runnable() { public void run() { afterDetect(did, ff); } });
                }
            }).start();
        } catch (Exception e) { out2.setText("appDetect: " + r0); }
    }

    void afterDetect(long did, String r) {
        last2 = "检测结果: " + r;
        out2.setText(last2);
        try {
            JSONObject d = new JSONObject(r).optJSONObject("data");
            if (d != null && d.optInt("allowInstall", 0) == 1) {
                String appName = d.optString("appName");
                String appCode = d.optString("appCode");
                String body = "{\"appCode\":\"" + appCode + "\",\"appName\":\"" + appName
                        + "\",\"appVersionCode\":0,\"appFileMd5\":\"" + pendingMd5
                        + "\",\"sn\":\"" + sn + "\",\"productId\":\"" + productId
                        + "\",\"modelId\":\"" + modelId + "\"}";
                call("/appcenterV2/parentUpload/installApp", body, sn, new Cb() {
                    public void onResult(String rr) { last2 = "自定义安装: " + rr; out2.setText(last2); }
                });
            }
        } catch (Exception e) {}
    }

    void refreshStatus() {
        if (sn.length() == 0) { toast("先在①验证 SN"); return; }
        out3.setText("读取中…");
        new Thread(new Runnable() {
            public void run() {
                final StringBuilder sb = new StringBuilder();
                for (int i = 0; i < KEYS.length; i++) {
                    String r = httpPost("/deviceControl/user/getDeviceControlByControlKeyV2",
                            "{\"controlKey\":\"" + KEYS[i] + "\"}", sn);
                    int st = -1;
                    try {
                        JSONObject d = new JSONObject(r).optJSONObject("data");
                        if (d != null && d.optJSONObject("switchControl") != null)
                            st = d.optJSONObject("switchControl").optInt(FIELDS[i], -1);
                    } catch (Exception e) {}
                    sb.append(NAMES[i] + "：" + (st == 1 ? "已开启" : st == 0 ? "已关闭" : "读取失败") + "\n");
                }
                try {
                    String r = httpPost("/deviceControl/user/getDeviceControlByControlKeyV2",
                            "{\"controlKey\":\"device_eye_shield\"}", sn);
                    JSONObject d = new JSONObject(r).optJSONObject("data");
                    int v = d.optJSONObject("switchControl").optInt("eyeShieldControl", -1);
                    sb.append("护眼守护：" + (v == 1 ? "已开启" : v == 0 ? "已关闭" : "未知") + "\n");
                } catch (Exception e) { sb.append("护眼守护：读取失败\n"); }
                try {
                    String r = httpPost("/deviceControl/user/getDeviceControlByControlKeyV2",
                            "{\"controlKey\":\"device_time_control\"}", sn);
                    JSONObject tq = new JSONObject(r).optJSONObject("data")
                            .optJSONObject("timeQuantumControl").optJSONObject("timeQuantum");
                    sb.append("整机可用时段：工作日 " + slot(tq.optJSONObject("workday"))
                            + "；周末 " + slot(tq.optJSONObject("weekend")) + "\n");
                } catch (Exception e) { sb.append("整机可用时段：读取失败\n"); }
                try {
                    String r = httpPost("/deviceControl/user/getDeviceControlByControlKeyV2",
                            "{\"controlKey\":\"device_duration_control\"}", sn);
                    JSONObject dt = new JSONObject(r).optJSONObject("data")
                            .optJSONObject("durationTimeControl");
                    sb.append("整机可用时长：状态 " + dt.optInt("durationTimeStatus")
                            + "，工作日 " + minuteText(dt.optJSONObject("durationTime").optJSONObject("workday").optInt("serviceTime")));
                } catch (Exception e) { sb.append("整机可用时长：读取失败"); }
                last3 = sb.toString();
                ui.post(new Runnable() { public void run() { out3.setText(last3); } });
            }
        }).start();
    }

    String slot(JSONObject o) {
        if (o == null) return "未设置";
        if (o.optInt("timeStatus", 0) == 0) return "不限";
        JSONArray a = o.optJSONArray("availableTimes");
        if (a == null || a.length() == 0) return "无时段";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < a.length(); i++) {
            JSONObject t = a.optJSONObject(i);
            if (sb.length() > 0) sb.append(",");
            sb.append(hm(t.optInt("newStartTime")) + "-" + hm(t.optInt("newEndTime")));
        }
        return sb.toString();
    }

    String hm(int m) { return String.format("%02d:%02d", m / 60, m % 60); }

    String minuteText(int m) {
        if (m < 0) return "不限";
        if (m == 0) return "禁止使用";
        return m + " 分钟";
    }

    void setSwitch(final int idx, int val) {
        if (sn.length() == 0) { toast("先在①验证 SN"); return; }
        String doc = "{\"switchControl\":{\"" + FIELDS[idx] + "\":" + val + "}}";
        out3.setText("正在" + (val == 1 ? "开启" : "关闭") + NAMES[idx] + "…");
        call("/deviceControl/user/commonDeviceControlV2",
                "{\"controlKey\":\"" + KEYS[idx] + "\",\"controlDocument\":" + doc + "}", sn,
                new Cb() { public void onResult(String r) { last3 = NAMES[idx] + (val == 1 ? " 开启" : " 关闭") + " 结果: " + r; out3.setText(last3); } });
    }

    void setEyeShield(int val) {
        if (sn.length() == 0) { toast("先在①验证 SN"); return; }
        String doc = "{\"switchControl\":{\"eyeShieldControl\":" + val
                + ",\"jitterRecognition\":1,\"sensitizationProtect\":1,\"inversionRecognition\":1"
                + ",\"sittingPosition\":1,\"distanceInduction\":1}"
                + ",\"durationTimeControl\":{\"durationTime\":{\"eyeExercises\":{\"restTime\":-1,\"serviceTime\":-1}}}}";
        out3.setText("正在" + (val == 1 ? "开启" : "关闭") + "护眼守护…");
        call("/deviceControl/user/commonDeviceControlV2",
                "{\"controlKey\":\"device_eye_shield\",\"controlDocument\":" + doc + "}", sn,
                new Cb() { public void onResult(String r) { last3 = "护眼守护" + (val == 1 ? " 开启" : " 关闭") + " 结果: " + r; out3.setText(last3); } });
    }

    void lockToday() {
        String body = "{\"tempServiceTime\":0,\"optType\":6,\"availableTimes\":[{\"newStartTime\":0,\"newEndTime\":0}]}";
        out3.setText("正在锁机（今天设为不可用）…");
        call("/deviceControl/user/setDeviceTempDurationV3", body, null, new Cb() {
            public void onResult(String r) { last3 = "锁机结果: " + r; out3.setText(last3); }
        });
    }

    void unlockToday() {
        String body = "{\"tempServiceTime\":1440,\"optType\":5,\"availableTimes\":[{\"newStartTime\":0,\"newEndTime\":1439}]}";
        out3.setText("正在解锁（今天全天可用）…");
        call("/deviceControl/user/setDeviceTempDurationV3", body, null, new Cb() {
            public void onResult(String r) { last3 = "解锁结果: " + r; out3.setText(last3); }
        });
    }

    void loadHistory() {
        String all = getSharedPreferences("xf", 0).getString("hist", "");
        snHistBox.removeAllViews();
        if (all.length() == 0) return;
        String[] arr = all.split("\n");
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].length() == 0) continue;
            final String s = arr[i];
            Button hb = mkGhost(s);
            hb.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { snEdit.setText(s); }
            });
            LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
            hp.setMargins(0, dp(3), 0, dp(3));
            snHistBox.addView(hb, hp);
        }
    }

    void saveHistory(String s) {
        String all = getSharedPreferences("xf", 0).getString("hist", "");
        StringBuilder sb = new StringBuilder();
        sb.append(s).append("\n");
        String[] arr = all.split("\n");
        for (int i = 0; i < arr.length && i < 7; i++) {
            if (arr[i].length() > 0 && !arr[i].equals(s)) sb.append(arr[i]).append("\n");
        }
        getSharedPreferences("xf", 0).edit().putString("hist", sb.toString()).apply();
        loadHistory();
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
