package eg.istamea.app;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Qibla compass: bearing to the Kaaba from the device's heading. */
public class QiblaActivity extends BaseActivity implements SensorEventListener {

    private static final double KAABA_LAT = 21.4225, KAABA_LON = 39.8262;

    private SensorManager sensors;
    private TextView degrees, status;
    private CompassView compass;
    private float[] accel = new float[3], magnet = new float[3];
    private boolean hasAccel, hasMagnet;
    private float smoothed = -1;

    @Override protected void build() {
        setHeader("القبلة", Prefs.placeName(this));

        LinearLayout wrap = Ui.column(this);
        wrap.setPadding(Ui.dp(this, 14), Ui.dp(this, 18), Ui.dp(this, 14), Ui.dp(this, 14));
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);

        double bearing = bearing();
        degrees = Ui.bold(this, Arabic.digits((int) Math.round(bearing)) + "°", 30, Ui.PRIMARY);
        degrees.setGravity(Gravity.CENTER);
        status = Ui.text(this, "اتجاه القبلة من مكانك — حرّك الموبايل بشكل رقم ٨ لو الاتجاه مش ثابت", 12, Ui.MUTED);
        status.setGravity(Gravity.CENTER);

        compass = new CompassView(this, bearing);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 300));
        clp.setMargins(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));

        wrap.addView(compass, clp);
        wrap.addView(degrees);
        wrap.addView(status);

        TextView hint = Ui.text(this, "القبلة محسوبة من إحداثيات " + Prefs.placeName(this) + ". لو المسافة بعيدة غيّر المدينة من تبويب المواقيت.", 11, Ui.MUTED);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, Ui.dp(this, 12), 0, 0);
        wrap.addView(hint);

        body.addView(wrap, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private double bearing() {
        double lat1 = Math.toRadians(Prefs.lat(this));
        double lon1 = Math.toRadians(Prefs.lon(this));
        double lat2 = Math.toRadians(KAABA_LAT);
        double lon2 = Math.toRadians(KAABA_LON);
        double dLon = lon2 - lon1;
        double y = Math.sin(dLon) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);
        double deg = Math.toDegrees(Math.atan2(y, x));
        return (deg + 360) % 360;
    }

    @Override protected void onResume() {
        super.onResume();
        sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensors != null) {
            Sensor a = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            Sensor m = sensors.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            if (a != null) sensors.registerListener(this, a, SensorManager.SENSOR_DELAY_UI);
            if (m != null) sensors.registerListener(this, m, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override protected void onPause() {
        super.onPause();
        if (sensors != null) sensors.unregisterListener(this);
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            accel = lowPass(event.values.clone(), accel);
            hasAccel = true;
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            magnet = lowPass(event.values.clone(), magnet);
            hasMagnet = true;
        }
        if (!hasAccel || !hasMagnet) return;
        float[] r = new float[9], values = new float[3];
        if (!SensorManager.getRotationMatrix(r, null, accel, magnet)) return;
        SensorManager.getOrientation(r, values);
        float heading = (float) ((Math.toDegrees(values[0]) + 360) % 360);
        if (smoothed < 0) smoothed = heading;
        float diff = ((heading - smoothed + 540) % 360) - 180;
        smoothed = (smoothed + diff * 0.18f + 360) % 360;
        if (compass != null) compass.setHeading(smoothed);
        if (degrees != null) {
            double target = bearing();
            double rel = ((target - smoothed + 540) % 360) - 180;
            degrees.setText(Math.abs(rel) < 5 ? "على القبلة ✓" : Arabic.digits((int) Math.round(Math.abs(rel))) + "°");
        }
    }

    private float[] lowPass(float[] input, float[] output) {
        for (int i = 0; i < input.length; i++) output[i] = output[i] + 0.15f * (input[i] - output[i]);
        return output;
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    /** Simple dial drawn with the device's own canvas. */
    static class CompassView extends View {
        private final double target;
        private float heading = 0;

        CompassView(android.content.Context c, double targetBearing) {
            super(c);
            this.target = targetBearing;
        }

        void setHeading(float h) {
            heading = h;
            invalidate();
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth(), h = getHeight();
            float cx = w / 2f, cy = h / 2f;
            float radius = Math.min(w, h) / 2f - 18;
            android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            p.setStyle(android.graphics.Paint.Style.STROKE);
            p.setStrokeWidth(3);
            p.setColor(Ui.LINE);
            canvas.drawCircle(cx, cy, radius, p);

            // cardinal marks
            p.setStyle(android.graphics.Paint.Style.FILL);
            p.setColor(Ui.MUTED);
            p.setTextSize(34);
            p.setTextAlign(android.graphics.Paint.Align.CENTER);
            String[] marks = {"ش", "غ", "ج", "ق"};
            for (int i = 0; i < 4; i++) {
                double angle = Math.toRadians(i * 90 - heading);
                float x = (float) (cx + Math.sin(angle) * (radius - 26));
                float y = (float) (cy - Math.cos(angle) * (radius - 26)) + 12;
                canvas.drawText(marks[i], x, y, p);
            }

            // needle to qibla
            double angle = Math.toRadians(target - heading);
            float nx = (float) (cx + Math.sin(angle) * (radius - 60));
            float ny = (float) (cy - Math.cos(angle) * (radius - 60));
            p.setColor(Ui.PRIMARY);
            p.setStrokeWidth(8);
            p.setStyle(android.graphics.Paint.Style.STROKE);
            canvas.drawLine(cx, cy, nx, ny, p);

            p.setStyle(android.graphics.Paint.Style.FILL);
            p.setColor(Ui.GOLD);
            canvas.drawCircle(nx, ny, 18, p);
            p.setColor(Ui.PRIMARY);
            canvas.drawCircle(cx, cy, 10, p);

            // kaaba glyph label
            p.setColor(Ui.TEXT);
            p.setTextSize(30);
            canvas.drawText("🕋", nx, ny - 26, p);
        }
    }
}
