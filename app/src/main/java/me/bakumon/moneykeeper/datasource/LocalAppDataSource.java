package me.bakumon.moneykeeper.datasource;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import io.reactivex.BackpressureStrategy;
import io.reactivex.Completable;
import io.reactivex.Flowable;
import me.bakumon.moneykeeper.App;
import me.bakumon.moneykeeper.ConfigManager;
import me.bakumon.moneykeeper.Constants;
import me.bakumon.moneykeeper.R;
import me.bakumon.moneykeeper.database.AppDatabase;
import me.bakumon.moneykeeper.database.entity.DaySumMoneyBean;
import me.bakumon.moneykeeper.database.entity.Record;
import me.bakumon.moneykeeper.database.entity.RecordType;
import me.bakumon.moneykeeper.database.entity.RecordWithType;
import me.bakumon.moneykeeper.database.entity.SumMoneyBean;
import me.bakumon.moneykeeper.database.entity.TypeSumMoneyBean;
import me.bakumon.moneykeeper.ui.addtype.TypeImgBean;
import me.bakumon.moneykeeper.utill.BackupUtil;
import me.bakumon.moneykeeper.utill.DateUtils;
import me.bakumon.moneykeeper.utill.LogUtils;
import timber.log.Timber;

/**
 * 数据源本地实现类
 *
 * @author Bakumon https://bakumon.me
 */
public class LocalAppDataSource implements AppDataSource {
    private final AppDatabase mAppDatabase;

    public LocalAppDataSource(AppDatabase appDatabase) {
        mAppDatabase = appDatabase;
        Timber.d("LocalAppDataSource 初始化完成");
    }

    /**
     * 自动备份
     */
    private void autoBackup() throws Exception {
        if (ConfigManager.isAutoBackup()) {
            boolean isSuccess = BackupUtil.autoBackup();
            if (isSuccess) {
                LogUtils.db("BACKUP", "record", "自动备份成功");
            } else {
                LogUtils.e("BACKUP", "自动备份失败");
                throw new BackupFailException();
            }
        }
    }

    /**
     * 自动备份（必要数据）
     */
    private void autoBackupForNecessary() throws Exception {
        if (ConfigManager.isAutoBackup()) {
            boolean isSuccess = BackupUtil.autoBackupForNecessary();
            if (isSuccess) {
                LogUtils.db("BACKUP", "type", "必要数据备份成功");
            } else {
                LogUtils.e("BACKUP", "必要数据备份失败");
                throw new BackupFailException();
            }
        }
    }

    @Override
    public Flowable<List<RecordType>> getAllRecordType() {
        Timber.d("获取所有记账类型");
        return mAppDatabase.recordTypeDao().getAllRecordTypes();
    }

    @Override
    public Completable initRecordTypes() {
        return Completable.fromAction(() -> {
            Timber.d("初始化记账类型");
            if (mAppDatabase.recordTypeDao().getRecordTypeCount() < 1) {
                mAppDatabase.recordTypeDao().insertRecordTypes(RecordTypeInitCreator.createRecordTypeData());
                autoBackupForNecessary();
                LogUtils.i("记账类型初始化完成");
            }
        });
    }

    @Override
    public Completable deleteRecord(Record record) {
        return Completable.fromAction(() -> {
            Timber.d("删除记账记录：id=%d", record.id);
            mAppDatabase.recordDao().deleteRecord(record);
            autoBackup();
        });
    }

    @Override
    public Flowable<List<RecordWithType>> getCurrentMonthRecordWithTypes() {
        Date dateFrom = DateUtils.getCurrentMonthStart();
        Date dateTo = DateUtils.getCurrentMonthEnd();
        Timber.d("获取本月记账记录：%s - %s", dateFrom, dateTo);
        return mAppDatabase.recordDao().getRangeRecordWithTypes(dateFrom, dateTo, Constants.Pagination.MAX_RECORDS);
    }

    @Override
    public Flowable<List<RecordWithType>> getRecordWithTypes(Date dateFrom, Date dateTo, int type) {
        return mAppDatabase.recordDao().getRangeRecordWithTypes(dateFrom, dateTo, type);
    }

    @Override
    public Flowable<List<RecordWithType>> getRecordWithTypes(Date dateFrom, Date dateTo, int type, int typeId) {
        return mAppDatabase.recordDao().getRangeRecordWithTypes(dateFrom, dateTo, type, typeId);
    }

    @Override
    public Flowable<List<RecordWithType>> getRecordWithTypesSortMoney(Date dateFrom, Date dateTo, int type, int typeId) {
        return mAppDatabase.recordDao().getRecordWithTypesSortMoney(dateFrom, dateTo, type, typeId);
    }

    @Override
    public Completable insertRecord(Record record) {
        return Completable.fromAction(() -> {
            Timber.d("插入记账记录：%s", record);
            mAppDatabase.recordDao().insertRecord(record);
            autoBackup();
            LogUtils.db("INSERT", "record", "id=" + record.id);
        });
    }

    @Override
    public Completable updateRecord(Record record) {
        return Completable.fromAction(() -> {
            Timber.d("更新记账记录：id=%d", record.id);
            mAppDatabase.recordDao().updateRecords(record);
            autoBackup();
        });
    }

    @Override
    public Completable sortRecordTypes(List<RecordType> recordTypes) {
        return Completable.fromAction(() -> {
            if (recordTypes != null && recordTypes.size() > 1) {
                List<RecordType> sortTypes = new ArrayList<>();
                for (int i = 0; i < recordTypes.size(); i++) {
                    RecordType type = recordTypes.get(i);
                    if (type.ranking != i) {
                        type.ranking = i;
                        sortTypes.add(type);
                    }
                }
                if (!sortTypes.isEmpty()) {
                    RecordType[] typeArray = new RecordType[sortTypes.size()];
                    mAppDatabase.recordTypeDao().updateRecordTypes(sortTypes.toArray(typeArray));
                    autoBackup();
                    LogUtils.d("记账类型排序完成");
                }
            }
        });
    }

