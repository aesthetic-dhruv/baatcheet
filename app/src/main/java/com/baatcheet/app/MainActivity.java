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

// BaatCheet - Neon Glass Messaging (Stitch design)
// Obsidian #0D1516, electric cyan #00E5FF, magenta #FF2E93, violet #8B5CF6.
// Glassmorphism cards, 24px rounded bubbles/cards, pill avatars/buttons.
public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<Chat> chats = new ArrayList<>();
    private String screen = "login";
    private Chat openChat;
    private int replyIndex = 0;

    private static final int BG = 0xFF0D1516;
    private static final int GLASS = 0xFF162224;
    private static final int GLASS2 = 0xFF1B2B2E;
    private static final int TEXT = 0xFFF2FBFC;
    private static final int MUTED = 0xFF9FB3B8;
    private static final int CYAN = 0xFF00E5FF;
    private static final int MAGENTA = 0xFFFF2E93;
    private static final int VIOLET = 0xFF8B5CF6;

    private static final String[] THEME_NAMES = {"Cyan", "Magenta", "Violet", "Lime", "Amber", "Rose"};
    private static final int[] THEMES = {CYAN, MAGENTA, VIOLET, 0xFF84FF5E, 0xFFFFB020, 0xFFFF5E7A};
    private static final String[] WALL_NAMES = {"Obsidian", "Neon Night", "Magenta Mist", "Violet Deep", "Cyan Glow"};
    private static final int[][] WALLS = {
            {0xFF0D1516, 0xFF122024}, {0xFF0B1026, 0xFF1B0F33}, {0xFF1A0D1E, 0xFF33102A},
            {0xFF140E2E, 0xFF241447}, {0xFF06222B, 0xFF0A3542}};
    private static final String[] FONT_NAMES = {"Modern", "Classic", "Typewriter", "Playful"};
    private static final int[] AVATAR_COLORS = {CYAN, MAGENTA, VIOLET, 0xFF84FF5E, 0xFFFFB020, 0xFFFF5E7A};

    static class Msg { String text; boolean mine; Msg(String t, boolean m) { text = t; mine = m; } }
    static class Chat {
        String handle, name, time; int color; boolean memo;
        List<Msg> msgs = new ArrayList<>();
        Chat(String h, String n, String t, int c, boolean memo) {
            handle = h; name = n; time = t; color = c; this.memo = memo;
        }
        String last() { return msgs.isEmpty() ? "Start the conversation" : msgs.get(msgs.size() - 1).text; }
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
    private GradientDrawable glass(int radius) {
        GradientDrawable g = rounded(GLASS, radius);
        g.setStroke(dp(1), 0x3300E5FF); return g;
    }
    private GradientDrawable gradient(int a, int b, int radius) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a, b});
        g.setCornerRadius(dp(radius)); return g;
    }
    private GradientDrawable neon(int radius) { return gradient(theme(), MAGENTA, radius); }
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
        b.setTypeface(font(), Typeface.BOLD); b.setAllCaps(false); b.setBackground(rounded(bg, 999));
        b.setPadding(dp(18), dp(10), dp(18), dp(10)); return b;
    }
    private Button neonBtn(String s) {
        Button b = btn(s, theme(), 0xFF06181C); b.setBackground(neon(999)); b.setTextColor(Color.WHITE); return b;
    }
    private EditText input(String hint, boolean password) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextSize(16); e.setTypeface(font());
        e.setTextColor(TEXT); e.setHintTextColor(MUTED);
        e.setBackground(glass(24)); e.setPadding(dp(18), dp(13), dp(18), dp(13));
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
            iv.setBackground(rounded(color, 999)); iv.setClipToOutline(true);
            f.addView(iv, new FrameLayout.LayoutParams(dp(size), dp(size)));
            return f;
        }
        TextView t = tv(label, size / 2, memo || color == CYAN ? 0xFF06181C : Color.WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(memo ? gradient(CYAN, MAGENTA, 999) : rounded(color, 999));
        f.addView(t, new FrameLayout.LayoutParams(dp(size), dp(size)));
        return f;
    }
    private View myAvatar(int size) {
        String h = prefs.getString("handle", "you");
        return avatar(h.substring(0, 1).toUpperCase(Locale.ENGLISH),
                AVATAR_COLORS[prefs.getInt("avatarColor", 0)], size, false, true);
    }

    // ---------- data: no fake contacts, no demo chats ----------
    private void seed() {
        chats.clear();
        // Memo exists internally only. It is NOT shown in the chat list
        // until the user types "AI" in search. No demo/fake chats at all.
        Chat memo = new Chat("memo", "Memo", "", CYAN, true);
        memo.msgs.add(new Msg("Hi, I am Memo, your AI inside BaatCheet. Ask me anything, or tap a suggestion below.", false));
        chats.add(memo);
        saveChats();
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
        // Migration: wipe any demo/fake chats from earlier builds.
        if (prefs.getInt("dataVersion", 1) < 2) {
            prefs.edit().putInt("dataVersion", 2).remove("chats").apply();
            seed(); return;
        }
        String s = prefs.getString("chats", "");
        if (s.length() == 0) { seed(); return; }
        try {
            JSONArray arr = new JSONArray(s); chats.clear();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Chat c = new Chat(o.getString("h"), o.getString("n"), o.optString("t", ""),
                        o.optInt("c", CYAN), o.optBoolean("memo", false));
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
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG);
        LinearLayout root = col(); root.setPadding(dp(28), dp(56), dp(28), dp(28));
        root.setBackground(gradient(BG, 0xFF1B0F33, 0));
        TextView logo = tv("\u2726", 44, Color.WHITE, true); logo.setGravity(Gravity.CENTER);
        logo.setBackground(gradient(CYAN, MAGENTA, 999));
        LinearLayout logoRow = row(); logoRow.setGravity(Gravity.CENTER);
        logoRow.addView(logo, lp(dp(84), dp(84)));
        root.addView(logoRow);
        TextView title = tv("BaatCheet", 38, TEXT, true); title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(18), 0, dp(4)); root.addView(title);
        TextView sub = tv("Neon Glass Messaging\nChat by handle, not phone number.", 16, MUTED, false);
        sub.setGravity(Gravity.CENTER); root.addView(sub);
        LinearLayout card = col(); card.setBackground(glass(24));
        card.setPadding(dp(22), dp(22), dp(22), dp(22));
        LinearLayout.LayoutParams cp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.topMargin = dp(32); root.addView(card, cp);
        card.addView(tv("Your handle", 14, MUTED, true));
        EditText handle = input("@your.handle", false);
        handle.setText(prefs.getString("handle", ""));
        LinearLayout.LayoutParams hp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hp.topMargin = dp(6); hp.bottomMargin = dp(16); card.addView(handle, hp);
        card.addView(tv("Password", 14, MUTED, true));
        EditText pass = input("Enter password", true);
        LinearLayout.LayoutParams pp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.topMargin = dp(6); pp.bottomMargin = dp(20); card.addView(pass, pp);
        Button go = neonBtn("Continue");
        card.addView(go, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
        TextView note = tv("New here? Continue creates your account on this phone. No server, no number needed.", 13, MUTED, false);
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

    // ---------- home_chat_list ----------
    private void showHome() {
        screen = "home"; openChat = null;
        FrameLayout frame = new FrameLayout(this); frame.setBackgroundColor(BG);
        LinearLayout root = col(); root.setBackground(gradient(BG, 0xFF101E24, 0));
        LinearLayout header = col(); header.setPadding(dp(20), dp(42), dp(20), dp(14));
        LinearLayout hr = row();
        LinearLayout titles = col();
        titles.addView(tv("BaatCheet", 28, TEXT, true));
        titles.addView(tv("@" + prefs.getString("handle", "you") + "  \u00b7  number hidden", 13, theme(), true));
        hr.addView(titles, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        View av = myAvatar(46); av.setOnClickListener(v -> showSettings()); hr.addView(av);
        header.addView(hr);
        EditText search = input("Search by handle", false);
        LinearLayout.LayoutParams sp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = dp(16); header.addView(search, sp);
        root.addView(header);
        ScrollView sv = new ScrollView(this);
        LinearLayout list = col(); list.setPadding(dp(14), dp(8), dp(14), dp(96));
        sv.addView(list);
        root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        Runnable render = () -> {
            list.removeAllViews();
            String q = search.getText().toString().trim().toLowerCase(Locale.ENGLISH);
            for (Chat c : chats) {
                if (c.memo) {
                    // Memo appears ONLY when the user types "AI" in search.
                    if (!q.contains("ai")) continue;
                } else if (q.length() > 0 && !c.name.toLowerCase(Locale.ENGLISH).contains(q)
                        && !c.handle.toLowerCase(Locale.ENGLISH).contains(q)) continue;
                list.addView(chatRow(c));
            }
            if (list.getChildCount() == 0) {
                LinearLayout empty = col(); empty.setGravity(Gravity.CENTER_HORIZONTAL);
                empty.setBackground(glass(24)); empty.setPadding(dp(24), dp(36), dp(24), dp(36));
                TextView icon = tv("\u2726", 34, theme(), true); icon.setGravity(Gravity.CENTER);
                empty.addView(icon);
                TextView e1 = tv(q.length() == 0 ? "No chats yet" : "Nothing found", 19, TEXT, true);
                e1.setGravity(Gravity.CENTER); e1.setPadding(0, dp(12), 0, dp(6)); empty.addView(e1);
                TextView e2 = tv(q.length() == 0
                        ? "Your list is empty. Tap + and start a real chat by handle."
                        : "Try another handle.", 14, MUTED, false);
                e2.setGravity(Gravity.CENTER); empty.addView(e2);
                LinearLayout.LayoutParams ep = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ep.topMargin = dp(24); list.addView(empty, ep);
            }
        };
        render.run();
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { render.run(); }
            public void afterTextChanged(Editable s) {}
        });
        frame.addView(root);
        Button fab = neonBtn("+"); fab.setTextSize(26);
        fab.setOnClickListener(v -> newChatDialog());
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(dp(60), dp(60));
        fp.gravity = Gravity.BOTTOM | Gravity.END; fp.setMargins(0, 0, dp(20), dp(24));
        frame.addView(fab, fp);
        setContentView(frame);
    }
    private View chatRow(Chat c) {
        LinearLayout r = row(); r.setPadding(dp(14), dp(14), dp(14), dp(14));
        r.setBackground(glass(24));
        LinearLayout.LayoutParams rp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rp.bottomMargin = dp(10); r.setLayoutParams(rp);
        r.addView(avatar(c.memo ? "\u2726" : c.name.substring(0, 1), c.color, 54, c.memo, false));
        LinearLayout mid = col(); mid.setPadding(dp(14), 0, dp(8), 0);
        LinearLayout nameRow = row();
        nameRow.addView(tv(c.name, 17, TEXT, true));
        if (c.memo) {
            TextView badge = tv("  AI  ", 11, Color.WHITE, true);
            badge.setBackground(gradient(CYAN, MAGENTA, 999));
            LinearLayout.LayoutParams bp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.leftMargin = dp(8); nameRow.addView(badge, bp);
        }
        mid.addView(nameRow);
        mid.addView(tv(c.memo ? "AI assistant" : "@" + c.handle, 13, theme(), true));
        TextView last = tv(c.last(), 14, MUTED, false); last.setSingleLine(true);
        last.setEllipsize(android.text.TextUtils.TruncateAt.END); mid.addView(last);
        r.addView(mid, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        r.addView(tv(c.time, 12, MUTED, false));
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
                    for (Chat c : chats) if (!c.memo && c.handle.equals(h)) { showChat(c); return; }
                    String name = h.substring(0, 1).toUpperCase(Locale.ENGLISH) + h.substring(1);
                    // Real chat only: starts empty, no fake incoming message.
                    Chat c = new Chat(h, name, "", AVATAR_COLORS[h.length() % AVATAR_COLORS.length], false);
                    chats.add(c); saveChats(); showChat(c);
                }).show();
    }

    // ---------- inside_chat ----------
    private void showChat(Chat c) {
        screen = "chat"; openChat = c;
        LinearLayout root = col();
        int[] wall = WALLS[prefs.getInt("wallpaper", 0)];
        root.setBackground(gradient(wall[0], wall[1], 0));
        LinearLayout header = row(); header.setBackground(glass(0));
        header.setPadding(dp(8), dp(38), dp(16), dp(12));
        TextView back = tv("\u2190", 26, TEXT, true); back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> showHome()); header.addView(back, lp(dp(44), dp(44)));
        header.addView(avatar(c.memo ? "\u2726" : c.name.substring(0, 1), c.color, 44, c.memo, false));
        LinearLayout titles = col(); titles.setPadding(dp(12), 0, 0, 0);
        titles.addView(tv(c.memo ? "Memo  \u2726 AI" : c.name, 18, TEXT, true));
        titles.addView(tv(c.memo ? "Your AI assistant" : "@" + c.handle, 13, theme(), true));
        header.addView(titles, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(header);
        ScrollView sv = new ScrollView(this);
        LinearLayout msgs = col(); msgs.setPadding(dp(14), dp(14), dp(14), dp(10));
        sv.addView(msgs);
        root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        Runnable render = () -> {
            msgs.removeAllViews();
            if (c.msgs.isEmpty()) {
                TextView e = tv("No messages yet. Say hello to @" + c.handle + ".", 14, MUTED, false);
                e.setGravity(Gravity.CENTER); e.setBackground(glass(24));
                e.setPadding(dp(18), dp(16), dp(18), dp(16)); msgs.addView(e);
            }
            for (Msg m : c.msgs) msgs.addView(bubble(m));
            sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
        };
        render.run();
        if (c.memo) {
            HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false);
            LinearLayout chips = row(); chips.setPadding(dp(12), dp(4), dp(12), dp(8));
            String[] sugg = {"What can you do?", "Tell me a joke", "How do I customise?", "Why hide my number?"};
            for (String s : sugg) {
                Button chip = btn(s, GLASS2, theme()); chip.setTextSize(13);
                LinearLayout.LayoutParams chp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                chp.rightMargin = dp(8); chips.addView(chip, chp);
                chip.setOnClickListener(v -> send(c, s, render, msgs, sv));
            }
            hs.addView(chips); root.addView(hs);
        }
        LinearLayout bar = row(); bar.setPadding(dp(12), dp(6), dp(12), dp(16));
        EditText e = input(c.memo ? "Ask Memo anything" : "Message @" + c.handle, false);
        bar.addView(e, lp(0, dp(52), 1));
        Button sendBtn = neonBtn("\u27a4"); sendBtn.setTextSize(19);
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
        LinearLayout b = col(); b.setPadding(dp(16), dp(11), dp(16), dp(8));
        b.setBackground(m.mine ? neon(24) : glass(24));
        TextView t = tv(m.text, 16, m.mine ? Color.WHITE : TEXT, false);
        t.setMaxWidth(dp(280)); b.addView(t);
        TextView time = tv(now() + (m.mine ? "  \u2713\u2713" : ""), 11, m.mine ? 0xCCFFFFFF : MUTED, false);
        time.setGravity(Gravity.END); b.addView(time);
        wrap.addView(b); return wrap;
    }
    private void send(Chat c, String text, Runnable render, LinearLayout msgs, ScrollView sv) {
        c.msgs.add(new Msg(text, true)); c.time = now(); saveChats(); render.run();
        if (!c.memo) return; // Real human chat: no fake reply, only the user's message.
        TextView typing = tv("Memo is thinking\u2026", 13, MUTED, false);
        typing.setPadding(dp(6), dp(2), 0, dp(8)); msgs.addView(typing);
        sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
        handler.postDelayed(() -> {
            c.msgs.add(new Msg(memoReply(text), false));
            c.time = now(); saveChats();
            if (openChat == c && "chat".equals(screen)) render.run();
        }, 950);
    }
    private String memoReply(String q) {
        String s = q.toLowerCase(Locale.ENGLISH);
        if (s.contains("joke")) return "Why did the phone go to school? To improve its contacts... but in BaatCheet, it only needs handles.";
        if (s.contains("custom") || s.contains("theme") || s.contains("wallpaper") || s.contains("font") || s.contains("photo"))
            return "Tap your profile photo on the home screen to open the Customization Studio: 6 theme colours, 5 wallpapers, 4 fonts and a profile photo or coloured avatar. Everything is saved on your phone.";
        if (s.contains("number") || s.contains("privacy") || s.contains("handle"))
            return "In BaatCheet people see only your handle, like @" + prefs.getString("handle", "you") + ". Your phone number is never shown to other people.";
        if (s.contains("what can you") || s.contains("help"))
            return "I can chat, tell jokes, explain BaatCheet features and help you customise the app. I reply right on this phone, so no API key is needed.";
        if (s.contains("who are you") || s.contains("your name"))
            return "I am Memo, the AI assistant inside BaatCheet. You found me by searching AI.";
        if (s.contains("hello") || s.contains("hi") || s.contains("namaste") || s.contains("hey"))
            return "Hello @" + prefs.getString("handle", "friend") + "! Great to see you. Ask me for a joke, or how to customise BaatCheet.";
        if (s.contains("thank")) return "You are welcome. Happy to help, anytime.";
        if (s.contains("bye")) return "Bye for now. Search AI whenever you need me.";
        if (s.contains("time") || s.contains("date"))
            return "It is " + new SimpleDateFormat("EEEE, d MMMM, h:mm a", Locale.ENGLISH).format(new Date()) + " right now.";
        if (s.contains("weather")) return "I cannot check live weather yet, but I hope it is a good day for a chat.";
        String[] r = {"Interesting. Tell me a little more and I will help you think it through.",
                "Got it. Here is my take: start simple, then improve step by step.",
                "That is a good question. My answers are simple and on-device for now, and I will get smarter in later versions."};
        return r[(replyIndex++) % r.length];
    }

    // ---------- customization_studio ----------
    private void showSettings() {
        screen = "settings";
        LinearLayout root = col(); root.setBackground(gradient(BG, 0xFF1B0F33, 0));
        LinearLayout header = row(); header.setPadding(dp(8), dp(38), dp(16), dp(14));
        TextView back = tv("\u2190", 26, TEXT, true); back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v -> showHome()); header.addView(back, lp(dp(44), dp(44)));
        header.addView(tv("Customization Studio", 20, TEXT, true));
        root.addView(header);
        ScrollView sv = new ScrollView(this);
        LinearLayout body = col(); body.setPadding(dp(18), dp(10), dp(18), dp(30));
        sv.addView(body); root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        LinearLayout profile = row(); profile.setBackground(glass(24));
        profile.setPadding(dp(16), dp(16), dp(16), dp(16));
        profile.addView(myAvatar(72));
        LinearLayout pt = col(); pt.setPadding(dp(16), 0, 0, 0);
        pt.addView(tv("@" + prefs.getString("handle", "you"), 20, TEXT, true));
        pt.addView(tv("Only your handle is visible. Number hidden.", 13, MUTED, false));
        profile.addView(pt, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        body.addView(profile);
        LinearLayout photoRow = row(); photoRow.setPadding(0, dp(14), 0, dp(4));
        Button pick = neonBtn("Choose profile photo");
        pick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(i, 42);
        });
        photoRow.addView(pick, lp(0, dp(50), 1));
        if (prefs.getString("photo", "").length() > 0) {
            Button remove = btn("Remove", GLASS2, MAGENTA);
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
            sw.setGravity(Gravity.CENTER); sw.setBackground(rounded(AVATAR_COLORS[i], 999));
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
            sw.setGravity(Gravity.CENTER); sw.setBackground(gradient(THEMES[i], MAGENTA, 999));
            item.addView(sw, lp(dp(48), dp(48)));
            item.addView(tv(THEME_NAMES[i], 11, MUTED, false));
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
            TextView preview = tv(prefs.getInt("wallpaper", 0) == i ? "\u2713" : "\u2726", 20, theme(), true);
            preview.setGravity(Gravity.CENTER);
            preview.setBackground(gradient(WALLS[i][0], WALLS[i][1], 24));
            item.addView(preview, lp(dp(76), dp(104)));
            item.addView(tv(WALL_NAMES[i], 12, MUTED, false));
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
            f.setTextSize(17); f.setTextColor(TEXT); f.setPadding(dp(18), dp(15), dp(18), dp(15));
            Typeface tf = i == 1 ? Typeface.SERIF : i == 2 ? Typeface.MONOSPACE
                    : i == 3 ? Typeface.create("cursive", Typeface.NORMAL) : Typeface.create("sans-serif", Typeface.NORMAL);
            f.setTypeface(tf);
            f.setBackground(prefs.getInt("font", 0) == i ? gradient(GLASS2, 0xFF241447, 24) : glass(24));
            LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.bottomMargin = dp(8); body.addView(f, p);
            f.setOnClickListener(v -> { prefs.edit().putInt("font", idx).apply(); showSettings(); toast(FONT_NAMES[idx] + " font saved"); });
        }
        TextView saved = tv("All customisation is saved on this phone and stays after reopening the app.", 13, MUTED, false);
        saved.setPadding(0, dp(10), 0, dp(18)); body.addView(saved);
        Button logout = btn("Log out", 0xFF33102A, MAGENTA);
        logout.setOnClickListener(v -> { prefs.edit().putBoolean("loggedIn", false).apply(); showLogin(); });
        body.addView(logout, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        setContentView(root);
    }
    private TextView section(String s) {
        TextView t = tv(s, 17, TEXT, true); t.setPadding(0, dp(24), 0, dp(12)); return t;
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
