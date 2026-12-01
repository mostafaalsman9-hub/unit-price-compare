package com.mano.unitprice;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0A1414"), CARD = Color.parseColor("#14282A"), ACC = Color.parseColor("#2DD4BF"),
            TXT = Color.parseColor("#EAFBF8"), SUB = Color.parseColor("#8DB5B0"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), DEEP = Color.parseColor("#0E4A44");
    LinearLayout rowsBox, resBox; List<EditText[]> rows = new ArrayList<>(); Spinner unit;
    static final String[] UNITS = {"جرام / كيلو (يحسب لكل كيلو)", "مللي / لتر (يحسب لكل لتر)", "قطعة / عدد (يحسب للقطعة)"};
    static final double[] DIV = {1000, 1000, 1};
    static final String[] PER = {"كيلو", "لتر", "قطعة"};
    static final String[] HINT = {"الكمية (جرام)", "الكمية (مللي)", "عدد القطع"};

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    double d(EditText e) { try { return Double.parseDouble(e.getText().toString().trim()); } catch (Exception x) { return -1; } }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🧮 أوفر", 30, ACC, true));
        c.addView(tv("أي عبوة أرخص؟ قارن سعر الكيلو أو اللتر لأكتر من حجم", 14, SUB, false));
        unit = new Spinner(this); unit.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, UNITS)); c.addView(unit, lp(10));
        unit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { for (EditText[] r : rows) r[1].setHint(HINT[pos]); calc(); } public void onNothingSelected(AdapterView<?> p) {} });
        rowsBox = new LinearLayout(this); rowsBox.setOrientation(LinearLayout.VERTICAL); c.addView(rowsBox, lp(6));
        TextView add = tv("＋ عبوة أخرى", 14, ACC, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(12), dp(12), dp(12), dp(12)); add.setBackground(bg(CARD, 12)); add.setOnClickListener(v -> addRow()); c.addView(add, lp(8));
        resBox = new LinearLayout(this); resBox.setOrientation(LinearLayout.VERTICAL); c.addView(resBox, lp(14));
        c.addView(tv("اكتب سعر وكمية كل عبوة (٢ على الأقل). المقارنة بالسعر لكل كيلو/لتر/قطعة بغض النظر عن حجم العبوة. العبوة الكبيرة مش دايماً أرخص، والأرخص مش لازم أنسب لاستخدامك (التلف والتخزين).", 12, SUB, false), lp(14));
        setContentView(sv); addRow(); addRow();
    }

    void addRow() {
        if (rows.size() >= 8) return; int pos = unit.getSelectedItemPosition(); if (pos < 0) pos = 0;
        LinearLayout r = new LinearLayout(this); r.setPadding(dp(10), dp(8), dp(10), dp(8)); r.setBackground(bg(CARD, 12)); r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText p = new EditText(this), q = new EditText(this);
        p.setHint("السعر (ج.م)"); q.setHint(HINT[pos]);
        for (EditText e : new EditText[]{p, q}) { e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true); e.setTextColor(TXT); e.setHintTextColor(SUB); LinearLayout.LayoutParams lpp = new LinearLayout.LayoutParams(0, -2, 1); lpp.setMarginEnd(dp(6)); r.addView(e, lpp);
            e.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence a, int b, int c, int d) {} public void onTextChanged(CharSequence a, int b, int c, int d) {} public void afterTextChanged(Editable x) { calc(); } }); }
        rows.add(new EditText[]{p, q}); rowsBox.addView(r, lp(6));
    }

    void calc() {
        if (resBox == null) return; resBox.removeAllViews(); int u = unit.getSelectedItemPosition(); if (u < 0) u = 0;
        List<double[]> ok = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) { double p = d(rows.get(i)[0]), q = d(rows.get(i)[1]); if (p > 0 && q > 0) ok.add(new double[]{i + 1, p / q * DIV[u]}); }
        if (ok.size() < 2) { resBox.addView(tv("اكتب عبوتين على الأقل لتظهر المقارنة.", 14, SUB, false)); return; }
        Collections.sort(ok, (a, b) -> Double.compare(a[1], b[1]));
        double best = ok.get(0)[1];
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv("🏆 الأرخص", 13, SUB, false)); s.addView(tv("العبوة " + (int) ok.get(0)[0], 26, TXT, true), lp(2));
        s.addView(tv(String.format(Locale.US, "%.2f", best) + " ج.م لكل " + PER[u], 15, ACC, true), lp(4));
        double worst = ok.get(ok.size() - 1)[1]; s.addView(tv("توفير " + String.format(Locale.US, "%.0f", (worst - best) / worst * 100) + "% مقارنة بالأغلى", 13, GRN, true), lp(4));
        resBox.addView(s);
        for (int i = 0; i < ok.size(); i++) { double[] o = ok.get(i);
            LinearLayout c = new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(i == 0 ? Color.parseColor("#12402F") : CARD, 12));
            TextView l = tv((i == 0 ? "🏆 " : (i + 1) + ". ") + "عبوة " + (int) o[0], 15, TXT, true); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1)); c.addView(l);
            c.addView(tv(String.format(Locale.US, "%.2f", o[1]) + " /" + PER[u] + (i > 0 ? "  (+" + String.format(Locale.US, "%.0f", (o[1] - best) / best * 100) + "%)" : ""), 14, i == 0 ? GRN : AMB, true));
            resBox.addView(c, lp(7)); }
    }
}
