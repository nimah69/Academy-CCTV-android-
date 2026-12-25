package ir.cctvacademy.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.cctvacademy.nativeapp.content.AcademyLab
import java.util.Locale
import kotlin.math.ceil

private data class Field(val label: String, val initial: String, val choices: List<String> = emptyList())
private fun f(label: String, initial: String) = Field(label, initial)
private fun fields(id: String): List<Field> {
    val n = f("تعداد دوربین", "10")
    val b = f("Bitrate هر دوربین (Mbps)", "4")
    return when (id) {
        "t127" -> listOf(f("تعداد دوربین","16"), b, Field("ظرفیت Uplink (Mbps)","1000",listOf("100","1000","10000")))
        "t130" -> listOf(f("تعداد دوربین","16"), b, f("سربار (٪)","15"), f("حاشیه اطمینان (٪)","25"))
        "t380" -> listOf(f("تعداد دوربین","8"), b, f("توان عملیاتی لینک (Mbps)","90"))
        "t161" -> listOf(n,b,f("روز نگهداری","30"),f("رزرو (٪)","10"))
        "t175" -> listOf(f("تعداد هارد","4"),f("ظرفیت هر هارد (TB)","4"),Field("نوع RAID","5",listOf("0","1","5","6","10")))
        "t194" -> listOf(n,b,f("ظرفیت قابل استفاده (TB)","8"))
        "t183" -> listOf(f("توان NVR (W)","50"),f("توان PoE Switch (W)","150"),f("توان مانیتور (W)","30"),f("مدت (دقیقه)","30"))
        else -> emptyList()
    }
}
private fun fmt(x: Double, digits: Int = 1) = String.format(Locale.US, "%.${digits}f", x)
internal fun chapterLabResult(id: String, v: List<Double>): String {
    if (v.any { !it.isFinite() || it < 0 } || v.isEmpty()) return "مقادیر نامعتبر است."
    fun positive(vararg indices: Int) = indices.all { v[it] > 0 }
    fun integer(i: Int) = v[i] % 1.0 == 0.0
    return when (id) {
        "t127" -> {
            if (!positive(0,1,2) || !integer(0)) return "مقادیر نامعتبر است."
            val base=v[0]*v[1]; val over=base*1.15; val total=over*1.25; val pct=total/v[2]*100
            "پایه: ${fmt(base)} Mbps\nبا سربار ۱۵٪: ${fmt(over)} Mbps\nبا حاشیه ۲۵٪: ${fmt(total)} Mbps\nاستفاده: ${fmt(pct,0)}٪\n" +
                if (total>v[2]) "کمبود Uplink: ${fmt(total-v[2])} Mbps" else if (pct>80) "حاشیه کم" else "Uplink کافی؛ ظرفیت آزاد ${fmt(v[2]-total)} Mbps"
        }
        "t130" -> {
            if (!positive(0,1) || !integer(0)) return "مقادیر نامعتبر است."
            val base=v[0]*v[1]; val over=base*(1+v[2]/100); val total=over*(1+v[3]/100)
            val speed=when { total<=100 -> "100 Mbps"; total<=1000 -> "1 Gbps"; total<=2500 -> "2.5 Gbps"; total<=5000 -> "5 Gbps"; total<=10000 -> "10 Gbps"; else -> "بیش از 10 Gbps؛ طراحی اختصاصی" }
            "پایه: ${fmt(base)} Mbps\nبا سربار: ${fmt(over)} Mbps\nبا حاشیه: ${fmt(total)} Mbps\nسرعت پیشنهادی: $speed\nپشتیبانی سرعت و بار هم‌زمان را در دو سمت بررسی کن."
        }
        "t380" -> {
            if (!positive(0,1,2) || !integer(0)) return "مقادیر نامعتبر است."
            val load=v[0]*v[1]; val pct=load/v[2]*100
            "بار کل ≈ ${fmt(load)} Mbps — ${fmt(pct,0)}٪ — " + when { pct<=50 -> "قابل قبول (حاشیه کافی)"; pct<=70 -> "مرزی؛ کاهش بیت‌ریت یا لینک بهتر را بررسی کن"; else -> "پرریسک؛ احتمال افت بسته و قطع تصویر" }
        }
        "t161" -> {
            if (!positive(0,1,2) || !integer(0) || !integer(2)) return "مقادیر نامعتبر است."
            val per=v[1]*10.8; val total=per*v[0]*v[2]; val tb=total/1000*(1+v[3]/100)
            val raid=when { tb<=4 -> "RAID 1 با ۲×۴TB"; tb<=8 -> "RAID 5 با ۳×۴TB"; tb<=12 -> "RAID 5 با ۴×۴TB"; tb<=16 -> "RAID 6 با ۴×۸TB"; tb<=24 -> "RAID 6 با ۵×۸TB"; tb<=32 -> "RAID 6 با ۶×۸TB"; else -> "طراحی آرایه بزرگ‌تر؛ Bay و ظرفیت دستگاه را بررسی کن" }
            "هر دوربین: ${fmt(per)} GB/day\nکل روزانه: ${fmt(per*v[0])} GB/day\nکل: ${fmt(total,0)} GB\nبا رزرو: ${fmt(tb,2)} TB\nپیشنهاد RAID: $raid"
        }
        "t175" -> {
            if (!positive(0,1) || !integer(0)) return "تعداد دیسک باید صحیح و مثبت باشد."
            val n=v[0].toInt(); val type=v[2].toInt(); val min=when(type){0,1->2;5->3;6,10->4;else->Int.MAX_VALUE}
            if (n<min || (type==10 && n%2!=0)) return "تعداد دیسک برای RAID انتخابی کافی نیست."
            val total=n*v[1]; val usable=when(type){0->total;1->v[1];5->(n-1)*v[1];6->(n-2)*v[1];else->n/2.0*v[1]}
            val tolerance=when(type){0->"هیچ";1,5->"۱ دیسک";6->"۲ دیسک";else->"۱ دیسک از هر جفت"}
            "RAID $type\nظرفیت خام: ${fmt(total)} TB\nقابل استفاده: ${fmt(usable)} TB\nتحمل خرابی: $tolerance\nفضای هدررفته: ${fmt(total-usable)} TB (${fmt((1-usable/total)*100,0)}٪)"
        }
        "t194" -> {
            if (!positive(0,1,2) || !integer(0)) return "مقادیر نامعتبر است."
            val day=v[0]*v[1]*10.8; val days=v[2]*1000/day
            "مصرف روزانه: ${fmt(day)} GB/day\nRetention: ${fmt(days)} روز\nبرای ۳۰ روز: ${fmt(day*30/1000,2)} TB\n" + if(days>=30) "کافی برای ۳۰ روز" else "کافی نیست؛ Storage بیشتر یا Bitrate کمتر"
        }
        "t183" -> {
            if (!positive(0,1,3)) return "مقادیر نامعتبر است."
            val w=v[0]+v[1]+v[2]; val e=w*v[3]/60; val batt=e/(0.85*0.8)
            "مجموع: ${fmt(w)} W\nبا حاشیه ۲۰٪: ${fmt(w*1.2,0)} W\nUPS حداقل با PF=0.9: ${fmt(ceil(w*1.2/0.9/100)*100,0)} VA\nانرژی: ${fmt(e)} Wh\nبا η=0.85 و DoD=0.8: ${fmt(batt)} Wh\nمعادل باس ۱۲V: ~${fmt(ceil(batt/12),0)} Ah\nبرآورد اولیه؛ زمان واقعی را از منحنی Runtime سازنده با لحاظ دما و عمر باتری تأیید کن."
        }
        else -> "آزمایشگاه ناشناخته"
    }
}

