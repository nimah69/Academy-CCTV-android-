package ir.cctvacademy.nativeapp.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class LabHeadingTest {
    @Test fun routerLabKeepsInstructionAndDropsControlLabels() {
        assertEquals(
            "آزمایشگاه: مقصد محلی است یا از Gateway؟ IP مبدأ، Prefix و IP مقصد را وارد کن.",
            labHeading("آزمایشگاه: مقصد محلی است یا از Gateway؟ IP مبدأ، Prefix و IP مقصد را وارد کن. IP مبدأ Prefix IP مقصد بررسی", true),
        )
    }

    @Test fun cameraBodyLabKeepsOnlyTheQuestion() {
        assertEquals(
            "آزمایشگاه: برای هر نقطه کدام بدنه؟",
            labHeading("آزمایشگاه: برای هر نقطه کدام بدنه؟ ورودی داخل ساختمان —DomeBulletTurret محوطه بیرونی با IR قوی —DomeBulletTurret بررسی", true),
        )
    }

    @Test fun pingLabKeepsInstructionSentence() {
        assertEquals(
            "آزمایشگاه: شبیه‌سازی Ping و تشخیص علت خطا IP مقصد و شرایط را انتخاب کن.",
            labHeading("آزمایشگاه: شبیه‌سازی Ping و تشخیص علت خطا IP مقصد و شرایط را انتخاب کن. IP مقصد شرایط شبکه همه چیز سالم ICMP در فایروال مسدود VLAN اشتباه دستگاه خاموش است شبیه‌سازی Ping", true),
        )
    }

    @Test fun titleWithoutControlsOrTrailingTextIsUnchanged() {
        assertEquals("آزمایشگاه: چک‌لیست هر مورد را تیک بزن.", labHeading("آزمایشگاه: چک‌لیست هر مورد را تیک بزن.", true))
        assertEquals("کارگاه: متن. ادامه", labHeading("کارگاه: متن. ادامه", false))
    }
}
