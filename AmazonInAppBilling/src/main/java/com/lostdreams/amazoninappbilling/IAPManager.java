package com.lostdreams.amazoninappbilling;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import com.amazon.device.iap.PurchasingListener;
import com.amazon.device.iap.PurchasingService;
import com.amazon.device.iap.model.FulfillmentResult;
import com.amazon.device.iap.model.ProductDataResponse;
import com.amazon.device.iap.model.PurchaseResponse;
import com.amazon.device.iap.model.PurchaseUpdatesResponse;
import com.amazon.device.iap.model.UserDataResponse;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class IAPManager {

    private static  IAPManager s_IAPManager;

    private final String TAG = "AMAZON_IAP";
    private final Activity m_Activity;
    private final Context m_AppContext;
    private BillingClientListener m_BillingClientListener;
    private PurchasingListener m_PurchasingListener;

    private boolean m_IsInitialized = false;

    public  static  void InitializeIAPManager(Activity activity){
        if(s_IAPManager == null){
            s_IAPManager = new IAPManager(activity);
        }
    }

    public  static IAPManager GetInstance(){
        return  s_IAPManager;
    }

    public IAPManager(Activity activity) {
        this.m_Activity = activity;
        this.m_AppContext = m_Activity.getApplicationContext();
        Initialize();
    }

    public void Initialize() {
        if (m_IsInitialized)
            return;

        this.m_Activity.runOnUiThread(() ->
        {
            Log.i(TAG, "Initializing Billing Library");

            m_PurchasingListener = new PurchasingListener() {
                @Override
                public void onUserDataResponse(UserDataResponse userDataResponse) {
                    try {
                        JSONObject response = userDataResponse.toJSON();
                        m_BillingClientListener.OnUserDataResponse(response.toString());
                        Log.i(TAG, "User Data Response :" + response);
                    } catch (JSONException e) {
                        Log.i(TAG, "User Data Response :" + e.getMessage());
                    }
                }

                @Override
                public void onProductDataResponse(ProductDataResponse productDataResponse) {
                    try {
                        JSONObject response = productDataResponse.toJSON();
                        m_BillingClientListener.OnProductDataResponse(response.toString());
                        Log.i(TAG, "Product Data Response :" + response);
                    } catch (JSONException e) {
                        Log.i(TAG, "Product Data Response :" + e.getMessage());
                    }
                }

                @Override
                public void onPurchaseResponse(PurchaseResponse purchaseResponse) {
                    try {
                        JSONObject response = purchaseResponse.toJSON();
                        m_BillingClientListener.OnPurchaseResponse(response.toString());
                        Log.i(TAG, "Purchase Response :" + response);
                    } catch (JSONException e) {
                        Log.i(TAG, "Purchase Response :" + e.getMessage());
                    }
                }

                @Override
                public void onPurchaseUpdatesResponse(PurchaseUpdatesResponse purchaseUpdatesResponse) {
                    try {
                        JSONObject response = purchaseUpdatesResponse.toJSON();
                        m_BillingClientListener.OnPurchaseUpdateResponse(response.toString());
                        Log.i(TAG, "Purchase Update Data Response :" + response);
                    } catch (JSONException e) {
                        Log.i(TAG, "Purchase Update Data Response :" + e.getMessage());
                    }
                }
            };

            PurchasingService.registerListener(this.m_Activity, m_PurchasingListener);
            PurchasingService.enablePendingPurchases();

            this.m_IsInitialized = true;

            Log.i(TAG, "Amazon IAP Initialization Complete");
        });
    }

    public void RegisterListener(BillingClientListener billingClientListener){
        this.m_BillingClientListener = billingClientListener;
        this.m_BillingClientListener.OnInitializationComplete();
    }

    public void GetUserData() {
        if (!m_IsInitialized)
        {
            Log.i(TAG,"IAPManager not initialized");
            return;
        }
        this.m_Activity.runOnUiThread(() ->
        {
            PurchasingService.getUserData();
            Log.i(TAG, "Requesting User Data..");
        });
    }

    public void QueryProducts(String[] productIds) {
        if (!m_IsInitialized)
        {
            Log.i(TAG,"IAPManager not initialized");
            return;
        }
        this.m_Activity.runOnUiThread(() ->
        {
            Set<String> skuSet = new HashSet<>();
            Collections.addAll(skuSet, productIds);
            PurchasingService.getProductData(skuSet);
            Log.i(TAG, "Querying Products..");
        });
    }

    public void Purchase(String productID) {
        if (!m_IsInitialized)
        {
            Log.i(TAG,"IAPManager not initialized");
            return;
        }
        this.m_Activity.runOnUiThread(() ->
        {
            PurchasingService.purchase(productID);
            Log.i(TAG, "Purchasing Product : " + productID);
        });
    }

    public void RestorePurchases(boolean listAll) {
        if (!m_IsInitialized)
        {
            Log.i(TAG,"IAPManager not initialized");
            return;
        }
        this.m_Activity.runOnUiThread(() ->
        {
            PurchasingService.getPurchaseUpdates(listAll);
            Log.i(TAG, "Restoring Purchases : Complete List : " + listAll);
        });
    }

    public void NotifyFulfillment(String productID, String receiptID) {
        if (!m_IsInitialized)
        {
            Log.i(TAG,"IAPManager not initialized");
            return;
        }
        this.m_Activity.runOnUiThread(() ->
        {
            PurchasingService.notifyFulfillment(receiptID, FulfillmentResult.FULFILLED);
            Log.i(TAG, "Notifying Fulfillment of " + productID + " " + receiptID);
        });
    }
}
