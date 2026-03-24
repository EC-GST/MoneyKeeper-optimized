package me.bakumon.moneykeeper.utill;

import android.util.Log;

/**
 * 统一日志工具类
 * 
 * 使用方法:
 * LogUtils.d("TAG", "message");
 * LogUtils.e("TAG", "error", exception);
 */
public final class LogUtils {

    private static final String DEFAULT_TAG = "MoneyKeeper";
    private static boolean DEBUG = BuildConfig.DEBUG;

    private LogUtils() {
        // 防止实例化
    }

    /**
     * 开启/关闭调试模式
     */
    public static void setDebug(boolean debug) {
        DEBUG = debug;
    }

    /**
     * 详细日志
     */
    public static void d(String tag, String msg) {
        if (DEBUG) {
            Log.d(tag, msg);
        }
    }

    public static void d(String msg) {
        d(DEFAULT_TAG, msg);
    }

    /**
     * 信息日志
     */
    public static void i(String tag, String msg) {
        Log.i(tag, msg);
    }

    public static void i(String msg) {
        i(DEFAULT_TAG, msg);
    }

    /**
     * 警告日志
     */
    public static void w(String tag, String msg) {
        Log.w(tag, msg);
    }

    public static void w(String msg) {
        w(DEFAULT_TAG, msg);
    }

    /**
     * 错误日志
     */
    public static void e(String tag, String msg) {
        Log.e(tag, msg);
    }

    public static void e(String tag, String msg, Throwable tr) {
        Log.e(tag, msg, tr);
    }

    public static void e(String msg, Throwable tr) {
        e(DEFAULT_TAG, msg, tr);
    }

    /**
     * 数据库操作日志
     */
    public static void db(String operation, String table, String details) {
        if (DEBUG) {
            d("DB", String.format("[%s] %s - %s", operation, table, details));
        }
    }

    /**
     * 网络请求日志
     */
    public static void http(String method, String url, long duration) {
        if (DEBUG) {
            i("HTTP", String.format("[%s] %s - %dms", method, url, duration));
        }
    }
}
