package com.example.musicweb.common.constants;

public class RedisKeyConstants {
    private RedisKeyConstants() {}

    public static final String USER_INFO = "WM_COURSE:USER:INFO:%s";
    public static final String TOPICS_BY_TYPE = "WM_COURSE:TOPICS:LIST:%s";
    public static final String USER_ACCESS_JTI = "WM_COURSE:USER:ACCESS:JTI:%s";
    public static final String USER_BLACK_LIST = "WM_COURSE:USER:BLACK_LIST:%s";
    public static final String SUBS_PLAN_DETAIL =  "WM_COURSE:SUBS_PLAN:DETAIL:%s";
    public static final String TRANSACTION_QRCODE = "WM_COURSE:TRANSACTION:QRCODE:%s";
    public static final String SUBSCRIPTION_PLANS_MAP_KEY =  "WM_COURSE:SUBSCRIPTION_PLANS:ALL";
    public static final String PAYMENT_ACCOUNT_MAP_KEY = "WM_COURSE:PAYMENT_ACCOUNT:ALL";

    public static String getUserBlackListKey(Long userId) {
        return String.format(USER_BLACK_LIST, userId);
    }


    public static String getUserInfoKey(Long userId) {
        return String.format(USER_INFO, userId);
    }

    public static String getTopicsByTypeKey(String typeKey) {
        return String.format(TOPICS_BY_TYPE, typeKey);
    }

    public static String getUserAccessJtiKey(Long userId) {
        return String.format(USER_ACCESS_JTI, userId);
    }

    public static String getSubscriptionPlanKey(Long userId) {return String.format(SUBS_PLAN_DETAIL, userId);}

    public static String getTransQRCodeKey(String transKey) {return String.format(TRANSACTION_QRCODE, transKey);}

    public static String getSubscriptionPlansMapKey() {return SUBSCRIPTION_PLANS_MAP_KEY;}

    public static String getPaymentAccountMapKey() {return PAYMENT_ACCOUNT_MAP_KEY;}
}
