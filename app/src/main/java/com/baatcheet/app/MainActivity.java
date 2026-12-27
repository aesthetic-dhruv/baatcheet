package com.baatcheet.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Chat> chats = new ArrayList<>();
    private String screen = "login";
    private Chat openChat;
    private int replyIndex = 0;

    private static final String[] THEME_NAMES = {"Violet", "Teal", "Rose", "Ocean", "Amber", "Forest"};
    private static final int[] THEMES = {0xFF6C4CF1, 0xFF0E9F8A, 0xFFE94F7A, 0xFF2477F2, 0xFFF59E0B, 0xFF2E9E5B};
    private static final String[] WALL_NAMES = {"Lavender", "Mint", "Peach", "Sky", "Midnight"};
    private static final int[][] WALLS = {
            {0xFFF1EBFF, 0xFFDCCBFF}, {0xFFE7FFF6, 0xFFBDEEDD}, {0xFFFFF1E6, 0xFFFFD7C2},
            {0xFFEAF4FF, 0xFFC4DEFF}, {0xFF23213F, 0xFF3B2F63}};
    private static final String[] FONT_NAMES = {"Modern", "Classic", "Typewriter", "Playful"};
    private static final int[] AVATAR_COLORS = {0xFF6C4CF1, 0xFFE94F7A, 0xFF0E9F8A, 0xFF2477F2, 0xFFF59E0B, 0xFF2E9E5B};

    static class Msg { String text; boolean mine; Msg(String t, boolean m) { text = t; mine = m; } }
    static class Chat {
        String handle, name, time; int color; boolean memo;
        List<Msg> msgs = new ArrayList<>();
        Chat(String h, String n, String t, int c, boolean memo) {
            handle = h; name = n; time = t; color = c; this.memo = memo;
        }
        String last() { return msgs.isEmpty() ? "Say hello" : msgs.get(msgs.size() - 1).text; }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("baatcheet", MODE_PRIVATE);
        loadChats();
        if (prefs.getBoolean("loggedIn", false)) showHome(); else showLogin();
    }

    @Override public void onBackPressed() {
        if ("chat".equals(screen) || "settings".equals(screen)) showHome();
        else super.onBackPressed();
    }

    // ---------- helpers ----------
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private int theme() { return THEMES[prefs.getInt("theme", 0)]; }
    private Typeface font() {
        switch (prefs.getInt("font", 0)) {
            case 1: return Typeface.SERIF;
            case 2: return Typeface.MONOSPACE;
            case 3: return Typeface.create("cursive", Typeface.NORMAL);
            default: return Typeface.create("sans-serif", Typeface.NORMAL);
        }
    }
    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radius)); return g;
    }
    private GradientDrawable gradient(int a, int b, int radius) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a, b});
        g.setCornerRadius(dp(radius)); return g;
    }
    private LinearLayout col() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    private LinearLayout.LayoutParams lp(int w, int h, float weight) { return new LinearLayout.LayoutParams(w, h, weight); }
    private TextView tv(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(font(), bold ? Typeface.BOLD : Typeface.NORMAL); t.setLineSpacing(0, 1.12f); return t;
    }
    private Button btn(String s, int bg, int fg) {
        Button b = new Button(this); b.setText(s); b.setTextColor(fg); b.setTextSize(15);
        b.setTypeface(font(), Typeface.BOLD); b.setAllCaps(false); b.setBackground(rounded(bg, 16));
        b.setPadding(dp(16), dp(10), dp(16), dp(10)); return b;
    }
    private EditText input(String hint, boolean password) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextSize(16); e.setTypeface(font());
        e.setTextColor(0xFF1B1B2A); e.setHintTextColor(0xFF9A97AD);
        e.setBackground(rounded(0xFFF4F3FA, 16)); e.setPadding(dp(16), dp(13), dp(16), dp(13));
        e.setSingleLine(true);
        if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        return e;
    }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
    private String now() { return new SimpleDateFormat("h:mm a", Locale.ENGLISH).format(new Date()); }

    private View avatar(String label, int color, int size, boolean memo, boolean mine) {
        FrameLayout f = new FrameLayout(this);
        if (mine && prefs.getString("photo", "").length() > 0) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            try { iv.setImageURI(Uri.parse(prefs.getString("photo", ""))); } catch (Exception ignored) {}
            iv.setBackground(rounded(color, size / 2)); iv.setClipToOutline(true);
            f.addView(iv, new FrameLayout.LayoutParams(dp(size), dp(size)));
            return f;
        }
        TextView t = tv(label, size / 2, Color.WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(memo ? gradient(0xFF6C4CF1, 0xFFE94F7A, size / 2) : rounded(color, size / 2));
        f.addView(t, new FrameLayout.LayoutParams(dp(size), dp(size)));
        return f;
    }
    private View myAvatar(int size) {
        String h = prefs.getString("handle", "you");
        return avatar(h.substring(0, 1).toUpperCase(Locale.ENGLISH),
                AVATAR_COLORS[prefs.getInt("avatarColor", 0)], size, false, true);
    }

    // ---------- data ----------
    private void seed() {
        chats.clear();
        Chat memo = new Chat("memo", "Memo", "now", 0xFF6C4CF1, true);
        memo.msgs.add(new Msg("Hi, I am Memo, your AI inside BaatCheet. Ask me anything, or tap a suggestion below.", false));
        chats.add(memo);
        addDemo("priya.sharma", "Priya Sharma", "10:24 AM", 0xFFE94F7A,
                "Hey! Your handle is so much easier than saving numbers.", "Right? No number sharing at all.");
        addDemo("arjun.codes", "Arjun", "9:02 AM", 0xFF2477F2,
                "Try the new wallpaper options, they look great.", "Already changed mine to Midnight.");
        addDemo("meera", "Meera", "Yesterday", 0xFF0E9F8A,
                "Movie plan this weekend?", "Yes! Saturday evening works.");
        addDemo("kabir", "Kabir", "Yesterday", 0xFFF59E0B,
                "Sent you the notes.", "Got them, thanks!");
        addDemo("sana.reads", "Sana", "Mon", 0xFF2E9E5B,
                "That book you suggested was lovely.", "Told you! The ending is perfect.");
        saveChats();
    }
    private void addDemo(String h, String n, String t, int c, String a, String b) {
        Chat ch = new Chat(h, n, t, c, false);
        ch.msgs.add(new Msg(a, false)); ch.msgs.add(new Msg(b, true)); chats.add(ch);
    }
    private void saveChats() {
        try {
            JSONArray arr = new JSONArray();
            for (Chat c : chats) {
                JSONObject o = new JSONObject();
                o.put("h", c.handle); o.put("n", c.name); o.put("t", c.time);
                o.put("c", c.color); o.put("memo", c.memo);
                JSONArray ms = new JSONArray();
                for (Msg m : c.msgs) { JSONObject x = new JSONObject(); x.put("x", m.text); x.put("m", m.mine); ms.put(x); }
                o.put("msgs", ms); arr.put(o);
            }
            prefs.edit().putString("chats", arr.toString()).apply();
        } catch (Exception ignored) {}
    }
    private void loadChats() {
        String s = prefs.getString("chats", "");
        if (s.length() == 0) { seed(); return; }
        try {
            JSONArray arr = new JSONArray(s); chats.clear();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Chat c = new Chat(o.getString("h"), o.getString("n"), o.optString("t", ""),
                        o.optInt("c", 0xFF6C4CF1), o.optBoolean("memo", false));
                JSONArray ms = o.getJSONArray("msgs");
                for (int j = 0; j < ms.length(); j++) {
                    JSONObject x = ms.getJSONObject(j);
                    c.msgs.add(new Msg(x.getString("x"), x.getBoolean("m")));
                }
                chats.add(c);
            }
            if (chats.isEmpty() || !chats.get(0).memo) seed();
        } catch (Exception e) { seed(); }
    }

    // ---------- login ----------
    private void showLogin() {
        screen = "login";
        ScrollView sv = new ScrollView(this);
        LinearLayout root = col(); root.setPadding(dp(28), dp(56), dp(28), dp(28));
        root.setBackground(gradient(theme(), 0xFFE94F7A, 0));
        TextView logo = tv("\u2726", 44, Color.WHITE, true); logo.setGravity(Gravity.CENTER);
        logo.setBackground(rounded(0x33FFFFFF, 28));
        LinearLayout logoRow = row(); logoRow.setGravity(Gravity.CENTER);
        logoRow.addView(logo, lp(dp(84), dp(84)));
        root.addView(logoRow);
        TextView title = tv("BaatCheet", 38, Color.WHITE, true); title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(18), 0, dp(4)); root.addView(title);
        TextView sub = tv("Chat by handle, not phone number.\nYour number stays private, always.", 16, 0xE6FFFFFF, false);
        sub.setGravity(Gravity.CENTER); root.addView(sub);

        LinearLayout card = col(); card.setBackground(rounded(Color.WHITE, 24));
        card.setPadding(dp(22), dp(22), dp(22), dp(22));
        LinearLayout.LayoutParams cp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.topMargin = dp(32); root.addView(card, cp);
        card.addView(tv("Your handle", 14, 0xFF6B6880, true));
        EditText handle = input("@your.handle", false);
        handle.setText(prefs.getString("handle", ""));
        LinearLayout.LayoutParams hp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hp.topMargin = dp(6); hp.bottomMargin = dp(16); card.addView(handle, hp);
        card.addView(tv("Password", 14, 0xFF6B6880, true));
        EditText pass = input("Enter password", true);
        LinearLayout.LayoutParams pp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.topMargin = dp(6); pp.bottomMargin = dp(20); card.addView(pass, pp);
        Button go = btn("Continue", theme(), Color.WHITE);
        card.addView(go, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
        TextView note = tv("New here? Continue creates your account on this phone. No server, no number needed.", 13, 0xFF8A87A0, false);
        note.setGravity(Gravity.CENTER); note.setPadding(0, dp(14), 0, 0); card.addView(note);
        go.setOnClickListener(v -> {
            String h = handle.getText().toString().trim().toLowerCase(Locale.ENGLISH).replace("@", "");
            String p = pass.getText().toString();
            if (!h.matches("[a-z0-9._]{3,20}")) { toast("Handle: 3-20 letters, numbers, . or _"); return; }
            if (p.length() < 4) { toast("Password must be at least 4 characters"); return; }
            String saved = prefs.getString("account_" + h, "");
            if (saved.length() > 0 && !saved.equals(hash(p))) { toast("Wrong password for @" + h); return; }
            prefs.edit().putString("account_" + h, hash(p)).putString("handle", h)
                    .putBoolean("loggedIn", true).apply();
            toast(saved.length() > 0 ? "Welcome back, @" + h : "Account created. Welcome, @" + h);
            showHome();
        });
        sv.addView(root); setContentView(sv);
    }
    private String hash(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : d) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { return s; }
    }

    // ---------- home / chat list ----------
    private void showHome() {
        screen = "home"; openChat = null;
        FrameLayout frame = new FrameLayout(this);
        LinearLayout root = col(); root.setBackgroundColor(0xFFFBFAFF);
        LinearLayout header = col(); header.setBackground(gradient(theme(), 0xFFE94F7A, 0));
        header.setPadding(dp(20), dp(42), dp(20), dp(18));
        LinearLayout hr = row();
        LinearLayout titles = col();
        titles.addView(tv("BaatCheet", 27, Color.WHITE, true));
        titles.addView(tv("@" + prefs.getString("handle", "you") + "  \u00b7  number hidden", 13, 0xE6FFFFFF, false));
        hr.addView(titles, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        View av = myAvatar(46); av.setOnClickListener(v -> showSettings()); hr.addView(av);
        header.addView(hr);
        EditText search = input("Search handles or Memo", false);
        search.setBackground(rounded(0x33FFFFFF, 16)); search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xCCFFFFFF);
        LinearLayout.LayoutParams sp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = dp(16); header.addView(search, sp);
        root.addView(header);

        ScrollView sv = new ScrollView(this);
        LinearLayout list = col(); list.setPadding(dp(14), dp(10), dp(14), dp(96));
        sv.addView(list);
        root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        Runnable render = () -> {
            list.removeAllViews();
            String q = search.getText().toString().trim().toLowerCase(Locale.ENGLISH);
            for (Chat c : chats) {
                if (q.length() > 0 && !c.name.toLowerCase(Locale.ENGLISH).contains(q)
                        && !c.handle.toLowerCase(Locale.ENGLISH).contains(q)) continue;
                list.addView(chatRow(c));
            }
            if (list.getChildCount() == 0) {
                TextView e = tv("No chats found. Tap + and add a handle.", 15, 0xFF8A87A0, false);
                e.setGravity(Gravity.CENTER); e.setPadding(0, dp(40), 0, 0); list.addView(e);
            }
        };
        render.run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { render.run(); }
            public void afterTextChanged(Editable s) {}
        });
        frame.addView(root);
        Button fab = btn("+", theme(), Color.WHITE); fab.setTextSize(26); fab.setBackground(rounded(theme(), 30));
        fab.setOnClickListener(v -> newChatDialog());
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(dp(60), dp(60));
        fp.gravity = Gravity.BOTTOM | Gravity.END; fp.setMargins(0, 0, dp(20), dp(24));
        frame.addView(fab, fp);
        setContentView(frame);
    }
    private View chatRow(Chat c) {
        LinearLayout r = row(); r.setPadding(dp(12), dp(12), dp(12), dp(12));
        r.setBackground(rounded(c.memo ? 0xFFF1EBFF : Color.WHITE, 20));
        LinearLayout.LayoutParams rp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rp.bottomMargin = dp(8); r.setLayoutParams(rp);
        r.addView(avatar(c.memo ? "\u2726" : c.name.substring(0, 1), c.color, 54, c.memo, false));
        LinearLayout mid = col(); mid.setPadding(dp(14), 0, dp(8), 0);
        LinearLayout nameRow = row();
        nameRow.addView(tv(c.name, 17, 0xFF1B1B2A, true));
        if (c.memo) {
            TextView badge = tv("  AI  ", 11, Color.WHITE, true);
            badge.setBackground(gradient(0xFF6C4CF1, 0xFFE94F7A, 10));
            LinearLayout.LayoutParams bp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.leftMargin = dp(8); nameRow.addView(badge, bp);
        }
        mid.addView(nameRow);
        mid.addView(tv(c.memo ? "Pinned \u00b7 Ask Memo anything" : "@" + c.handle, 13, theme(), true));
        TextView last = tv(c.last(), 14, 0xFF6B6880, false); last.setSingleLine(true);
        last.setEllipsize(android.text.TextUtils.TruncateAt.END); mid.addView(last);
        r.addView(mid, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        r.addView(tv(c.time, 12, 0xFF9A97AD, false));
        r.setOnClickListener(v -> showChat(c));
        return r;
    }
    private void newChatDialog() {
        EditText e = input("@friend.handle", false);
        new AlertDialog.Builder(this).setTitle("New chat by handle")
                .setMessage("No phone number needed. Enter their BaatCheet handle.")
                .setView(e).setNegativeButton("Cancel", null)
                .setPositiveButton("Start chat", (d, w) -> {
                    String h = e.getText().toString().trim().toLowerCase(Locale.ENGLISH).replace("@", "");
                    if (!h.matches("[a-z0-9._]{3,20}")) { toast("Enter a valid handle"); return; }
                    for (Chat c : chats) if (c.handle.equals(h)) { showChat(c); return; }
                    String name = h.substring(0, 1).toUpperCase(Locale.ENGLISH) + h.substring(1);
                    Chat c = new Chat(h, name, now(), AVATAR_COLORS[h.length() % AVATAR_COLORS.length], false);
                    c.msgs.add(new Msg("Hi @" + h + "! This is a demo chat in BaatCheet v1.", false));
                    chats.add(1, c); saveChats(); showChat(c);
                }).show();
    }

    // ---------- chat ----------
    private void showChat(Chat c) {
        screen = "chat"; openChat = c;
        LinearLayout root = col();
        int[] wall = WALLS[prefs.getInt("wallpaper", 0)];
        root.setBackground(gradient(wall[0], wall[1], 0));
        LinearLayout header = row(); header.setBackground(gradient(theme(), 0xFFE94F7A, 0));
        header.setPadding(dp(8), dp(38), dp(16), dp(12));
        TextView back = tv("\u2190", 26, Color.WHITE, true); back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> showHome()); header.addView(back, lp(dp(44), dp(44)));
        header.addView(avatar(c.memo ? "\u2726" : c.name.substring(0, 1), c.color, 44, c.memo, false));
        LinearLayout titles = col(); titles.setPadding(dp(12), 0, 0, 0);
        titles.addView(tv(c.memo ? "Memo  \u2726 AI" : c.name, 18, Color.WHITE, true));
        titles.addView(tv(c.memo ? "Your AI assistant \u00b7 replies on this phone" : "@" + c.handle + "  \u00b7  online", 13, 0xE6FFFFFF, false));
        header.addView(titles, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(header);

        ScrollView sv = new ScrollView(this);
        LinearLayout msgs = col(); msgs.setPadding(dp(14), dp(14), dp(14), dp(10));
        sv.addView(msgs);
        root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        Runnable render = () -> {
            msgs.removeAllViews();
            for (Msg m : c.msgs) msgs.addView(bubble(m));
            sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
        };
        render.run();

        if (c.memo) {
            HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false);
            LinearLayout chips = row(); chips.setPadding(dp(12), dp(4), dp(12), dp(8));
            String[] sugg = {"What can you do?", "Tell me a joke", "How do I customise?", "Why hide my number?"};
            for (String s : sugg) {
                Button chip = btn(s, Color.WHITE, theme()); chip.setTextSize(13);
                LinearLayout.LayoutParams chp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                chp.rightMargin = dp(8); chips.addView(chip, chp);
                chip.setOnClickListener(v -> send(c, s, render, msgs, sv));
            }
            hs.addView(chips); root.addView(hs);
        }
        LinearLayout bar = row(); bar.setPadding(dp(12), dp(6), dp(12), dp(16));
        EditText e = input(c.memo ? "Ask Memo anything" : "Message @" + c.handle, false);
        e.setBackground(rounded(Color.WHITE, 24));
        bar.addView(e, lp(0, dp(52), 1));
        Button sendBtn = btn("\u27a4", theme(), Color.WHITE); sendBtn.setTextSize(19);
        sendBtn.setBackground(rounded(theme(), 26));
        LinearLayout.LayoutParams sbp = lp(dp(52), dp(52)); sbp.leftMargin = dp(10);
        bar.addView(sendBtn, sbp);
        sendBtn.setOnClickListener(v -> {
            String t = e.getText().toString().trim();
            if (t.length() == 0) return;
            e.setText(""); send(c, t, render, msgs, sv);
        });
        root.addView(bar);
        setContentView(root);
    }
    private View bubble(Msg m) {
        LinearLayout wrap = row();
        wrap.setGravity(m.mine ? Gravity.END : Gravity.START);
        LinearLayout.LayoutParams wp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wp.bottomMargin = dp(8); wrap.setLayoutParams(wp);
        LinearLayout b = col(); b.setPadding(dp(14), dp(10), dp(14), dp(8));
        b.setBackground(rounded(m.mine ? theme() : Color.WHITE, 18));
        TextView t = tv(m.text, 16, m.mine ? Color.WHITE : 0xFF1B1B2A, false);
        t.setMaxWidth(dp(280)); b.addView(t);
        TextView time = tv(now() + (m.mine ? "  \u2713\u2713" : ""), 11, m.mine ? 0xCCFFFFFF : 0xFF9A97AD, false);
        time.setGravity(Gravity.END); b.addView(time);
        wrap.addView(b); return wrap;
    }
    private void send(Chat c, String text, Runnable render, LinearLayout msgs, ScrollView sv) {
        c.msgs.add(new Msg(text, true)); c.time = now(); saveChats(); render.run();
        TextView typing = tv(c.memo ? "Memo is thinking\u2026" : c.name + " is typing\u2026", 13, 0xFF6B6880, false);
        typing.setPadding(dp(6), dp(2), 0, dp(8)); msgs.addView(typing);
        sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
        handler.postDelayed(() -> {
            c.msgs.add(new Msg(c.memo ? memoReply(text) : demoReply(), false));
            c.time = now(); saveChats();
            if (openChat == c && "chat".equals(screen)) render.run();
        }, 950);
    }
    private String demoReply() {
        String[] r = {"Haha, exactly!", "That sounds good. Tell me more.", "Nice! Let us plan it properly.",
                "Got it. I will reply in detail soon.", "Perfect, done from my side."};
        return r[(replyIndex++) % r.length];
    }
    private String memoReply(String q) {
        String s = q.toLowerCase(Locale.ENGLISH);
        if (s.contains("joke")) return "Why did the phone go to school? To improve its contacts... but in BaatCheet, it only needs handles.";
        if (s.contains("custom") || s.contains("theme") || s.contains("wallpaper") || s.contains("font") || s.contains("photo"))
            return "Tap your profile photo on the home screen. There you can pick 6 theme colours, 5 wallpapers, 4 fonts and a profile photo or coloured avatar. Everything is saved on your phone.";
        if (s.contains("number") || s.contains("privacy") || s.contains("handle"))
            return "In BaatCheet people see only your handle, like @" + prefs.getString("handle", "you") + ". Your phone number is never shown to other people.";
        if (s.contains("what can you") || s.contains("help"))
            return "I can chat, tell jokes, explain BaatCheet features, help you customise the app, and answer simple questions. In v1 I reply right on this phone, so no API key is needed.";
        if (s.contains("who are you") || s.contains("your name"))
            return "I am Memo, the AI assistant inside BaatCheet, pinned at the top of your chat list.";
        if (s.contains("hello") || s.contains("hi") || s.contains("namaste") || s.contains("hey"))
            return "Hello @" + prefs.getString("handle", "friend") + "! Great to see you. Ask me for a joke, or how to customise BaatCheet.";
        if (s.contains("thank")) return "You are welcome. Happy to help, anytime.";
        if (s.contains("bye")) return "Bye for now. I will stay pinned at the top whenever you need me.";
        if (s.contains("time") || s.contains("date"))
            return "It is " + new SimpleDateFormat("EEEE, d MMMM, h:mm a", Locale.ENGLISH).format(new Date()) + " right now.";
        if (s.contains("weather")) return "I cannot check live weather in v1 yet, but I hope it is a good day for a chat.";
        String[] r = {"Interesting. Tell me a little more and I will help you think it through.",
                "Got it. Here is my take: start simple, then improve step by step.",
                "That is a good question. In v1 my answers are simple and on-device, and I will get smarter in later versions."};
        return r[(replyIndex++) % r.length];
    }

    // ---------- settings / customisation ----------
    private void showSettings() {
        screen = "settings";
        LinearLayout root = col(); root.setBackgroundColor(0xFFFBFAFF);
        LinearLayout header = row(); header.setBackground(gradient(theme(), 0xFFE94F7A, 0));
        header.setPadding(dp(8), dp(38), dp(16), dp(14));
        TextView back = tv("\u2190", 26, Color.WHITE, true); back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> showHome()); header.addView(back, lp(dp(44), dp(44)));
        header.addView(tv("Customise BaatCheet", 20, Color.WHITE, true));
        root.addView(header);
        ScrollView sv = new ScrollView(this);
        LinearLayout body = col(); body.setPadding(dp(18), dp(18), dp(18), dp(30));
        sv.addView(body); root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout profile = row(); profile.setBackground(rounded(Color.WHITE, 22));
        profile.setPadding(dp(16), dp(16), dp(16), dp(16));
        profile.addView(myAvatar(72));
        LinearLayout pt = col(); pt.setPadding(dp(16), 0, 0, 0);
        pt.addView(tv("@" + prefs.getString("handle", "you"), 20, 0xFF1B1B2A, true));
        pt.addView(tv("Only your handle is visible. Number hidden.", 13, 0xFF6B6880, false));
        profile.addView(pt, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        body.addView(profile);

        LinearLayout photoRow = row(); photoRow.setPadding(0, dp(14), 0, dp(4));
        Button pick = btn("Choose profile photo", theme(), Color.WHITE);
        pick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(i, 42);
        });
        photoRow.addView(pick, lp(0, dp(50), 1));
        if (prefs.getString("photo", "").length() > 0) {
            Button remove = btn("Remove", 0xFFF1EBFF, theme());
            LinearLayout.LayoutParams rmp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(50)); rmp.leftMargin = dp(10);
            photoRow.addView(remove, rmp);
            remove.setOnClickListener(v -> { prefs.edit().remove("photo").apply(); showSettings(); });
        }
        body.addView(photoRow);
        body.addView(section("Avatar colour (if no photo)"));
        LinearLayout avRow = row();
        for (int i = 0; i < AVATAR_COLORS.length; i++) {
            final int idx = i;
            TextView sw = tv(prefs.getInt("avatarColor", 0) == i ? "\u2713" : "", 18, Color.WHITE, true);
            sw.setGravity(Gravity.CENTER); sw.setBackground(rounded(AVATAR_COLORS[i], 24));
            LinearLayout.LayoutParams p = lp(dp(48), dp(48)); p.rightMargin = dp(10); avRow.addView(sw, p);
            sw.setOnClickListener(v -> { prefs.edit().putInt("avatarColor", idx).apply(); showSettings(); });
        }
        body.addView(avRow);

        body.addView(section("Theme colour"));
        LinearLayout themeRow = row();
        for (int i = 0; i < THEMES.length; i++) {
            final int idx = i;
            LinearLayout item = col(); item.setGravity(Gravity.CENTER);
            TextView sw = tv(prefs.getInt("theme", 0) == i ? "\u2713" : "", 18, Color.WHITE, true);
            sw.setGravity(Gravity.CENTER); sw.setBackground(rounded(THEMES[i], 24));
            item.addView(sw, lp(dp(48), dp(48)));
            item.addView(tv(THEME_NAMES[i], 11, 0xFF6B6880, false));
            themeRow.addView(item, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            item.setOnClickListener(v -> { prefs.edit().putInt("theme", idx).apply(); showSettings(); toast(THEME_NAMES[idx] + " theme saved"); });
        }
        body.addView(themeRow);

        body.addView(section("Chat wallpaper"));
        HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false);
        LinearLayout wallRow = row();
        for (int i = 0; i < WALLS.length; i++) {
            final int idx = i;
            LinearLayout item = col(); item.setGravity(Gravity.CENTER);
            TextView preview = tv(prefs.getInt("wallpaper", 0) == i ? "\u2713" : "\u2726", 20,
                    i == 4 ? Color.WHITE : theme(), true);
            preview.setGravity(Gravity.CENTER);
            preview.setBackground(gradient(WALLS[i][0], WALLS[i][1], 18));
            item.addView(preview, lp(dp(76), dp(104)));
            item.addView(tv(WALL_NAMES[i], 12, 0xFF6B6880, false));
            LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.rightMargin = dp(12); wallRow.addView(item, p);
            item.setOnClickListener(v -> { prefs.edit().putInt("wallpaper", idx).apply(); showSettings(); toast(WALL_NAMES[idx] + " wallpaper saved"); });
        }
        hs.addView(wallRow); body.addView(hs);

        body.addView(section("Font style"));
        for (int i = 0; i < FONT_NAMES.length; i++) {
            final int idx = i;
            TextView f = new TextView(this);
            f.setText(FONT_NAMES[i] + "  \u00b7  BaatCheet chat preview" + (prefs.getInt("font", 0) == i ? "   \u2713" : ""));
            f.setTextSize(17); f.setTextColor(0xFF1B1B2A); f.setPadding(dp(16), dp(14), dp(16), dp(14));
            Typeface tf = i == 1 ? Typeface.SERIF : i == 2 ? Typeface.MONOSPACE
                    : i == 3 ? Typeface.create("cursive", Typeface.NORMAL) : Typeface.create("sans-serif", Typeface.NORMAL);
            f.setTypeface(tf);
            f.setBackground(rounded(prefs.getInt("font", 0) == i ? 0xFFF1EBFF : Color.WHITE, 16));
            LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.bottomMargin = dp(8); body.addView(f, p);
            f.setOnClickListener(v -> { prefs.edit().putInt("font", idx).apply(); showSettings(); toast(FONT_NAMES[idx] + " font saved"); });
        }

        TextView saved = tv("All customisation is saved on this phone and stays after reopening the app.", 13, 0xFF8A87A0, false);
        saved.setPadding(0, dp(10), 0, dp(18)); body.addView(saved);
        Button logout = btn("Log out", 0xFFFFE9EF, 0xFFE94F7A);
        logout.setOnClickListener(v -> { prefs.edit().putBoolean("loggedIn", false).apply(); showLogin(); });
        body.addView(logout, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        setContentView(root);
    }
    private TextView section(String s) {
        TextView t = tv(s, 17, 0xFF1B1B2A, true); t.setPadding(0, dp(24), 0, dp(12)); return t;
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 42 && res == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
            catch (Exception ignored) {}
            prefs.edit().putString("photo", uri.toString()).apply();
            toast("Profile photo saved"); showSettings();
        }
    }
}
