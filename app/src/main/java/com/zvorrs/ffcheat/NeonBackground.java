package com.zvorrs.ffcheat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class NeonBackground extends View {
    private Paint paint;
    private List<Particle> particles;
    private Random random;
    private int width, height;
    private int[] colors = {Color.parseColor("#FF2A2A"), Color.parseColor("#00E5FF")};

    public NeonBackground(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
        particles = new ArrayList<>();
        random = new Random();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        width = w;
        height = h;
        particles.clear();
        for (int i = 0; i < 60; i++) {
            particles.add(new Particle(
                random.nextInt(w), random.nextInt(h), random.nextInt(3) + 1, colors[random.nextInt(colors.length)]
            ));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#0A0A0A"));
        for (Particle p : particles) {
            paint.setColor(p.color);
            paint.setShadowLayer(10f, 0f, 0f, p.color);
            canvas.drawCircle(p.x, p.y, p.size, paint);
            p.y -= p.speed;
            if (p.y < 0) {
                p.y = height;
                p.x = random.nextInt(width);
            }
        }
        invalidate();
    }

    private static class Particle {
        float x, y, size, speed;
        int color;
        Particle(float x, float y, float size, int color) {
            this.x = x; this.y = y; this.size = size; this.color = color;
            this.speed = new Random().nextFloat() * 3f + 1f;
        }
    }
}
