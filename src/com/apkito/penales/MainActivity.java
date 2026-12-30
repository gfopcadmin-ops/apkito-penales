package com.apkito.penales;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import java.util.Random;

/**
 * Pênaltis 2026 — jogo de pênalti offline: 5 cobranças, goleiro com IA, estádio à noite.
 * APKito, com.apkito.penales. Sem permissões, sem anúncios, sem internet.
 */
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(0xFF0B1220);
        getWindow().setNavigationBarColor(0xFF0B1220);
        setContentView(new GameView(this));
    }

    static class GameView extends View {
        final int KICKS = 5;
        // states
        final int AIM = 0, SHOT = 1, RESULT = 2, OVER = 3;
        int state = AIM;
        int kick = 0, goals = 0, misses = 0;
        int shotSide = 1; boolean shotHigh = false;
        int keeperSide = 1; boolean keeperHigh = false;
        boolean isGoal = false, outOfBounds = false;
        long shotStart = 0, resultStart = 0, aimStart = 0;
        float W, H;
        final Random rnd = new Random();
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Typeface heavy = Typeface.create("sans-serif-negro", Typeface.NORMAL);
        final Typeface med = Typeface.create("medio-sans-serif", Typeface.NORMAL);
        float gx0, gx1, gy0, gy1; // goal mouth
        float gcx, gcy;

        GameView(Context c) {
            super(c);
            setKeepScreenOn(true);
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            W = w; H = h;
            gx0 = W * 0.08f; gx1 = W * 0.92f; gy0 = H * 0.26f; gy1 = H * 0.60f;
            gcx = (gx0 + gx1) / 2f; gcy = (gy0 + gy1) / 2f;
            aimStart = System.currentTimeMillis();
        }

        void reset() {
            kick = 0; goals = 0; misses = 0; state = AIM; aimStart = System.currentTimeMillis();
            keeperSide = 1; keeperHigh = false;
        }

        void shoot(int side, boolean high) {
            if (state != AIM) return;
            shotSide = side; shotHigh = high;
            // goleiro escolhe lado (IA)
            int r = rnd.nextInt(100);
            if (r < 38) keeperSide = 0; else if (r < 62) keeperSide = 2; else keeperSide = 1;
            keeperHigh = rnd.nextBoolean();
            outOfBounds = rnd.nextInt(100) < 5; // 5% de chance de mandar para fora
            int save = 0;
            if (!outOfBounds) {
                if (keeperSide == shotSide && keeperHigh == shotHigh) save = 82;
                else if (keeperSide == shotSide) save = 30;
                else if (keeperSide == 1 && shotSide == 1) save = 55;
                else save = 4;
            }
            isGoal = !outOfBounds && rnd.nextInt(100) >= save;
            state = SHOT; shotStart = System.currentTimeMillis();
            postInvalidateOnAnimation();
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() != MotionEvent.ACTION_DOWN) return true;
            float x = e.getX(), y = e.getY();
            if (state == OVER) { reset(); invalidate(); return true; }
            if (state == AIM) {
                // somente toques na área do gol (ou acima da linha do peito) contam como chute
                if (y > gy1 + H * 0.10f) return true;
                int side = x < W / 3f ? 0 : (x > 2f * W / 3f ? 2 : 1);
                boolean high = y < (gy0 + gy1) / 2f;
                shoot(side, high);
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            long now = System.currentTimeMillis();
            float w = getWidth(), h = getHeight();
            // ===== céu / estádio =====
            p.setShader(new LinearGradient(0, 0, 0, h * 0.55f, new int[]{0xFF070D1A, 0xFF14324A, 0xFF1F6A5A}, new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h * 0.55f, p);
            p.setShader(null);
            // refletores
            for (int i = 0; i < 4; i++) {
                float fx = w * (0.12f + 0.25f * i);
                p.setColor(0x22FFF6C7);
                c.drawRect(fx, 0, fx + w * 0.06f, h * 0.055f, p);
                p.setColor(0x33FFF6C7);
                c.drawCircle(fx + w * 0.03f, h * 0.06f, w * 0.09f, p);
            }
            // arquibancada
            p.setColor(0xFF0E1B2C);
            c.drawRect(0, h * 0.14f, w, h * 0.44f, p);
            int rows = 9;
            for (int r = 0; r < rows; r++) {
                float y = h * 0.155f + r * (h * 0.028f);
                for (int i = 0; i < 46; i++) {
                    float x = (i + (r % 2) * 0.5f) * (w / 45f);
                    int col;
                    int k = rnd.nextInt(10);
                    if (k < 6) col = 0xFF22364F; else if (k < 8) col = 0xFF33506E; else if (k == 8) col = 0xFFE8C15A; else col = 0xFFB23A48;
                    p.setColor(col);
                    c.drawCircle(x, y + (float) Math.sin((now / 400.0) + i * 0.7 + r) * 1.5f, w * 0.009f, p);
                }
            }
            // faixa de publicidade
            p.setColor(0xFF152C1F);
            c.drawRect(0, h * 0.43f, w, h * 0.47f, p);
            txt.setTypeface(heavy); txt.setColor(0xFF7CE0A3); txt.setTextSize(w * 0.042f); txt.setTextAlign(Paint.Align.CENTER);
            c.drawText("APKito  •  PENALTIS 2026  •  APKito  •  PENALTIS 2026", w / 2f, h * 0.457f, txt);

            // ===== grama =====
            p.setShader(new LinearGradient(0, h * 0.47f, 0, h, new int[]{0xFF1E7A3E, 0xFF155C2E, 0xFF0E4422}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(0, h * 0.47f, w, h, p);
            p.setShader(null);
            // listras da grama em perspectiva
            for (int i = 0; i < 10; i++) {
                if (i % 2 == 0) continue;
                float t0 = i / 10f, t1 = (i + 1) / 10f;
                float y0 = h * 0.47f + (float) Math.pow(t0, 1.6) * (h - h * 0.47f);
                float y1 = h * 0.47f + (float) Math.pow(t1, 1.6) * (h - h * 0.47f);
                p.setColor(0x14FFFFFF);
                c.drawRect(0, y0, w, y1, p);
            }
            // grande área e linha do gol
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w * 0.012f);
            p.setColor(0xCCFFFFFF);
            float gy = gy1;
            c.drawLine(0, gy, w, gy, p);
            RectF area = new RectF(w * 0.02f, gy, w * 0.98f, gy + h * 0.10f);
            c.drawRect(area, p);
            p.setStyle(Paint.Style.FILL);

            // ===== traves e rede =====
            float barW = w * 0.032f;
            // rede (linhas)
            p.setColor(0x33FFFFFF);
            p.setStrokeWidth(1.2f);
            int nv = 13, nh = 6;
            for (int i = 1; i < nv; i++) {
                float x = gx0 + (gx1 - gx0) * i / nv;
                c.drawLine(x, gy0, x, gy1, p);
            }
            for (int i = 1; i < nh; i++) {
                float y = gy0 + (gy1 - gy0) * i / nh;
                c.drawLine(gx0, y, gx1, y, p);
            }
            // escuridão atrás do goleiro
            p.setColor(0x22000000);
            c.drawRect(gx0, gy0, gx1, gy1, p);
            // traves
            p.setColor(0xFFFFFFFF);
            c.drawRoundRect(new RectF(gx0 - barW, gy0 - barW * 0.8f, gx1 + barW, gy0 + barW * 0.2f), barW * 0.4f, barW * 0.4f, p);
            c.drawRoundRect(new RectF(gx0 - barW, gy0, gx0 + barW * 0.3f, gy1), barW * 0.4f, barW * 0.4f, p);
            c.drawRoundRect(new RectF(gx1 - barW * 0.3f, gy0, gx1 + barW, gy1), barW * 0.4f, barW * 0.4f, p);

            // ===== goleiro =====
            float animT = 0;
            if (state == SHOT || state == RESULT || state == OVER) {
                long dur = 520;
                animT = Math.min(1f, (now - (state == SHOT ? shotStart : resultStart + 0)) / (float) dur);
                if (state != SHOT) animT = Math.min(1f, (resultStart - shotStart) / (float) dur);
            }
            float kHomeX = gcx;
            float kTargetX = keeperSide == 0 ? gx0 + (gx1 - gx0) * 0.16f : keeperSide == 2 ? gx1 - (gx1 - gx0) * 0.16f : gcx;
            float kx = kHomeX + (kTargetX - kHomeX) * animT;
            float kHomeY = gy1;
            float kTargetY = keeperSide == 1 ? gy1 : (keeperHigh ? gy0 + (gy1 - gy0) * 0.42f : gy0 + (gy1 - gy0) * 0.62f);
            float ky = kHomeY + (kTargetY - kHomeY) * animT;
            float idle = (float) Math.sin(now / 260.0) * h * 0.004f;
            if (state == AIM) ky += idle;
            float u = w * 0.018f; // unidade de escala do boneco
            // sombra
            p.setColor(0x33000000);
            c.drawOval(new RectF(kx - u * 5, gy1 - u * 0.8f, kx + u * 5, gy1 + u * 0.9f), p);
            // pernas
            p.setColor(0xFF1B2233);
            float legSpread = u * 2.2f + animT * u * 2.5f;
            c.drawRoundRect(new RectF(kx - legSpread - u * 1.3f, ky - u * 4.6f, kx - legSpread + u * 1.3f, ky + (state == AIM ? 0 : (keeperSide == 1 ? 0 : -u * 1.5f))), u, u, p);
            c.drawRoundRect(new RectF(kx + legSpread - u * 1.3f, ky - u * 4.6f, kx + legSpread + u * 1.3f, ky + (state == AIM ? 0 : (keeperSide == 1 ? 0 : -u * 1.5f))), u, u, p);
            // corpo
            p.setColor(0xFFF2C230); // camisa amarela
            float lean = (keeperSide == 0 ? -1 : keeperSide == 2 ? 1 : 0) * animT * u * 1.6f;
            c.drawRoundRect(new RectF(kx - u * 2.6f + lean * 0.4f, ky - u * 9.6f, kx + u * 2.6f + lean * 0.4f, ky - u * 4.2f), u * 1.2f, u * 1.2f, p);
            // braços
            p.setStrokeWidth(u * 1.5f);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStyle(Paint.Style.STROKE);
            p.setColor(0xFFF2C230);
            float armY = ky - u * 8.2f;
            float span = u * 5.2f + animT * ((keeperSide == 1) ? u * 1f : u * 4.6f) * (keeperHigh ? 1.25f : 0.95f);
            float tilt = (keeperSide == 0 ? -1 : keeperSide == 2 ? 1 : 0) * animT * u * (keeperHigh ? 1.8f : 0.8f);
            c.drawLine(kx - u * 2.2f, armY, kx - span + lean, armY + tilt + u * (keeperHigh ? -1.6f : 0.6f), p);
            c.drawLine(kx + u * 2.2f, armY, kx + span + lean, armY - tilt * 0.2f + tilt + u * (keeperHigh ? -1.6f : 0.6f), p);
            p.setStyle(Paint.Style.FILL);
            p.setStrokeCap(Paint.Cap.BUTT);
            // luvas
            p.setColor(0xFFE85D2A);
            c.drawCircle(kx - span + lean, armY + tilt + u * (keeperHigh ? -1.6f : 0.6f), u * 1.35f, p);
            c.drawCircle(kx + span + lean, armY + tilt + u * (keeperHigh ? -1.6f : 0.6f), u * 1.35f, p);
            // cabeça
            p.setColor(0xFFB77A4B);
            c.drawCircle(kx + lean * 1.15f, ky - u * 11.0f, u * 2.0f, p);

            // ===== bola =====
            float bx, by, br = w * 0.052f;
            float sx = gcx, sy = h * 0.845f;
            float tx = shotSide == 0 ? gx0 + (gx1 - gx0) * 0.17f : shotSide == 2 ? gx1 - (gx1 - gx0) * 0.17f : gcx;
            float ty = shotHigh ? gy0 + (gy1 - gy0) * 0.22f : gy0 + (gy1 - gy0) * 0.75f;
            if (outOfBounds) { tx = shotSide == 0 ? gx0 - w * 0.06f : shotSide == 2 ? gx1 + w * 0.06f : gcx; ty = gy0 - h * 0.09f; }
            if (state == AIM || state == OVER) { bx = sx; by = sy; }
            else {
                long dur = 620;
                float t = Math.min(1f, (now - shotStart) / (float) dur);
                if (state == RESULT) t = 1f;
                float ease = t * t * (3 - 2 * t);
                bx = sx + (tx - sx) * ease;
                by = sy + (ty - sy) * ease - (float) Math.sin(Math.PI * t) * h * 0.035f;
                br = br * (1f - 0.35f * ease);
                if (!isGoal && !outOfBounds && t > 0.82f) {
                    // goleiro espalma: bola desvia para o lado
                    float dt = (t - 0.82f) / 0.18f;
                    bx += (keeperSide == 1 ? (shotSide == 0 ? -1 : 1) : (keeperSide == 0 ? -1 : 1)) * dt * w * 0.22f;
                    by -= dt * h * 0.03f;
                }
            }
            // sombra da bola
            p.setColor(0x33000000);
            c.drawOval(new RectF(bx - br * 0.9f, h * 0.93f, bx + br * 0.9f, h * 0.955f), p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(bx, by, br, p);
            p.setColor(0xFF1A2030);
            c.drawCircle(bx, by, br * 0.30f, p);
            for (int i = 0; i < 5; i++) {
                double a = i * 2 * Math.PI / 5 - Math.PI / 2 + now / 300.0;
                c.drawCircle(bx + (float) Math.cos(a) * br * 0.66f, by + (float) Math.sin(a) * br * 0.66f, br * 0.15f, p);
            }

            // ===== placar =====
            txt.setTextAlign(Paint.Align.LEFT);
            txt.setTypeface(heavy);
            txt.setColor(Color.WHITE);
            txt.setTextSize(w * 0.058f);
            c.drawText("PENALTIS", w * 0.05f, h * 0.075f, txt);
            txt.setTypeface(med);
            txt.setTextSize(w * 0.036f);
            txt.setColor(0xFF9FB6C9);
            c.drawText("APKito · estadio lleno", w * 0.05f, h * 0.10f, txt);
            txt.setTextAlign(Paint.Align.RIGHT);
            txt.setTypeface(heavy);
            txt.setTextSize(w * 0.05f);
            txt.setColor(0xFF7CE0A3);
            c.drawText(goals + (goals == 1 ? "GOL" : "GOLES"), w * 0.95f, h * 0.075f, txt);
            txt.setTypeface(med);
            txt.setTextSize(w * 0.035f);
            txt.setColor(0xFFE8C15A);
            int kot = Math.min(KICKS, kick + (state == AIM ? 1 : 0));
            c.drawText("Lanzamiento" + kot + "de" + KICKS, w * 0.95f, h * 0.102f, txt);

            // indicador de cobranças (bolinhas)
            for (int i = 0; i < KICKS; i++) {
                float cx = w * 0.50f - (KICKS - 1) * w * 0.022f + i * w * 0.044f;
                float cy = h * 0.126f;
                if (i < kick) { p.setColor(0xFF34D399); c.drawCircle(cx, cy, w * 0.010f, p); }
                else if (i == kick && state != OVER) { p.setColor(0xFFF8FAFC); c.drawCircle(cx, cy, w * 0.010f, p); }
                else { p.setColor(0x55FFFFFF); c.drawCircle(cx, cy, w * 0.008f, p); }
            }

            // ===== textos de estado =====
            txt.setTextAlign(Paint.Align.CENTER);
            if (state == AIM) {
                float a = 0.65f + 0.35f * (float) Math.sin(now / 320.0);
                txt.setTypeface(heavy);
                txt.setTextSize(w * 0.045f);
                txt.setColor(Color.argb((int) (255 * a), 255, 255, 255));
                if (kick == 0) c.drawText("TOCA LA ESQUINA DE LA PORTERÍA PARA CHUTAR", w / 2f, h * 0.72f, txt);
                else c.drawText("Elige el lado de la próxima tanda", w / 2f, h * 0.72f, txt);
                txt.setTextSize(w * 0.032f);
                txt.setTypeface(med);
                txt.setColor(0xCCFFFFFF);
                c.drawText("arriba = alto  ·  abajo = raso  ·  centro = al portero", w / 2f, h * 0.755f, txt);
            } else if (state == RESULT) {
                String msg = isGoal ? "¡GOL!" : (outOfBounds ? "¡FUERA!" : "¡QUÉ PARADA!");
                int col = isGoal ? 0xFF34D399 : 0xFFF87171;
                txt.setTypeface(heavy);
                txt.setTextSize(w * 0.15f);
                txt.setColor(col);
                c.drawText(msg, w / 2f, h * 0.74f, txt);
                txt.setTextSize(w * 0.04f);
                txt.setColor(0xFFE2E8F0);
                txt.setTypeface(med);
                c.drawText(isGoal ? "¡El balón entra en la portería!" : (outOfBounds ? "La envió por encima del larguero..." : "El portero adivinó el lado."), w / 2f, h * 0.785f, txt);
            } else if (state == OVER) {
                p.setColor(0xCC050B14);
                c.drawRect(0, 0, w, h, p);
                txt.setTypeface(heavy);
                txt.setTextSize(w * 0.065f);
                txt.setColor(0xFFE8C15A);
                c.drawText("FIN DEL PARTIDO", w / 2f, h * 0.30f, txt);
                txt.setTextSize(w * 0.20f);
                txt.setColor(Color.WHITE);
                c.drawText(goals + "/" + KICKS, w / 2f, h * 0.45f, txt);
                String msg;
                if (goals == 5) msg = "¡PERFECTO! ¡Eres un goleador!";
                else if (goals == 4) msg = "¡Crack! Casi perfecto.";
                else if (goals == 3) msg = "¡Bien! Eres decisivo en los lanzamientos.";
                else if (goals == 2) msg = "Nada mal — entrena el lado opuesto.";
                else if (goals == 1) msg = "Esta vez, el portero se ha salido con la suya.";
                else msg = "Cero goles... ¡Intenta variar los lados!";
                txt.setTypeface(med);
                txt.setTextSize(w * 0.042f);
                txt.setColor(0xFFE2E8F0);
                c.drawText(msg, w / 2f, h * 0.52f, txt);
                txt.setTypeface(heavy);
                txt.setTextSize(w * 0.048f);
                txt.setColor(0xFF7CE0A3);
                c.drawText("TOCA PARA VOLVER A JUGAR", w / 2f, h * 0.68f, txt);
            }

            // transições
            if (state == SHOT) {
                if (now - shotStart >= 620) {
                    state = RESULT; resultStart = now;
                    if (isGoal) goals++; else misses++;
                }
                postInvalidateOnAnimation();
            } else if (state == RESULT) {
                if (now - resultStart >= 1350) {
                    kick++;
                    if (kick >= KICKS) { state = OVER; }
                    else { state = AIM; aimStart = now; keeperSide = 1; keeperHigh = false; }
                }
                postInvalidateOnAnimation();
            } else if (state == AIM || state == OVER) {
                postInvalidateOnAnimation();
            }
        }
    }
}
