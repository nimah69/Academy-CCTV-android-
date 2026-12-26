package ir.cctvacademy.nativeapp.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import ir.cctvacademy.nativeapp.content.AcademyLab
import ir.cctvacademy.nativeapp.domain.ChapterCalculatorEngines
import ir.cctvacademy.nativeapp.domain.SourceLabResult

private data class CalcField(val label:String,val initial:String,val select:String?=null)
private fun fields(id:String):List<CalcField> = when(id) {
"t127" -> listOf(CalcField("تعداد دوربین","16"),CalcField("Bitrate هر دوربین (Mbps)","4"),CalcField("ظرفیت Uplink","1000","up-cap"))
"t130" -> listOf(CalcField("تعداد دوربین","16"),CalcField("Bitrate هر دوربین (Mbps)","4"),CalcField("سربار (٪)","15"),CalcField("حاشیه اطمینان (٪)","25"))
"t380" -> listOf(CalcField("تعداد دوربین","8"),CalcField("بیت‌ریت هر دوربین (Mbps)","4"),CalcField("توان عملیاتی اندازه‌گیری‌شده لینک (Mbps)","90"))
"t161" -> listOf(CalcField("تعداد دوربین","10"),CalcField("Bitrate هر دوربین (Mbps)","4"),CalcField("روز نگهداری","30"),CalcField("رزرو (٪)","10"))
"t175" -> listOf(CalcField("تعداد هارد","4"),CalcField("ظرفیت هر هارد (TB)","4"),CalcField("نوع RAID","5","rd-type"))
"t194" -> listOf(CalcField("تعداد دوربین","10"),CalcField("Bitrate هر دوربین (Mbps)","4"),CalcField("ظرفیت قابل استفاده (TB)","8"))
"t183" -> listOf(CalcField("توان NVR (W)","50"),CalcField("توان PoE Switch (W)","150"),CalcField("توان مانیتور (W)","30"),CalcField("مدت (دقیقه)","30"))
else -> emptyList()
}
@Composable
internal fun ChapterCalculatorLab(lab: AcademyLab,id:String) {
    val spec=fields(id)
    val values=remember(lab.id) { mutableStateListOf(*spec.map { it.initial }.toTypedArray()) }
    var result by remember(lab.id) { mutableStateOf<SourceLabResult?>(if(id=="t380") ChapterCalculatorEngines.calculate(id,values.toList()) else null) }
    HtmlLabCard(lab) {
        spec.forEachIndexed { i,field ->
            if(field.select == null) NumberField(values[i],field.label) { values[i]=it; result=null }
            else Choices(field.label,lab.choices(field.select),values[i]) { values[i]=it; result=null }
        }
        AcademyButton(onClick={result=ChapterCalculatorEngines.calculate(id,values.toList())}) { Text(if(id=="t380") "ارزیابی" else "محاسبه") }
        result?.let { LabResultText(it) }
    }
}
