package com.amusement;

import android.nfc.cardemulation.HostNfcFService;
import android.os.Bundle;

public class AmusementService extends HostNfcFService {
    @Override
    public byte[] processNfcFPacket(byte[] commandPacket, Bundle extras) {
        // TODO: 실제 NFC-F 패킷 처리 로직 작성
        return null; // 임시: 응답 없음
    }

    @Override
    public void onDeactivated(int reason) {
        // TODO: 비활성화 시 처리할 작업
    }
}
