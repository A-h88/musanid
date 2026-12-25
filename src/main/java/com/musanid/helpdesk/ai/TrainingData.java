package com.musanid.helpdesk.ai;

import com.musanid.helpdesk.domain.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * Seed sentences used to train the classifier (English and Arabic).
 * In a real deployment, resolved tickets would be added here to improve accuracy.
 */
public final class TrainingData {

    private TrainingData() {
    }

    public static List<TrainingExample> examples() {
        List<TrainingExample> list = new ArrayList<>();
        add(list, Category.NETWORK,
                "no internet connection in the office",
                "wifi is not working on the third floor",
                "network is very slow cannot open websites",
                "ethernet cable disconnected no network",
                "vpn does not connect from home",
                "wifi down in the meeting room",
                "cannot reach the shared drive network error",
                "الانترنت مقطوع في المكتب",
                "الواي فاي لا يعمل والشبكة بطيئة");
        add(list, Category.PRINTER,
                "printer is not printing paper jam",
                "cannot print to the second floor printer",
                "printer shows offline error",
                "scanner does not send scanned documents",
                "toner is empty need new cartridge",
                "print job stuck in the queue",
                "الطابعة لا تطبع والورق عالق",
                "الحبر انتهى في الطابعة");
        add(list, Category.ACCOUNT,
                "forgot my password cannot log in",
                "account is locked after wrong password",
                "need access to the hr system account",
                "reset password for my user account",
                "login failed username or password incorrect",
                "new employee needs a user account",
                "نسيت كلمة المرور ولا أستطيع الدخول",
                "الحساب مقفل أحتاج إعادة تعيين كلمة السر");
        add(list, Category.HARDWARE,
                "computer does not turn on",
                "laptop screen is broken",
                "keyboard and mouse not working",
                "pc is very hot and shuts down",
                "monitor shows no signal",
                "battery of the laptop does not charge",
                "الجهاز لا يشتغل والشاشة سوداء",
                "الكيبورد والماوس لا تعمل");
        add(list, Category.SOFTWARE,
                "excel crashes when opening the file",
                "need to install new software on my computer",
                "application shows error message and closes",
                "windows update failed",
                "program is very slow and freezes",
                "license expired for the design software",
                "البرنامج يتوقف ويظهر رسالة خطأ",
                "أحتاج تثبيت برنامج جديد على الجهاز");
        add(list, Category.EMAIL,
                "outlook is not receiving emails",
                "cannot send email attachment too large",
                "email inbox is full",
                "calendar meeting invitations not showing",
                "spam emails phishing message received",
                "shared mailbox access needed",
                "البريد الالكتروني لا يستقبل الرسائل",
                "لا أستطيع إرسال إيميل مع مرفق");
        return list;
    }

    private static void add(List<TrainingExample> list, Category category, String... texts) {
        for (String t : texts) {
            list.add(new TrainingExample(t, category));
        }
    }
}
