package eg.istamea.app;

import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** What changed in each version. */
public class ChangelogActivity extends BaseActivity {

    @Override protected void build() {
        setHeader("التحديثات", "النسخة الحالية " + Arabic.digits(BuildConfig.VERSION_NAME));

        ScrollView scroll = new ScrollView(this);
        LinearLayout box = Ui.column(this);
        int p = Ui.dp(this, 12);
        box.setPadding(p, p, p, Ui.dp(this, 24));

        String[][] versions = {
                {"1.1", "١٩ ديسمبر ٢٠٢٦", "المصحف كامل بالرسم العثماني · آية اليوم · المفضلة · التحميل للاستماع بدون إنترنت · الختمة · السبحة · القبلة · الحفظ · أشهر التلاوات · الأحاديث · أسماء الله الحسنى · البحث · الوضع الليلي وحجم الخط · وردي اليومي وإحصائيات الاستماع"},
                {"1.0", "١٩ ديسمبر ٢٠٢٦", "أول نسخة: القرآن بصوت ١٦٣ قارئًا (ترتيل وتجويد)، الأذكار كاملة بعدّادات، مواقيت الصلاة بالثواني مع أذان حقيقي، وتحديث جوّه التطبيق"},
        };

        for (String[] v : versions) {
            LinearLayout card = Ui.card(this);
            LinearLayout top = Ui.row(this);
            top.addView(Ui.bold(this, "النسخة " + Arabic.digits(v[0]), 15, Ui.PRIMARY),
                    Ui.lpW(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            top.addView(Ui.text(this, v[1], 11, Ui.MUTED));
            card.addView(top);
            TextView body = Ui.text(this, v[2], 13, Ui.TEXT);
            body.setLineSpacing(Ui.dp(this, 5), 1f);
            body.setPadding(0, Ui.dp(this, 6), 0, 0);
            card.addView(body);
            box.addView(card);
            box.addView(Ui.space(this, 8));
        }

        scroll.addView(box);
        body.addView(scroll, Ui.lpW(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
    }
}
