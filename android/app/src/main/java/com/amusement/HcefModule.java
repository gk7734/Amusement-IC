package com.amusement;

import android.app.Activity;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.nfc.NfcAdapter;
import android.nfc.cardemulation.NfcFCardEmulation;
import android.util.Log;

import com.facebook.react.bridge.ActivityEventListener;
import com.facebook.react.bridge.LifecycleEventListener;
import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;

import java.util.HashMap;
import java.util.Map;

public class HcefModule extends ReactContextBaseJavaModule implements LifecycleEventListener, ActivityEventListener {

    private final ReactApplicationContext reactContext;
    private Activity currentActivity;

    private NfcAdapter nfcAdapter = null;
    private NfcFCardEmulation nfcFCardEmulation = null;
    private ComponentName componentName = null;

    private boolean isHceFEnabled = false;
    private boolean isHceFSupport = false;
    private boolean nowUsing = false;

    // 생성자
    public HcefModule(ReactApplicationContext context) {
        super(context);
        reactContext = context;
        reactContext.addLifecycleEventListener(this);
        reactContext.addActivityEventListener(this);

        // HCE-F 지원 체크
        PackageManager manager = reactContext.getPackageManager();
        if (!manager.hasSystemFeature(PackageManager.FEATURE_NFC_HOST_CARD_EMULATION_NFCF)) {
            Log.w("HcefModule", "NFC-F Host Card Emulation feature NOT supported");
            return;
        }
        isHceFSupport = true;

        nfcAdapter = NfcAdapter.getDefaultAdapter(reactContext);
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            nfcFCardEmulation = NfcFCardEmulation.getInstance(nfcAdapter);
            componentName = new ComponentName("com.amusement", "com.amusement.AmusementService");
            if(nfcFCardEmulation != null){
                nfcFCardEmulation.registerSystemCodeForService(componentName, "4000");
                isHceFEnabled = true;
            }
        }
    }

    @Override
    public String getName() {
        return "Hcef";
    }

    @Override
    public Map<String, Object> getConstants() {
        Map<String, Object> constants = new HashMap<>();
        constants.put("support", isHceFSupport);
        constants.put("enabled", isHceFEnabled);
        return constants;
    }

    @ReactMethod
    public void enableService(String sid, Promise promise) {
        if (nfcFCardEmulation == null || componentName == null) {
            promise.reject("NULL_ERROR", "nfcFCardEmulation or componentName is null");
            return;
        }

        if (currentActivity == null) {
            promise.reject("NO_ACTIVITY", "Current activity is null");
            return;
        }

        if (!nfcFCardEmulation.setNfcid2ForService(componentName, sid)) {
            promise.reject("SET_NFCID2_FAIL", "setNfcid2ForService returned false");
            return;
        }

        if (!nfcFCardEmulation.enableService(currentActivity, componentName)) {
            promise.reject("FAIL", "enableService returned false");
            return;
        }

        nowUsing = true;
        promise.resolve(true);
    }

    @ReactMethod
    public void disableService(Promise promise) {
        if (nfcFCardEmulation == null || componentName == null) {
            promise.reject("NULL_ERROR", "nfcFCardEmulation or componentName is null");
            return;
        }

        if (currentActivity == null) {
            promise.reject("NO_ACTIVITY", "Current activity is null");
            return;
        }

        if (!nfcFCardEmulation.disableService(currentActivity)) {
            promise.reject("FAIL", "disableService returned false");
            return;
        }

        nowUsing = false;
        promise.resolve(true);
    }

    // LifecycleEventListener 구현
    @Override
    public void onHostResume() {
        if (nfcFCardEmulation != null && componentName != null && nowUsing && currentActivity != null) {
            Log.d("HcefModule", "onHostResume - enable NFC-F service");
            nfcFCardEmulation.enableService(currentActivity, componentName);
        }
    }

    @Override
    public void onHostPause() {
        if (nfcFCardEmulation != null && componentName != null && nowUsing && currentActivity != null) {
            Log.d("HcefModule", "onHostPause - disable NFC-F service");
            nfcFCardEmulation.disableService(currentActivity);
        }
    }

    @Override
    public void onHostDestroy() {
        // 필요시 정리 작업 추가
    }

    // ActivityEventListener 구현
    @Override
    public void onActivityResult(Activity activity, int requestCode, int resultCode, android.content.Intent data) {
        // 필요한 경우 구현
    }

    @Override
    public void onNewIntent(android.content.Intent intent) {
        // 필요한 경우 구현
    }
}
