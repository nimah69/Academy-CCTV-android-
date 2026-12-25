package ir.cctvacademy.nativeapp.domain

data class SubnetResult(val mask: String, val network: String, val broadcast: String, val firstHost: String?, val lastHost: String?, val usableHosts: String) : java.io.Serializable
private fun ipv4ToLong(value: String): Long? {
 val parts = value.trim().split(".")
 if (parts.size != 4) return null
 var result = 0L
 for (part in parts) {
  if (part.length !in 1..3 || part.any { it !in '0'..'9' }) return null
  val octet = part.toIntOrNull() ?: return null
  if (octet !in 0..255) return null
  result = (result shl 8) or octet.toLong()
 }
 return result
}
private fun longToIpv4(value: Long): String = listOf(24,16,8,0).joinToString(".") { ((value shr it) and 255L).toString() }
fun calculateSubnet(ip: String, prefix: Int): SubnetResult? {
 val address = ipv4ToLong(ip) ?: return null
 if (prefix !in 0..32) return null
 val mask = if (prefix == 0) 0L else (0xFFFFFFFFL shl (32-prefix)) and 0xFFFFFFFFL
 val network = address and mask
 val broadcast = network or (mask xor 0xFFFFFFFFL)
 val hosts = when(prefix) { 32 -> "1 (host route)"; 31 -> "2 (point-to-point, RFC 3021)"; else -> ((1L shl (32-prefix))-2L).toString() }
 return SubnetResult(longToIpv4(mask),longToIpv4(network),longToIpv4(broadcast),if(prefix<31) longToIpv4(network+1) else null,if(prefix<31) longToIpv4(broadcast-1) else null,hosts)
}
enum class PingCondition { OK, ICMP_BLOCKED, VLAN_WRONG, OFFLINE }
data class PingResult(val kind: String,val headline: String,val detail: String) : java.io.Serializable
fun simulatePing(ip: String, condition: PingCondition): PingResult {
 if(ipv4ToLong(ip)==null) return PingResult("error","✗ IP نامعتبر","")
 return when(condition) {
  PingCondition.OK -> PingResult("ok","✓ Reply from $ip","Ping موفق. دستگاه در سطح IP قابل دسترسی است. ولی تصویر ممکن است هنوز کار نکند.")
  PingCondition.ICMP_BLOCKED -> PingResult("warning","⚠ Request timed out — ولی دوربین سالم است!","ICMP در فایروال مسدود شده. از ARP Table یا بررسی سرویس (پورت ۵۵۴) استفاده کن.")
  PingCondition.VLAN_WRONG -> PingResult("error","✗ Request timed out — VLAN اشتباه","دوربین در VLAN دیگری است. Packet شما به آن نمی‌رسد.")
  PingCondition.OFFLINE -> PingResult("error","✗ Request timed out — دستگاه خاموش است","برق دوربین را بررسی کن.")
 }
}
data class MacState(val learned: Map<Int,Int> = emptyMap()) : java.io.Serializable
data class MacStep(val state: MacState,val message: String)
fun sendMacFrame(state: MacState,source: Int,destination: Int): MacStep {
 val names = mapOf(1 to "دوربین ۱",2 to "دوربین ۲",3 to "NVR",4 to "لپ‌تاپ")
 if(source !in 1..4 || destination !in 1..4) return MacStep(state,"پورت نامعتبر است.")
 if(source==destination) return MacStep(state,"مبدأ و مقصد یکی است.")
 val learned = source !in state.learned
 val next = state.copy(learned=state.learned+(source to source))
 val message = (if(learned) "یادگیری: ${names[source]} پشت پورت $source. " else "") +
  if(destination in next.learned) "ارسال مستقیم فقط به پورت $destination." else "مقصد ناشناخته است: Flooding به همهٔ پورت‌ها جز $source."
 return MacStep(next,message)
}
val pingChecklistItems = listOf(
 "نام کاربری و رمز عبور","پورت سرویس","پروتکل ارتباطی","ONVIF","سازگاری دوربین و NVR","تنظیمات Stream","پهنای باند","Firewall","ACL","Firmware","تنظیمات Codec","وضعیت سرویس‌های دوربین","وضعیت SIM/eSIM و فعال‌بودن سرویس داده","ثبت شبکه، نشست داده و تطبیق APN با اطلاعات اپراتور","باند فعال، Cell ID و مقادیر RSRP/RSRQ/SINR","CGNAT، DNS و وضعیت Cloud/Relay یا VPN خروجی","آپلود پایدار، RTT، Jitter و Packet Loss در زمان‌های مختلف"
)
data class PracticeItem(
 val id:String,val topicNumber:Int,val type:String,val title:String,val question:String,
 val options:List<String> = emptyList(),val answerIndices:List<Int> = emptyList(),
 val numericAnswer:Double? = null,val tolerance:Double = 0.0,val unit:String = "",
 val spotAnswer:String? = null,val explanation:String,val commonError:String,
 val level:Int = 0,val bankNumber:Int = 0,
)
fun validatePractice(item:PracticeItem,selected:Set<Int> = emptySet(),numericInput:String = "",order:List<Int> = emptyList(),spot:String? = null):Boolean = when(item.type) {
 "single","multi" -> selected==item.answerIndices.toSet()
 "numeric" -> { val v=numericInput.trim().replace(',','.').toDoubleOrNull(); v!=null && item.numericAnswer!=null && kotlin.math.abs(v-item.numericAnswer)<=item.tolerance }
 "order" -> order==item.answerIndices
 "spot" -> spot==item.spotAnswer
 else -> false
}

