package zeev.fraiman.brownianmotion;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BrownianMotionView extends View {

    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint();
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private boolean isRunning = false;
    private boolean hasStarted = false;
    private long stepTime = 100;
    private int bottomBoundary = -1; // -1 means full height

    private Bitmap bitmap;
    private Canvas bitmapCanvas;

    public BrownianMotionView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
    }

    public void setBottomBoundary(int boundary) {
        this.bottomBoundary = boundary;
    }

    public void setStepTime(long stepTime) {
        this.stepTime = stepTime;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (bitmap != null) {
            bitmap.recycle();
        }
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        bitmapCanvas = new Canvas(bitmap);
        bitmapCanvas.drawColor(Color.WHITE);
        if (bottomBoundary == -1) {
            bottomBoundary = h;
        }
    }

    public void start(int numParticles, float stepSize, long stepTime) {
        reset();
        this.stepTime = stepTime;
        if (getWidth() == 0 || getHeight() == 0) {
            post(() -> start(numParticles, stepSize, stepTime));
            return;
        }
        for (int i = 0; i < numParticles; i++) {
            int startX = random.nextInt(getWidth());
            int startY = random.nextInt(getEffectiveHeight());
            particles.add(new Particle(startX, startY, stepSize));
        }
        hasStarted = true;
        resume();
    }

    public void stop() {
        isRunning = false;
        handler.removeCallbacksAndMessages(null);
    }

    public void resume() {
        if (hasStarted) {
            isRunning = true;
            scheduleNextStep();
        }
    }

    public void reset() {
        stop();
        hasStarted = false;
        particles.clear();
        if (bitmapCanvas != null) {
            bitmapCanvas.drawColor(Color.WHITE);
        }
        invalidate();
    }

    public boolean isRunning() {
        return isRunning;
    }

    public boolean isStopped() {
        return hasStarted && !isRunning;
    }

    private int getEffectiveHeight() {
        return (bottomBoundary > 0 && bottomBoundary < getHeight()) ? bottomBoundary : getHeight();
    }

    private void scheduleNextStep() {
        handler.postDelayed(() -> {
            if (isRunning) {
                invalidate();
                scheduleNextStep();
            }
        }, stepTime);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        for (Particle particle : particles) {
            if (isRunning) {
                particle.move();
            }
            particle.draw(bitmapCanvas, paint);
        }

        canvas.drawBitmap(bitmap, 0, 0, null);
    }

    private class Particle {
        private float x, y;
        private float prevX, prevY;
        private float dx, dy;
        private final float stepSize;
        private final int color;

        Particle(float startX, float startY, float stepSize) {
            this.x = startX;
            this.y = startY;
            this.prevX = startX;
            this.prevY = startY;
            this.stepSize = stepSize;
            this.color = Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
            randomizeDirection();
        }

        void randomizeDirection() {
            dx = (random.nextFloat() - 0.5f) * stepSize * 2;
            dy = (random.nextFloat() - 0.5f) * stepSize * 2;
        }

        void move() {
            prevX = x;
            prevY = y;

            float nextX = x + dx;
            float nextY = y + dy;

            if (nextX <= 0 || nextX >= getWidth()) {
                dx = -dx;
                nextX = x + dx;
            }
            if (nextY <= 0 || nextY >= getEffectiveHeight()) {
                dy = -dy;
                nextY = y + dy;
            }

            x = nextX;
            y = nextY;
        }

        void draw(Canvas canvas, Paint paint) {
            paint.setColor(color);
            canvas.drawLine(prevX, prevY, x, y, paint);
        }
    }
}
