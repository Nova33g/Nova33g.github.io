package eg.istamea.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import java.io.File;

/** Update dialog, download and install. */
public final class UpdateUi {

    public static void offer(final Activity activity, final UpdateChecker.Info info, final boolean manual) {
        StringBuilder sb = new StringBuilder();
        sb.append("نسخة جديدة: ").append(Arabic.digits(info.name)).append("\n\n");
        if (!info.notes.isEmpty()) {
            sb.append("اللي اتغير:\n");
            for (String n : info.notes) sb.append("• ").append(n).append("\n");
        }
        new AlertDialog.Builder(activity)
                .setTitle("فيه تحديث جديد")
                .setMessage(sb.toString().trim())
                .setPositiveButton("تحديث الآن", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { downloadAndInstall(activity, info); }
                })
                .setNegativeButton("بعدين", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { Prefs.setDismissedUpdate(activity, info.code); }
                })
                .show();
    }

    private static void downloadAndInstall(final Activity activity, final UpdateChecker.Info info) {
        if (info.url == null || info.url.isEmpty()) {
            Toast.makeText(activity, "رابط التحديث مش موجود", Toast.LENGTH_LONG).show();
            return;
        }
        if (Build.VERSION.SDK_INT >= 26 && !activity.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(activity, "اسمح للتطبيق بتثبيت التحديثات", Toast.LENGTH_LONG).show();
            try {
                Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + activity.getPackageName()));
                activity.startActivity(i);
            } catch (Exception ignored) { }
            return;
        }
        final android.app.ProgressDialog progress = new android.app.ProgressDialog(activity);
        progress.setMessage("بنزّل التحديث…");
        progress.setCancelable(false);
        progress.show();
        new Thread(new Runnable() {
            @Override public void run() {
                final File target = new File(activity.getFilesDir(), "update.apk");
                try {
                    UpdateChecker.download(info.url, target);
                    final String problem = verify(activity, target);
                    activity.runOnUiThread(new Runnable() {
                        @Override public void run() {
                            progress.dismiss();
                            if (problem != null) {
                                Toast.makeText(activity, problem, Toast.LENGTH_LONG).show();
                                target.delete();
                                return;
                            }
                            install(activity, target);
                        }
                    });
                } catch (final Exception e) {
                    activity.runOnUiThread(new Runnable() {
                        @Override public void run() {
                            progress.dismiss();
                            Toast.makeText(activity, "التنزيل فشل: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    /** The downloaded APK must be this app, newer, and signed with the same key. */
    private static String verify(Context c, File apk) {
        try {
            android.content.pm.PackageManager pm = c.getPackageManager();
            android.content.pm.PackageInfo theirs = pm.getPackageArchiveInfo(apk.getAbsolutePath(),
                    android.content.pm.PackageManager.GET_SIGNATURES);
            if (theirs == null) return "الملف اللي نزل مش تطبيق صالح";
            if (!c.getPackageName().equals(theirs.packageName)) return "الملف بتاع تطبيق تاني — اترفض";
            android.content.pm.PackageInfo ours = pm.getPackageInfo(c.getPackageName(),
                    android.content.pm.PackageManager.GET_SIGNATURES);
            if (ours.signatures == null || theirs.signatures == null || ours.signatures.length == 0) {
                return "مش قادر أتحقق من توقيع التحديث";
            }
            boolean same = false;
            for (android.content.pm.Signature a : ours.signatures) {
                for (android.content.pm.Signature b : theirs.signatures) {
                    if (a.equals(b)) same = true;
                }
            }
            if (!same) return "توقيع التحديث مختلف — اترفض";
            if (theirs.versionCode <= BuildConfig.VERSION_CODE) return "النسخة اللي نزلت مش أحدث";
            return null;
        } catch (Exception e) {
            return "مش قادر أتحقق من التحديث";
        }
    }

    public static void install(Context c, File apk) {
        try {
            Uri uri = ApkProvider.uriFor(apk);
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Exception e) {
            Toast.makeText(c, "مش قادر أفتح المثبّت: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
