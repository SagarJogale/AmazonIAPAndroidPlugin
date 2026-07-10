package com.lostdreams.amazoninappbilling;

public interface BillingClientListener {

    void OnInitializationComplete();
    void OnUserDataResponse(String response);
    void OnProductDataResponse(String response);
    void OnPurchaseResponse(String response);
    void OnPurchaseUpdateResponse(String response);
}
