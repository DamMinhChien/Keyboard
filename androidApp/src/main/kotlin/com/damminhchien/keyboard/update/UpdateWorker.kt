package com.damminhchien.keyboard.update

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/** Việc chạy ngầm: hỏi GitHub Releases, có bản mới thì báo bằng thông báo. Chỉ chạy khi người dùng bật. */
class UpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val version = applicationContext.packageManager
            .getPackageInfo(applicationContext.packageName, 0).versionName.orEmpty()
        val result = UpdateChecker(applicationContext, version).check(System.currentTimeMillis())
        if (result is UpdateResult.Available) UpdateNotifier(applicationContext).notifyIfNew(result.release)
        // Lỗi mạng tạm thời không cần thử lại ngay; lần định kỳ sau sẽ hỏi tiếp.
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "update_check"
        private const val INTERVAL_HOURS = 12L

        /** Đặt lịch hỏi định kỳ; gọi nhiều lần không đặt lại đồng hồ. */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<UpdateWorker>(INTERVAL_HOURS, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
