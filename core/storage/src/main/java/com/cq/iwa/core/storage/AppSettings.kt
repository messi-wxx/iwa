package com.cq.iwa.core.storage

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSettings @Inject constructor() {
    var privacyAgreed by mmkvDelegate("privacy_agreed", false)
    var replaceShowWay by mmkvDelegate("updateMeterSettingWay", 2)
    var replaceInstallType by mmkvDelegate("installType", "立式")
    var replaceGroupName by mmkvDelegate("updateMeterGroupName", "")
    var readMeterGroupName by mmkvDelegate("groupName", "")
    var lastLatitude by mmkvDelegate("lat", "0")
    var lastLongitude by mmkvDelegate("lng", "0")
    var skippedUpdateVer by mmkvDelegate("skipped_update_ver", 0)
    private var identityCertifiedAccounts by mmkvDelegate("identity_certified_accounts", "")

    fun isIdentityCertified(customerCode: String, userCode: String): Boolean {
        val key = identityAccountKey(customerCode, userCode)
        return identityCertifiedAccounts.split(',').any { it == key }
    }

    fun markIdentityCertified(customerCode: String, userCode: String) {
        val key = identityAccountKey(customerCode, userCode)
        val current = identityCertifiedAccounts.split(',').filter { it.isNotBlank() }.toMutableSet()
        if (current.add(key)) {
            identityCertifiedAccounts = current.joinToString(",")
        }
    }

    private fun identityAccountKey(customerCode: String, userCode: String) = "$customerCode|$userCode"
}
