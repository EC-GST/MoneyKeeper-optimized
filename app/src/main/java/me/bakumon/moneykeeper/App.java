/*
 * Copyright 2018 Bakumon. https://github.com/Bakumon
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package me.bakumon.moneykeeper;

import android.app.Application;
import android.content.Context;

import com.jakewharton.processphoenix.ProcessPhoenix;
import com.squareup.leakcanary.LeakCanary;

import me.bakumon.moneykeeper.utill.LogUtils;
import timber.log.Timber;

/**
 * Application
 *
 * @author bakumon https://bakumon.me
 */
public class App extends Application {

    private static App INSTANCE;

    public static App getINSTANCE() {
        return INSTANCE;
    }

    public static Context getContext() {
        return getINSTANCE().getApplicationContext();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        INSTANCE = this;
        
        // 初始化日志
        if (BuildConfig.DEBUG) {
            Timber.plant(new Timber.DebugTree());
            LogUtils.setDebug(true);
        } else {
            LogUtils.setDebug(false);
        }
        
        Timber.d("Application 启动");
        
        // 内存泄漏检测
        if (LeakCanary.isInAnalyzerProcess(this)) {
            return;
        }
        LeakCanary.install(this);
        
        // 初始化配置管理
        ConfigManager.init();
        
        LogUtils.i("Application 初始化完成");
    }

    /**
     * 重启应用
     */
    public static void restartApp() {
        Timber.d("重启应用");
        ProcessPhoenix.triggerRebirth(INSTANCE);
    }
}
