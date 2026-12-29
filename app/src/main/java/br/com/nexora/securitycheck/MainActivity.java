package br.com.nexora.securitycheck;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.LinkProperties;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

public final class MainActivity extends Activity {
    private final int ink = Color.rgb(22, 34, 48);
    private final int muted = Color.rgb(77, 96, 114);
    private final int accent = Color.rgb(20, 105, 118);
    private LinearLayout page;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(20, 43, 56));
        getWindow().setNavigationBarColor(Color.rgb(20, 43, 56));
    }
    @Override protected void onResume() {
        super.onResume();
        render();
    }
    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setLineSpacing(dp(3), 1f);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }
    private LinearLayout section(String title, String body) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(17), dp(16), dp(17), dp(12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(16));
        background.setStroke(dp(1), Color.rgb(223, 231, 236));
        card.setBackground(background);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(12);
        page.addView(card, params);
        card.addView(text(title, 18, ink, true));
        TextView summary = text(body, 14, muted, false);
        summary.setPadding(0, dp(8), 0, dp(8));
        card.addView(summary);
        return card;
    }
    private void button(LinearLayout parent, String label, Runnable action) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(accent);
        bg.setCornerRadius(dp(10));
        b.setBackground(bg);
        b.setMinHeight(dp(46));
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(8);
        parent.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }
    private void open(String action) {
        try {
            startActivity(new Intent(action));
        } catch (RuntimeException unavailable) {
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            catch (RuntimeException ignored) {
                android.widget.Toast.makeText(this,
                    "Abra Configurações pelo menu do aparelho.", android.widget.Toast.LENGTH_LONG).show();
            }
        }
    }
    private String lockStatus() {
        try {
            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (km == null) return "Não foi possível consultar.";
            return km.isDeviceSecure()
                ? "Bloqueio seguro configurado. Isso não atesta a integridade do dispositivo."
                : "Atenção: configure PIN, senha ou padrão de bloqueio.";
        } catch (RuntimeException e) { return "Consulta indisponível neste aparelho."; }
    }
    private String accessibilityStatus() {
        try {
            AccessibilityManager am = (AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am == null) return "Consulta indisponível.";
            List<AccessibilityServiceInfo> enabled =
                am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
            if (enabled == null || enabled.isEmpty())
                return "Nenhum serviço habilitado foi listado pela API. Confira também nas Configurações.";
            return enabled.size() + " serviço(s) habilitado(s) listado(s). Revise os apps recém-criados e serviços desconhecidos. Preserve recursos assistivos necessários.";
        } catch (RuntimeException e) { return "Consulta indisponível. Confira nas Configurações."; }
    }
    private String networkStatus() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return "Consulta de rede indisponível.";
            Network net = cm.getActiveNetwork();
            if (net == null) return "Nenhuma rede ativa informada.";
            NetworkCapabilities cap = cm.getNetworkCapabilities(net);
            if (cap == null) return "Características da rede indisponíveis.";
            String connection = cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ? "Wi-Fi"
                : cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ? "Dados móveis" : "Outra";
            String vpn = cap.hasTransport(NetworkCapabilities.TRANSPORT_VPN) ? "VPN ativa" : "VPN não indicada na rede ativa";
            String internet = cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                ? "Internet validada pelo Android" : "Internet não validada pelo Android";
            String dns = "DNS particular: consulta indisponível";
            LinkProperties lp = cm.getLinkProperties(net);
            if (Build.VERSION.SDK_INT >= 28 && lp != null) {
                dns = lp.isPrivateDnsActive() ? (lp.getPrivateDnsServerName() != null
                    ? "DNS particular personalizado ativo" : "DNS particular automático ativo")
                    : "DNS particular não ativo nesta rede";
            }
            return connection + " | " + vpn + " | " + internet + " | " + dns
                + ". Não comprova acesso aos servidores CAIXA. Não altere VPN corporativa ou DNS de segurança sem autorização.";
        } catch (RuntimeException e) { return "Consulta de rede indisponível."; }
    }
    private String dateStatus() {
        try {
            int auto = Settings.Global.getInt(getContentResolver(), Settings.Global.AUTO_TIME, -1);
            int zone = Settings.Global.getInt(getContentResolver(), Settings.Global.AUTO_TIME_ZONE, -1);
            return "Hora automática (valor informado): " + settingLabel(auto)
                + " | Fuso automático (valor informado): " + settingLabel(zone)
                + ". Confirme data e fuso nas configurações.";
        } catch (RuntimeException e) { return "Consulta de data e hora indisponível."; }
    }
    private String settingLabel(int v) {
        return v == 1 ? "ativada" : v == 0 ? "desativada" : "não informado";
    }
    private String patchStatus() {
        String patch = Build.VERSION.SECURITY_PATCH;
        return patch == null || patch.isEmpty() ? "não disponível" : patch;
    }
    private void copyReport() {
        try {
            ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb == null) throw new IllegalStateException();
            String report = "NEXORA Verificação Android 2.0 — B-TZ-BLK-LGN\n"
                + "Android " + Build.VERSION.RELEASE + "; patch " + patchStatus() + "\n"
                + lockStatus() + "\n" + accessibilityStatus() + "\n" + networkStatus()
                + "\n" + dateStatus()
                + "\nModo desenvolvedor, depuração, certificação Play Protect, permissões especiais e integridade exigem confirmação manual. Não testa o banco.";
            cb.setPrimaryClip(ClipData.newPlainText("Diagnóstico Android", report));
            android.widget.Toast.makeText(this, "Relatório copiado. Revise antes de compartilhar.", android.widget.Toast.LENGTH_SHORT).show();
        } catch (RuntimeException e) {
            android.widget.Toast.makeText(this, "Não foi possível copiar.", android.widget.Toast.LENGTH_LONG).show();
        }
    }
    private void render() {
        ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(24));
        page.setBackgroundColor(Color.rgb(242, 246, 248));
        scroll.addView(page);
        setContentView(scroll);
        page.addView(text("NEXORA", 13, accent, true));
        page.addView(text("Verificação Android", 27, ink, true));
        page.addView(text("Diagnóstico local • Android " + Build.VERSION.RELEASE
            + "\nA correção é feita por você nas configurações oficiais. Não altera o banco nem comprova a aprovação da CAIXA.", 14, muted, false));

        LinearLayout network = section("Rede e conectividade", networkStatus());
        button(network, "Configurações de rede", () -> open(Settings.ACTION_WIRELESS_SETTINGS));
        LinearLayout date = section("Data e hora", dateStatus());
        button(date, "Configurações de data e hora", () -> open(Settings.ACTION_DATE_SETTINGS));
        LinearLayout dev = section("1. Modo desenvolvedor — verificação manual",
            "Prioridade: desligue a depuração USB e a depuração sem fio, se existentes, e desative o modo desenvolvedor. Apps comuns não conseguem confirmar esses estados de forma confiável.");
        button(dev, "Abrir opções do desenvolvedor", () -> open(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));

        LinearLayout access = section("2. Acessibilidade", accessibilityStatus());
        button(access, "Revisar serviços de acessibilidade", () -> open(Settings.ACTION_ACCESSIBILITY_SETTINGS));

        LinearLayout overlays = section("3. Sobreposição e apps instalados",
            "Verifique se o calculador de corridas ou a agenda usam acesso especial desnecessário. Remova apenas permissões desnecessárias ou apps que você reconhece e não precisa manter. Faça backup de dados antes de desinstalar.");
        button(overlays, "Revisar exibição sobre outros apps", () -> open(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
        button(overlays, "Revisar instalação de apps desconhecidos", () -> open(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES));
        button(overlays, "Abrir lista de aplicativos", () -> open(Settings.ACTION_APPLICATION_SETTINGS));

        LinearLayout lock = section("4. Bloqueio de tela", lockStatus());
        button(lock, "Abrir configurações de segurança", () -> open(Settings.ACTION_SECURITY_SETTINGS));

        LinearLayout integrity = section("5. Atualizações e integridade",
            "Patch informado pelo sistema: " + patchStatus()
            + ". Procure atualizações nas configurações. Na Play Store, execute o Play Protect e confira a certificação em Perfil > Configurações > Sobre. Este app não tem acesso à atestação de integridade bancária.");
        button(integrity, "Abrir configurações do aparelho", () -> open(Settings.ACTION_SETTINGS));

        LinearLayout finish = section("6. Finalizar",
            "Reinicie por meio dos controles normais do aparelho, atualize o app CAIXA pela loja oficial e tente novamente. Se continuar bloqueado, procure o suporte oficial com o código do erro. Não desative Play Protect.");
        button(finish, "Atualizar diagnóstico", this::render);
        button(finish, "Copiar relatório local", this::copyReport);
        page.addView(text("Sem acesso à internet, root, serviço de acessibilidade, captura de tela, sobreposição, coleta de credenciais ou alteração automática de configurações. Usa apenas a permissão normal de estado de rede. Não é um app oficial da CAIXA.", 12, muted, false));
    }
}