@Composable
internal fun ChapterCalculatorLab(lab: AcademyLab, id: String) {
    val spec = fields(id)
    val values = rememberSaveable(lab.id) { mutableStateListOf(*spec.map { it.initial }.toTypedArray()) }
    var result by rememberSaveable(lab.id) { mutableStateOf<String?>(null) }
    HtmlLabCard(lab) {
        spec.forEachIndexed { i, field ->
            if (field.choices.isEmpty()) {
                OutlinedTextField(value=values[i], onValueChange={ values[i]=it; result=null },
                    label={ Text(field.label) }, singleLine=true, modifier=Modifier.fillMaxWidth(),
                    keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
            } else {
                var expanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick={ expanded=true }) { Text("${field.label}: ${values[i]}") }
                    DropdownMenu(expanded=expanded,onDismissRequest={ expanded=false }) {
                        field.choices.forEach { choice ->
                            DropdownMenuItem(text={ Text(choice) }, onClick={ values[i]=choice; result=null; expanded=false })
                        }
                    }
                }
            }
        }
        Button(onClick={
            val numbers=values.map { it.toDoubleOrNull() }
            result=if(numbers.any { it==null }) "مقادیر را کامل وارد کن." else chapterLabResult(id,numbers.filterNotNull())
        }) { Text(if(id=="t380") "ارزیابی" else "محاسبه") }
        result?.let { Text(it) }
    }
}
