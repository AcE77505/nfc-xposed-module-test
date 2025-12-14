package com.example.alpha

import android.app.AndroidAppHelper
import android.util.Log
import android.widget.Toast
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers.findAndHookMethod
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam

class HookEntry : IXposedHookLoadPackage {

   val TAG = "AlphaNfcHook"

    override fun handleLoadPackage(lpparam: LoadPackageParam) {
        try {
            findAndHookMethod(
                "android.nfc.NfcAdapter",
                lpparam.classLoader,
                "enableReaderMode",
                "android.app.Activity",
                "android.nfc.NfcAdapter\$ReaderCallback",
                Int::class.java,        // int flags
                "android.os.Bundle",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        Log.i(TAG, "enableReaderMode() hit, pkg=${lpparam.packageName}")
                        val app = AndroidAppHelper.currentApplication() ?: return
                        app.mainLooper.let { looper ->
                            android.os.Handler(looper).post {
                                Toast.makeText(app, "已执行", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )

            Log.i(TAG, "enableForegroundDispatch hook 安装成功")
        } catch (t: Throwable) {
            Log.e(TAG, "enableForegroundDispatch hook 安装失败", t)
        }
    }
}