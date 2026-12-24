package com.rida.smartkeyboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.Button;

/** Canvas-rendered retro mechanical typewriter keycap. */
public class MechanicalKeyButton extends Button {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int face = 0xFFF4F4F5;
    private int rim = 0xFF9FA5AC;
    private int legend = 0xFF292B30;

    public MechanicalKeyButton(Context context) { super(context); init(); }
    public MechanicalKeyButton(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        setBackgroundColor(Color.TRANSPARENT);
        setGravity(android.view.Gravity.CENTER);
        setIncludeFontPadding(false);
        setTypeface(Typeface.SERIF, Typeface.BOLD);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        setStateListAnimator(null);
    }

    public void setMechanicalColors(int faceColor, int rimColor, int textColor) {
        face = faceColor; rim = rimColor; legend = textColor;
        setTextColor(textColor);
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        boolean wide = w > h * 1.35f;
        float cx = w / 2f, cy = h / 2f;
        float rx = wide ? Math.min(w * .47f, h * .48f) : Math.min(h * .47f, w * .47f);
        float ry = Math.min(h * .46f, wide ? h * .46f : rx);
        if (wide) rx = Math.min(w * .48f, h * 1.35f);

        // Exposed typewriter stem and its dark mechanical socket.
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF34383D);
        canvas.drawRoundRect(new RectF(cx - dp(2.4f), 0, cx + dp(2.4f), h), dp(2), dp(2), paint);
        paint.setColor(0xFFB9BEC3);
        canvas.drawRoundRect(new RectF(cx - dp(1.1f), 0, cx + dp(1.1f), h), dp(1), dp(1), paint);

        RectF cap = new RectF(cx-rx, cy-ry, cx+rx, cy+ry);
        if (isPressed()) canvas.save();
        // Soft cast shadow under the keycap.
        paint.setShader(null);
        paint.setColor(0x55000000);
        paint.setShadowLayer(dp(4), 0, dp(3), 0x66000000);
        canvas.drawOval(new RectF(cap.left, cap.top+dp(2), cap.right, cap.bottom+dp(3)), paint);
        paint.clearShadowLayer();

        // Outer chrome bezel.
        paint.setShader(new LinearGradient(0, cap.top, 0, cap.bottom,
                new int[]{0xFFFDFDFD, rim, 0xFF555B62, 0xFFD9DDE0},
                null, Shader.TileMode.CLAMP));
        canvas.drawOval(cap, paint);
        paint.setShader(null);

        // Fine dark separator ring.
        RectF innerRing = new RectF(cap.left+dp(2), cap.top+dp(2), cap.right-dp(2), cap.bottom-dp(2));
        paint.setColor(0xFF555A60);
        canvas.drawOval(innerRing, paint);

        // Porcelain / charcoal key surface.
        RectF inner = new RectF(cap.left+dp(4), cap.top+dp(4), cap.right-dp(4), cap.bottom-dp(4));
        paint.setShader(new LinearGradient(0, inner.top, 0, inner.bottom,
                new int[]{blend(face, Color.WHITE, .24f), face, blend(face, Color.BLACK, .10f)},
                null, Shader.TileMode.CLAMP));
        canvas.drawOval(inner, paint);
        paint.setShader(null);

        // Subtle top highlight.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(0x99FFFFFF);
        canvas.drawArc(inner, 195, 150, false, paint);
        paint.setStyle(Paint.Style.FILL);
        if (isPressed()) canvas.restore();

        // Button draws the accessible, selectable text legend above our custom cap.
        setTextColor(getText().toString().equals("⌫") ? Color.WHITE : legend);
        super.onDraw(canvas);
    }

    private int blend(int a, int b, float amount) {
        return Color.rgb((int)(Color.red(a)*(1-amount)+Color.red(b)*amount),
                (int)(Color.green(a)*(1-amount)+Color.green(b)*amount),
                (int)(Color.blue(a)*(1-amount)+Color.blue(b)*amount));
    }
    private float dp(float value) { return value * getResources().getDisplayMetrics().density; }
}
