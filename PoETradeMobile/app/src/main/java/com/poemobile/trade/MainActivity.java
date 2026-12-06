package com.poemobile.trade;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private LinearLayout root, nav, tools;
    private android.content.SharedPreferences prefs;
    private boolean poe2, ru;
    private String section = "trade";
    private final int bg = 0xff17191d, gold = 0xffd5b77a;
    private String tr(String a,String b){return ru?a:b;}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("settings",MODE_PRIVATE);
        poe2=prefs.getBoolean("poe2",false);
        ru=prefs.getBoolean("ru",Locale.getDefault().getLanguage().equals("ru"));
        root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(bg);
        nav=new LinearLayout(this); tools=new LinearLayout(this);
        root.addView(nav); root.addView(tools);
        web=new WebView(this); root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
        s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false); s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true);
        s.setAllowFileAccess(false); s.setAllowContentAccess(false); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager.getInstance().setAcceptCookie(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !"https".equalsIgnoreCase(r.getUrl().getScheme());}
        });
        web.setWebChromeClient(new WebChromeClient());
        if(state!=null){section=state.getString("section","trade"); web.restoreState(state);}else load();
        bars();
    }
    private void button(LinearLayout row,String label,Runnable action){
        Button b=new Button(this); b.setText(label); b.setTextColor(gold); b.setTextSize(12); b.setAllCaps(false); b.setPadding(2,0,2,0); row.addView(b,new LinearLayout.LayoutParams(0,-2,1)); b.setOnClickListener(v->action.run());
    }
    private void bars(){
        nav.removeAllViews(); tools.removeAllViews();
        button(nav,poe2?"PoE 2":"PoE 1",()->{poe2=!poe2;prefs.edit().putBoolean("poe2",poe2).apply();bars();load();});
        button(nav,tr("Торговля","Trade"),()->go("trade"));
        button(nav,tr("Дерево","Tree"),()->go("tree"));
        button(nav,"Wiki",()->go("wiki"));
        button(nav,"Ninja",()->go("ninja"));
        button(tools,"‹",()->{if(web.canGoBack())web.goBack();});
        button(tools,"↻",()->web.reload());
        button(tools,ru?"RU":"EN",()->{ru=!ru;prefs.edit().putBoolean("ru",ru).apply();bars();load();});
        button(tools,tr("Ссылка","Link"),()->links());
        button(tools,tr("Закладки","Saved"),()->saved());
    }
    private void go(String x){section=x;load();}
    private void load(){String url;
        switch(section){
            case "tree": url=poe2?"https://maxroll.gg/poe2/passive-tree":"https://www.pathofexile.com/passive-skill-tree";break;
            case "wiki":url=poe2?"https://www.poe2wiki.net/":"https://www.poewiki.net/";break;
            case "ninja":url=poe2?"https://poe.ninja/poe2":"https://poe.ninja/";break;
            default:url=(ru?"https://ru.pathofexile.com":"https://www.pathofexile.com")+(poe2?"/trade2":"/trade");
        } web.loadUrl(url);
    }
    private void links(){String[] items={tr("Открыть HTTPS-ссылку","Open HTTPS link"),tr("Скопировать текущую ссылку","Copy current link"),tr("Сохранить текущую страницу","Bookmark current page"),tr("Альтернативное дерево","Alternative tree")};new AlertDialog.Builder(this).setItems(items,(d,i)->{if(i==0){EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(17);new AlertDialog.Builder(this).setTitle(items[0]).setView(e).setPositiveButton("OK",(a,b)->{String u=e.getText().toString().trim();if("https".equalsIgnoreCase(Uri.parse(u).getScheme())&&Uri.parse(u).getHost()!=null)web.loadUrl(u);else Toast.makeText(this,tr("Нужна HTTPS-ссылка","HTTPS URL required"),0).show();}).setNegativeButton(tr("Отмена","Cancel"),null).show();}else if(i==1){if(web.getUrl()!=null)((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("PoE",web.getUrl()));}else if(i==2){if(web.getUrl()!=null){java.util.Set<String> set=new java.util.HashSet<>(prefs.getStringSet("bookmarks",java.util.Collections.emptySet()));set.add(web.getUrl());prefs.edit().putStringSet("bookmarks",set).apply();Toast.makeText(this,tr("Сохранено","Saved"),0).show();}}else web.loadUrl(poe2?"https://poe2db.tw/us/passive-skill-tree":"https://poeplanner.com/");}).show();}
    private void saved(){String[] a=prefs.getStringSet("bookmarks",java.util.Collections.emptySet()).toArray(new String[0]);java.util.Arrays.sort(a);if(a.length==0){Toast.makeText(this,tr("Нет закладок","No bookmarks"),0).show();return;}new AlertDialog.Builder(this).setTitle(tr("Закладки","Bookmarks")).setItems(a,(d,i)->web.loadUrl(a[i])).setNeutralButton(tr("Очистить","Clear"),(d,i)->new AlertDialog.Builder(this).setMessage(tr("Удалить все закладки?","Delete all bookmarks?")).setPositiveButton("OK",(x,y)->prefs.edit().remove("bookmarks").apply()).setNegativeButton(tr("Отмена","Cancel"),null).show()).show();}
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("section",section);web.saveState(b);}
    @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){CookieManager.getInstance().flush();root.removeView(web);web.destroy();super.onDestroy();}
}
