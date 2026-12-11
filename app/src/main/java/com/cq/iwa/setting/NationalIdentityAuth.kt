package com.cq.iwa.setting

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import cn.wh.auth.WAuthService
import cn.wh.auth.bean.CheckInstall
import cn.wh.auth.bean.Result
import cn.wh.auth.bean.WParams
import com.cq.iwa.BuildConfig
import java.util.UUID

/**
 * 拉起国家网络身份认证 App，业务类型 0 + mode R01（仅网络身份认证凭证）。
 * 认证结果里的凭证只交给回调，不落本地。
 */
object NationalIdentityAuth {

    const val SUCCESS = "C0000000"
    const val NOT_INSTALLED = "C0412002"
    private const val APP_PACKAGE = "cn.cyberIdentity.certification"

    fun isInstalled(activity: Activity): Boolean = CheckInstall.isAppInstalled(activity)

    fun openInstallPage(activity: Activity) {
        val brand = "${Build.MANUFACTURER} ${Build.BRAND}"
        val stores = STORE_TARGETS.sortedByDescending { store ->
            store.brands.any { brand.contains(it, ignoreCase = true) }
        }
        for (store in stores) {
            if (!isPackageInstalled(activity, store.packageName)) continue
            if (openStoreDetail(activity, store)) return
        }
    }

    private fun openStoreDetail(activity: Activity, store: StoreTarget): Boolean {
        val uris = if (store.webFirst) {
            listOfNotNull(store.webUrl) + store.detailUris
        } else {
            store.detailUris
        }
        for (uri in uris) {
            if (startView(activity, uri, store.packageName.takeUnless { uri.startsWith("https://") })) {
                return true
            }
        }
        if (!store.webFirst && store.webUrl != null) {
            return startView(activity, store.webUrl, packageName = null)
        }
        return false
    }

    private fun startView(activity: Activity, uri: String, packageName: String?): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
            packageName?.let { setPackage(it) }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            activity.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun isPackageInstalled(activity: Activity, packageName: String): Boolean {
        return try {
            activity.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    private data class StoreTarget(
        val packageName: String,
        val detailUris: List<String>,
        val webUrl: String? = null,
        val webFirst: Boolean = false,
        val brands: List<String> = emptyList(),
    )

    private val STORE_TARGETS = listOf(
        StoreTarget(
            packageName = "com.xiaomi.market",
            detailUris = listOf(
                "market://details?id=$APP_PACKAGE&back=true",
                "mimarket://details?id=$APP_PACKAGE&back=true",
            ),
            webUrl = "https://app.mi.com/details?id=$APP_PACKAGE",
            webFirst = true,
            brands = listOf("xiaomi", "redmi"),
        ),
        StoreTarget(
            packageName = "com.huawei.appmarket",
            detailUris = listOf("appmarket://details?id=$APP_PACKAGE", "market://details?id=$APP_PACKAGE"),
            brands = listOf("huawei"),
        ),
        StoreTarget(
            packageName = "com.hihonor.appmarket",
            detailUris = listOf("honormarket://details?id=$APP_PACKAGE", "market://details?id=$APP_PACKAGE"),
            brands = listOf("honor"),
        ),
        StoreTarget(
            packageName = "com.heytap.market",
            detailUris = listOf(
                "market://details?id=$APP_PACKAGE",
                "oppomarket://details?packagename=$APP_PACKAGE",
            ),
            brands = listOf("oppo", "realme", "oneplus"),
        ),
        StoreTarget(
            packageName = "com.oppo.market",
            detailUris = listOf("oppomarket://details?packagename=$APP_PACKAGE", "market://details?id=$APP_PACKAGE"),
            brands = listOf("oppo", "realme", "oneplus"),
        ),
        StoreTarget(
            packageName = "com.bbk.appstore",
            detailUris = listOf("vivomarket://details?id=$APP_PACKAGE", "market://details?id=$APP_PACKAGE"),
            brands = listOf("vivo"),
        ),
        StoreTarget(
            packageName = "com.tencent.android.qqdownloader",
            detailUris = listOf("tmast://appdetails?pname=$APP_PACKAGE"),
            webUrl = "https://a.app.qq.com/o/simple.jsp?pkgname=$APP_PACKAGE",
        ),
        StoreTarget(
            packageName = "com.android.vending",
            detailUris = listOf("market://details?id=$APP_PACKAGE"),
        ),
        StoreTarget(
            packageName = "com.sec.android.app.samsungapps",
            detailUris = listOf("samsungapps://ProductDetail/$APP_PACKAGE"),
            brands = listOf("samsung"),
        ),
    )

    fun start(activity: Activity, onResult: (Result) -> Unit) {
        val bizSeq = UUID.randomUUID().toString().replace("-", "")
        val params = WParams(
            BuildConfig.CTID_ORG_ID,
            BuildConfig.CTID_APP_ID,
            bizSeq,
            0,
            """{"mode":"R01"}""",
        )
        WAuthService(activity, params).getAuthResult { result ->
            activity.runOnUiThread { onResult(result) }
        }
    }
}
