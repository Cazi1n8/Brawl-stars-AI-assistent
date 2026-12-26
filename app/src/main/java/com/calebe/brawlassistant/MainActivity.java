package com.calebe.brawlassistant;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(10, 16, 31);
    private final int PANEL = Color.rgb(20, 31, 55);
    private final int BLUE = Color.rgb(42, 142, 255);
    private Spinner brawler, mode, map;
    private TextView result, history;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("matches", MODE_PRIVATE);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(28));
        scroll.addView(root);

        TextView brand = text("BRAWL ASSISTANT", 25, Color.WHITE, true);
        root.addView(brand);
        TextView subtitle = text("ANÁLISE TÁTICA • VERSÃO 1.0", 12, 0xFF8EBBFF, true);
        root.addView(subtitle);
        TextView intro = text("Monte sua situação de partida e receba uma orientação estratégica. As sugestões são informativas: você continua no controle do jogo.", 14, 0xFFD2DDF0, false);
        intro.setPadding(0, dp(12), 0, dp(18));
        root.addView(intro);

        root.addView(section("SUA PARTIDA"));
        brawler = spinner(new String[]{"Escolha seu Brawler","Shelly","Colt","Nita","Jessie","Brock","Bull","Poco","Rosa","El Primo","Piper","Barley","Dynamike","Bo","Tick","8-Bit","Emz","Stu","Belle","Buzz","Fang","Maisie","Cordelius","Outro"});
        mode = spinner(new String[]{"Escolha o modo","Pique-Gema","Fute-Brawl","Combate","Nocaute","Caça-Estrelas","Zona Estratégica","Roubo"});
        map = spinner(new String[]{"Escolha o mapa (ou deixe sem seleção)","Mapa aberto","Mapa com muitos obstáculos","Mapa com corredores","Mapa com arbustos","Mapa equilibrado"});
        addField(root, "BRAWLER", brawler);
        addField(root, "MODO", mode);
        addField(root, "TIPO DE MAPA", map);

        Button analyze = button("GERAR ORIENTAÇÃO");
        root.addView(analyze);
        result = text("Sua orientação aparecerá aqui.", 15, 0xFFE5EDFF, false);
        result.setBackground(round(PANEL, 16));
        result.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = dp(14);
        root.addView(result, rp);

        Button save = button("SALVAR NO HISTÓRICO");
        root.addView(save);
        root.addView(section("PARTIDAS SALVAS"));
        history = text("", 13, 0xFFB9C8DF, false);
        history.setBackground(round(PANEL, 16));
        history.setPadding(dp(14), dp(14), dp(14), dp(14));
        root.addView(history);
        Button clear = button("LIMPAR HISTÓRICO");
        root.addView(clear);

        analyze.setOnClickListener(v -> analyze());
        save.setOnClickListener(v -> saveMatch());
        clear.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            refreshHistory();
            Toast.makeText(this, "Histórico apagado.", Toast.LENGTH_SHORT).show();
        });
        refreshHistory();
        setContentView(scroll);
    }

    private void analyze() {
        String b = selected(brawler), m = selected(mode), mp = selected(map);
        if (b.startsWith("Escolha") || m.startsWith("Escolha")) {
            result.setText("Selecione seu Brawler e o modo para gerar uma orientação.");
            return;
        }
        StringBuilder s = new StringBuilder();
        s.append("LEITURA DA PARTIDA\n");
        s.append("Brawler: ").append(b).append("\nModo: ").append(m).append("\nMapa: ").append(mp).append("\n\n");
        if (mp.contains("aberto")) s.append("• Priorize cobertura e evite atravessar áreas abertas sem apoio.\n• Brawlers de longo alcance podem aproveitar linhas de visão.\n");
        else if (mp.contains("obstáculos") || mp.contains("corredores")) s.append("• Use paredes para avançar com segurança e evite perseguir sozinho.\n• Observe rotas alternativas e pontos de estrangulamento.\n");
        else if (mp.contains("arbustos")) s.append("• Avance com cautela e verifique arbustos antes de entrar.\n• Não gaste seu recurso principal sem informação suficiente.\n");
        else s.append("• Jogue próximo da equipe e adapte sua distância conforme os adversários.\n• Preserve habilidades importantes para disputas decisivas.\n");
        if (m.equals("Pique-Gema")) s.append("• Proteja quem carrega as gemas; não transforme vantagem em perseguição desnecessária.\n");
        else if (m.equals("Fute-Brawl")) s.append("• Crie espaço para o portador da bola e mantenha alguém cobrindo a defesa.\n");
        else if (m.equals("Combate")) s.append("• Observe o posicionamento dos outros jogadores e evite confrontos múltiplos no início.\n");
        else if (m.equals("Nocaute") || m.equals("Caça-Estrelas")) s.append("• Valorize sobrevivência e controle de espaço; uma eliminação não compensa uma troca ruim.\n");
        else if (m.equals("Zona Estratégica")) s.append("• Dispute a zona em equipe e alterne pressão com reposicionamento.\n");
        else if (m.equals("Roubo")) s.append("• Equilibre pressão no cofre com defesa; acompanhe quem está livre para avançar.\n");
        s.append("\nDICA: isso é uma orientação geral, não uma previsão garantida. Ajuste conforme a composição e o andamento real da partida.");
        result.setText(s.toString());
    }

    private void saveMatch() {
        String b = selected(brawler), m = selected(mode), mp = selected(map);
        if (b.startsWith("Escolha") || m.startsWith("Escolha")) {
            Toast.makeText(this, "Escolha Brawler e modo primeiro.", Toast.LENGTH_SHORT).show();
            return;
        }
        String stamp = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date());
        String old = prefs.getString("items", "");
        String item = stamp + " • " + b + " • " + m + " • " + mp;
        String updated = item + (old.isEmpty() ? "" : "\n" + old);
        String[] lines = updated.split("\n");
        StringBuilder limited = new StringBuilder();
        for (int i=0; i<Math.min(lines.length, 30); i++) {
            if (i>0) limited.append("\n");
            limited.append(lines[i]);
        }
        prefs.edit().putString("items", limited.toString()).apply();
        refreshHistory();
        Toast.makeText(this, "Partida salva.", Toast.LENGTH_SHORT).show();
    }

    private void refreshHistory() {
        String h = prefs.getString("items", "");
        history.setText(h.isEmpty() ? "Nenhuma partida salva ainda." : h);
    }

    private String selected(Spinner s) { return String.valueOf(s.getSelectedItem()); }
    private void addField(LinearLayout root, String label, Spinner spinner) {
        TextView t = text(label, 11, 0xFF8EBBFF, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(10); root.addView(t, p); root.addView(spinner);
    }
    private Spinner spinner(String[] values) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> a = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, values);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a);
        s.setBackground(round(PANEL, 12));
        return s;
    }
    private TextView section(String title) {
        TextView t = text(title, 13, 0xFF8EBBFF, true);
        t.setPadding(0, dp(18), 0, dp(8));
        return t;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(Color.WHITE); b.setAllCaps(false);
        b.setTextSize(14); b.setBackground(round(BLUE, 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(52));
        p.topMargin = dp(14);
        b.setLayoutParams(p);
        return b;
    }
    private android.graphics.drawable.GradientDrawable round(int color, int radius) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
}