    @Override
    public Completable deleteRecordType(RecordType recordType) {
        return Completable.fromAction(() -> {
            Timber.d("删除记账类型：id=%d, name=%s", recordType.id, recordType.name);
            if (mAppDatabase.recordDao().getRecordCountWithTypeId(recordType.id) > 0) {
                recordType.state = RecordType.STATE_DELETED;
                mAppDatabase.recordTypeDao().updateRecordTypes(recordType);
                LogUtils.d("记账类型已标记为删除（有相关记录）");
            } else {
                mAppDatabase.recordTypeDao().deleteRecordType(recordType);
                LogUtils.d("记账类型已删除（无相关记录）");
            }
            autoBackup();
        });
    }

    @Override
    public Flowable<List<RecordType>> getRecordTypes(int type) {
        return mAppDatabase.recordTypeDao().getRecordTypes(type);
    }

    @Override
    public Flowable<List<TypeImgBean>> getAllTypeImgBeans(int type) {
        return Flowable.create(e -> {
            List<TypeImgBean> beans = TypeImgListCreator.createTypeImgBeanData(type);
            e.onNext(beans);
            e.onComplete();
        }, BackpressureStrategy.BUFFER);
    }

    @Override
    public Completable addRecordType(int type, String imgName, String name) {
        return Completable.fromAction(() -> {
            Timber.d("添加记账类型：type=%d, name=%s", type, name);
            RecordType recordType = mAppDatabase.recordTypeDao().getTypeByName(type, name);
            if (recordType != null) {
                if (recordType.state == RecordType.STATE_DELETED) {
                    recordType.state = RecordType.STATE_NORMAL;
                    recordType.ranking = System.currentTimeMillis();
                    recordType.imgName = imgName;
                    mAppDatabase.recordTypeDao().updateRecordTypes(recordType);
                    LogUtils.d("恢复已删除的记账类型");
                } else {
                    throw new IllegalStateException(name + App.getINSTANCE().getString(R.string.toast_type_is_exist));
                }
            } else {
                RecordType insertType = new RecordType(name, imgName, type, System.currentTimeMillis());
                mAppDatabase.recordTypeDao().insertRecordTypes(insertType);
                LogUtils.d("新增记账类型成功");
            }
            autoBackup();
        });
    }

    @Override
    public Completable updateRecordType(RecordType oldRecordType, RecordType recordType) {
        return Completable.fromAction(() -> {
            Timber.d("更新记账类型：id=%d", recordType.id);
            String oldName = oldRecordType.name;
            String oldImgName = oldRecordType.imgName;
            if (!TextUtils.equals(oldName, recordType.name)) {
                RecordType recordTypeFromDb = mAppDatabase.recordTypeDao().getTypeByName(recordType.type, recordType.name);
                if (recordTypeFromDb != null) {
                    if (recordTypeFromDb.state == RecordType.STATE_DELETED) {
                        recordTypeFromDb.state = RecordType.STATE_NORMAL;
                        recordTypeFromDb.name = recordType.name;
                        recordTypeFromDb.imgName = recordType.imgName;
                        recordTypeFromDb.ranking = System.currentTimeMillis();

                        mAppDatabase.recordTypeDao().updateRecordTypes(recordTypeFromDb);

                        List<Record> recordsWithOldType = mAppDatabase.recordDao().getRecordsWithTypeId(oldRecordType.id);
                        if (recordsWithOldType != null && recordsWithOldType.size() > 0) {
                            for (Record record : recordsWithOldType) {
                                record.recordTypeId = recordTypeFromDb.id;
                            }
                            mAppDatabase.recordDao().updateRecords(recordsWithOldType.toArray(new Record[recordsWithOldType.size()]));
                        }

                        mAppDatabase.recordTypeDao().deleteRecordType(oldRecordType);
                        LogUtils.d("记账类型更新并迁移相关记录");
                    } else {
                        throw new IllegalStateException(recordType.name + App.getINSTANCE().getString(R.string.toast_type_is_exist));
                    }
                } else {
                    mAppDatabase.recordTypeDao().updateRecordTypes(recordType);
                }
            } else if (!TextUtils.equals(oldImgName, recordType.imgName)) {
                mAppDatabase.recordTypeDao().updateRecordTypes(recordType);
            }
            autoBackup();
        });
    }

    @Override
    public Flowable<List<SumMoneyBean>> getCurrentMonthSumMoney() {
        Date dateFrom = DateUtils.getCurrentMonthStart();
        Date dateTo = DateUtils.getCurrentMonthEnd();
        return mAppDatabase.recordDao().getSumMoney(dateFrom, dateTo);
    }

    @Override
    public Flowable<List<SumMoneyBean>> getMonthSumMoney(Date dateFrom, Date dateTo) {
        return mAppDatabase.recordDao().getSumMoney(dateFrom, dateTo);
    }

    @Override
    public Flowable<List<DaySumMoneyBean>> getDaySumMoney(int year, int month, int type) {
        Date dateFrom = DateUtils.getMonthStart(year, month);
        Date dateTo = DateUtils.getMonthEnd(year, month);
        return mAppDatabase.recordDao().getDaySumMoney(dateFrom, dateTo, type);
    }

    @Override
    public Flowable<List<TypeSumMoneyBean>> getTypeSumMoney(Date from, Date to, int type) {
        return mAppDatabase.recordDao().getTypeSumMoney(from, to, type);
    }
}
