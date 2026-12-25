package ir.cctvacademy.nativeapp.domain

import kotlin.math.ceil

object ChapterCalculatorEngines {
    private fun ok(s: String) = SourceLabResult(SourceLabTone.SUCCESS, s)
    private fun err(s: String) = SourceLabResult(SourceLabTone.ERROR, s)
    private fun warn(s: String) = SourceLabResult(SourceLabTone.WARNING, s)
    private fun fa(s: String) = s.map { if (it in '0'..'9') "۰۱۲۳۴۵۶۷۸۹"[it-'0'] else it }.joinToString("")
    fun calculate(id: String, raw: List<String>): SourceLabResult {
        val ids = when(id) {
            "t127" -> listOf("up-n","up-br","up-cap")
            "t130" -> listOf("bw-n","bw-br","bw-over","bw-mar")
            "t380" -> listOf("wf-n","wf-b","wf-t")
            "t161" -> listOf("st-n","st-br","st-d","st-res")
            "t175" -> listOf("rd-n","rd-cap","rd-type")
            "t194" -> listOf("rt-n","rt-br","rt-cap")
            "t183" -> listOf("ups-nvr","ups-sw","ups-mon","ups-min")
            else -> return err("آزمایشگاه ناشناخته")
        }
        val v = ids.mapIndexed { i, key ->
            val integer = (i == 0 && id != "t183" && id != "t380") || (id=="t161" && i==2) || (id=="t127" && i==2)
            val zero = (id=="t130" && i>=2) || (id=="t161" && i==3) || (id=="t183" && i==2)
            val min = if (zero) 0.0 else if(integer || (id=="t183" && i==3)) 1.0 else 0.000001
            val n = raw.getOrNull(i)?.let { labNumber(it,min,integer=integer) }
            if(n == null || ((key=="bw-over" || key=="bw-mar" || key=="st-res") && n>100))
                return err("✗ مقدار $key نامعتبر است؛ مقدار باید ${if(integer) "عدد صحیح " else ""}و در بازه مجاز باشد.")
            n
        }
        fun p(i:Int)=plainNumber(v[i])
        fun f(x:Double,d:Int=1)=toFixed(x,d)
        return when(id) {
            "t127" -> {
                val b=v[0]*v[1]; val o=b*1.15; val m=o*1.25; val pct=m/v[2]*100
                val detail="\nپایه: ${p(0)}×${p(1)} = ${plainNumber(b)} Mbps\nبا سربار ۱۵٪: ${f(o)} Mbps\nبا حاشیه ۲۵٪: ${f(m)} Mbps\nظرفیت Uplink: ${p(2)} Mbps\nدرصد استفاده: ${f(pct,0)}٪\n"
                when { m>v[2] -> err("✗ Uplink کمبود"+detail+"کمبود: ${f(m-v[2],0)} Mbps. باید Uplink بالاتر یا توزیع ترافیک.")
                pct>80 -> warn("⚠️ حاشیه کم"+detail+"توصیه: Uplink بالاتر برای آینده.")
                else -> ok("✓ Uplink کافی"+detail+"ظرفیت آزاد: ${f(v[2]-m,0)} Mbps.") }
            }
            "t130" -> {
                val b=v[0]*v[1]; val o=b*(1+v[2]/100); val m=o*(1+v[3]/100)
                val speed=when {m<=100 -> "100 Mbps";m<=1000 -> "1 Gbps";m<=2500 -> "2.5 Gbps";m<=5000 -> "5 Gbps";m<=10000 -> "10 Gbps";else -> "بیش از 10 Gbps؛ طراحی اختصاصی لازم است"}
                ok("نتیجه\nپایه: ${p(0)}×${p(1)} = ${plainNumber(b)} Mbps\n+ سربار ${p(2)}٪: ${f(o)} Mbps\n+ حاشیه ${p(3)}٪: ${f(m)} Mbps\nسرعت پیشنهادی از رده‌های متداول: $speed\nپشتیبانی سرعت انتخابی، ظرفیت واقعی پورت، ترافیک دوطرفه و بار هم‌زمان را در هر دو سمت لینک بررسی کن.")
            }
            "t380" -> {
                val load=v[0]*v[1]; val pct=load/v[2]*100
                val msg="بار کل ≈ ${fa(f(load))} Mbps — ${fa(f(pct,0))}٪ توان عملیاتی — "+when {pct<=50 -> "قابل قبول (حاشیه کافی)";pct<=70 -> "مرزی؛ کاهش بیت‌ریت یا لینک بهتر را بررسی کن";else -> "پرریسک؛ احتمال افت بسته و قطع تصویر"}
                if(pct<=50) ok(msg) else if(pct<=70) warn(msg) else err(msg)
            }
            "t161" -> {
                val per=v[1]*10.8; val total=per*v[0]*v[2]; val tb=total/1000; val m=tb*(1+v[3]/100)
                val raid=when {m<=4 -> "RAID 1 با ۲×۴TB (۴TB قابل استفاده اسمی)";m<=8 -> "RAID 5 با ۳×۴TB (۸TB قابل استفاده اسمی)";m<=12 -> "RAID 5 با ۴×۴TB (۱۲TB قابل استفاده اسمی)";m<=16 -> "RAID 6 با ۴×۸TB (۱۶TB قابل استفاده اسمی)";m<=24 -> "RAID 6 با ۵×۸TB (۲۴TB قابل استفاده اسمی)";m<=32 -> "RAID 6 با ۶×۸TB (۳۲TB قابل استفاده اسمی)";else -> "نیازمند طراحی آرایه بزرگ‌تر؛ تعداد Bay و ظرفیت پشتیبانی‌شده دستگاه را بررسی کن"}
                ok("محاسبه Storage\nGB/day هر دوربین: ${f(per)}\n${p(0)} دوربین: ${f(per*v[0])} GB/day\n${p(2)} روز: ${f(total,0)} GB ≈ ${f(tb,2)} TB\nبا رزرو ${p(3)}٪: ${f(m,2)} TB\nپیشنهاد RAID: $raid")
            }
            "t175" -> {
                val n=v[0]; val cap=v[1]; val type=p(2)
                val min=when(type){"0","1" -> 2;"5" -> 3;"6","10" -> 4;else -> return err("RAID نامعتبر")}
                if(n<min || (type=="10" && n%2!=0.0)) return err("✗ RAID $type حداقل ${when(type){"0","1" -> "۲ هارد";"5" -> "۳ هارد";"6" -> "۴ هارد";else -> "۴ هارد زوج"}}")
                val total=n*cap; val usable=when(type){"0" -> total;"1" -> cap;"5" -> (n-1)*cap;"6" -> (n-2)*cap;else -> n/2*cap}
                val tol=when(type){"0" -> "هیچ";"1","5" -> "۱ دیسک";"6" -> "۲ دیسک";else -> "۱ دیسک از هر جفت"}
                ok("RAID $type\nظرفیت خام: ${plainNumber(total)} TB (${p(0)}×${p(1)}TB)\nظرفیت قابل استفاده: ${plainNumber(usable)} TB\nتحمل خرابی: $tol\nفضای هدررفته: ${f(total-usable,0)} TB (${f((1-usable/total)*100,0)}٪)")
            }
            "t194" -> {
                val day=v[0]*v[1]*10.8; val days=v[2]*1000/day
                val msg="محاسبه Retention\nمصرف روزانه تخمینی (ضبط پیوسته): ${f(day)} GB/day\nظرفیت قابل‌استفاده: ${p(2)} TB = ${plainNumber(v[2]*1000)} GB\nRetention: ~${f(days)} روز\nاگر ۳۰ روز می‌خواهی: ${f(day*30/1000,2)} TB لازم است\n"
                ok(msg+if(days>=30) "✓ کافی برای ۳۰ روز" else "✗ کافی برای ۳۰ روز نیست — Storage بیشتر یا Bitrate کمتر")
            }
            else -> {
                val w=v[0]+v[1]+v[2]; val e=w*v[3]/60; val batt=e/(0.85*0.8)
                ok("محاسبه UPS\nمجموع توان: ${plainNumber(w)}W\nبا حاشیه فرضی ۲۰٪: ${f(w*1.2,0)}W\nUPS حداقل با PF فرضی ۰٫۹: ${plainNumber(ceil(w*1.2/0.9/100)*100)} VA\nانرژی برآوردی برای ${p(3)} دقیقه: ${f(e)} Wh\nبا فرض η=۰٫۸۵ و DoD=۰٫۸: ${f(batt)} Wh\nمعادل ظرفیت در باس ۱۲V (تقریبی): ~${plainNumber(ceil(batt/12))} Ah\nاین محاسبه برآورد اولیه انرژی است، نه پیش‌بینی Runtime یا انتخاب باتری. ولتاژ باس و آرایش سری/موازی باتری را از مشخصات UPS بگیر و زمان واقعی را از منحنی Runtime سازنده در بار واقعی، با لحاظ دما و عمر باتری، تأیید کن.")
            }
        }
    }
}
