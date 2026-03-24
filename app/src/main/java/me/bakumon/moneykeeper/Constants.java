package me.bakumon.moneykeeper;

/**
 * 全局常量类
 */
public final class Constants {

    private Constants() {
        // 防止实例化
    }

    /**
     * 数据库相关
     */
    public static final class Database {
        public static final String DB_NAME = "MoneyKeeper.db";
        public static final int DB_VERSION = 1;
    }

    /**
     * 记账类型
     */
    public static final class RecordType {
        public static final int TYPE_EXPENSE = 1;
        public static final int TYPE_INCOME = 2;
        
        public static final int STATE_NORMAL = 0;
        public static final int STATE_DELETED = 1;
    }

    /**
     * 日期格式
     */
    public static final class DateFormat {
        public static final String DATE_TIME = "yyyy-MM-dd HH:mm:ss";
        public static final String DATE = "yyyy-MM-dd";
        public static final String TIME = "HH:mm";
        public static final String MONTH = "yyyy-MM";
    }

    /**
     * SharedPreferences 键
     */
    public static final class SPKeys {
        public static final String AUTO_BACKUP = "auto_backup";
        public static final String BACKUP_PATH = "backup_path";
        public static final String FIRST_LAUNCH = "first_launch";
    }

    /**
     * 请求码
     */
    public static final class RequestCodes {
        public static final int ADD_RECORD = 1001;
        public static final int EDIT_RECORD = 1002;
        public static final int ADD_TYPE = 1003;
        public static final int EDIT_TYPE = 1004;
    }

    /**
     * 分页配置
     */
    public static final class Pagination {
        public static final int PAGE_SIZE = 20;
        public static final int MAX_RECORDS = 1000;
    }
}