/** Adapts the audited source model to the existing native practice interaction model. */
fun ir.cctvacademy.nativeapp.content.AcademyPractice.toPracticeItem(): PracticeItem {
    val type: String
    val answerIndices: List<Int>
    val numericAnswer: Double?
    val tolerance: Double
    val unit: String
    val spotAnswer: String?
    when (val sourceAnswer = answer) {
        is ir.cctvacademy.nativeapp.content.PracticeAnswer.Single -> {
            type = "single"; answerIndices = listOf(sourceAnswer.optionIndex)
            numericAnswer = null; tolerance = 0.0; unit = ""; spotAnswer = null
        }
        is ir.cctvacademy.nativeapp.content.PracticeAnswer.Multiple -> {
            type = "multi"; answerIndices = sourceAnswer.optionIndexes
            numericAnswer = null; tolerance = 0.0; unit = ""; spotAnswer = null
        }
        is ir.cctvacademy.nativeapp.content.PracticeAnswer.Numeric -> {
            type = "numeric"; answerIndices = emptyList()
            numericAnswer = sourceAnswer.value; tolerance = sourceAnswer.tolerance
            unit = sourceAnswer.unit.orEmpty(); spotAnswer = null
        }
        is ir.cctvacademy.nativeapp.content.PracticeAnswer.Ordered -> {
            type = "order"; answerIndices = sourceAnswer.optionIndexes
            numericAnswer = null; tolerance = 0.0; unit = ""; spotAnswer = null
        }
        is ir.cctvacademy.nativeapp.content.PracticeAnswer.Spot -> {
            type = "spot"; answerIndices = emptyList()
            numericAnswer = null; tolerance = 0.0; unit = ""; spotAnswer = sourceAnswer.zoneKey
        }
    }
    return PracticeItem(
        id = id, topicNumber = sourceTopicLearningNumber, type = type,
        title = title, question = prompt, options = options,
        answerIndices = answerIndices, numericAnswer = numericAnswer,
        tolerance = tolerance, unit = unit, spotAnswer = spotAnswer,
        explanation = explanation, commonError = commonError,
        level = level, bankNumber = bankNumber,
    )
}
