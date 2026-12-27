package ir.cctvacademy.nativeapp.content

/**
 * Compile-time navigation catalog for the complete CCTV Academy course.
 *
 * This file is generated from the audited course metadata and is deliberately
 * plain Kotlin: the Android app does not read source-index.json or HTML to build
 * its chapter/topic navigation. Full lesson bodies and interactive records are
 * migrated in subsequent slices; do not treat this catalog as proof that every
 * lesson body is already packaged.
 */
data class NativeChapterDefinition(
    val number: Int,
    val title: String,
    val topicIds: List<String>
)

data class NativeTopicDefinition(
    val id: String,
    val chapterNumber: Int,
    val learningNumber: Int?,
    val displayLabel: String,
    val title: String
)

object NativeCourseCatalog {
    const val chapterCount: Int = 27
    const val topicCount: Int = 383
    const val appendixNavigationTitle: String = "پیوست‌های تکمیلی"

    val chapters: List<NativeChapterDefinition> = listOf(
        NativeChapterDefinition(
            number = 1,
            title = "فصل ۱ — مبانی شبکه و آدرس‌دهی",
            topicIds = listOf("t1", "t2", "t3", "t10", "t5", "t6", "t7", "t381", "t8", "t382", "t9", "t11", "t12", "t137", "t138", "t13", "t14", "t15", "t4")
        ),
        NativeChapterDefinition(
            number = 2,
            title = "فصل ۲ — سیستم نظارت تصویری و ONVIF",
            topicIds = listOf("t55", "t56", "t57", "t58", "t59", "t60", "t61", "t62", "t63", "t64", "t65")
        ),
        NativeChapterDefinition(
            number = 3,
            title = "فصل ۳ — مدل OSI و پروتکل‌های لایه‌ها",
            topicIds = listOf("t16", "t17", "t18", "t19", "t20", "t21", "t22", "t23", "t24", "t33")
        ),
        NativeChapterDefinition(
            number = 4,
            title = "فصل ۴ — سوئیچ، PoE، VLAN و جلوگیری از Loop",
            topicIds = listOf("t25", "t383", "t26", "t27", "t28", "t29", "t30", "t31", "t139", "t140", "t141", "t142", "t143")
        ),
        NativeChapterDefinition(
            number = 5,
            title = "فصل ۵ — کیفیت شبکه و پروتکل‌های مدیریتی",
            topicIds = listOf("t32", "t34", "t35", "t36", "t37", "t38", "t39", "t40")
        ),
        NativeChapterDefinition(
            number = 6,
            title = "فصل ۶ — مبانی امنیت اطلاعات، ریسک و شبکه",
            topicIds = listOf("t41", "t42", "t43", "t44", "t45", "t46", "t47", "t48", "t289", "t287", "t288", "t286", "t290", "t49", "t50", "t51", "t52", "t53", "t54")
        ),
        NativeChapterDefinition(
            number = 7,
            title = "فصل ۷ — سنسور، ویدئو و کدک",
            topicIds = listOf("t66", "t67", "t68", "t69", "t70", "t77", "t78", "t71", "t72", "t73", "t74", "t75", "t76")
        ),
        NativeChapterDefinition(
            number = 8,
            title = "فصل ۸ — لنز، نوردهی و دید در شب",
            topicIds = listOf("t79", "t80", "t85", "t81", "t82", "t83", "t84", "t108", "t100", "t103", "t101", "t102", "t105", "t104", "t86", "t87", "t88", "t89", "t90", "t106", "t107", "t91", "t92", "t93", "t94", "t95", "t96", "t97", "t98", "t99")
        ),
        NativeChapterDefinition(
            number = 9,
            title = "فصل ۹ — انواع دوربین و PTZ",
            topicIds = listOf("t109", "t110", "t111", "t112", "t113", "t114")
        ),
        NativeChapterDefinition(
            number = 10,
            title = "فصل ۱۰ — پهنای باند و پایداری لینک",
            topicIds = listOf("t126", "t127", "t128", "t129", "t130", "t131", "t132", "t133", "t134", "t135", "t136")
        ),
        NativeChapterDefinition(
            number = 11,
            title = "فصل ۱۱ — کابل‌کشی، فیبر، بی‌سیم و رک",
            topicIds = listOf("t144", "t145", "t146", "t147", "t148", "t149", "t150", "t151", "t152", "t153", "t154", "t155", "t156", "t305", "t310", "t311", "t312", "t313", "t380")
        ),
        NativeChapterDefinition(
            number = 12,
            title = "فصل ۱۲ — ذخیره‌سازی، ضبط و پشتیبان‌گیری",
            topicIds = listOf("t157", "t158", "t159", "t160", "t161", "t162", "t163", "t164", "t165", "t166", "t167", "t193", "t194", "t168", "t169", "t170", "t171", "t172", "t173", "t174", "t175", "t176", "t177", "t178", "t280", "t281", "t282", "t283", "t284", "t285")
        ),
        NativeChapterDefinition(
            number = 13,
            title = "فصل ۱۳ — برق، Failover و زمان",
            topicIds = listOf("t179", "t180", "t181", "t182", "t183", "t184", "t185", "t186", "t187", "t188", "t189", "t190", "t191", "t192")
        ),
        NativeChapterDefinition(
            number = 14,
            title = "فصل ۱۴ — طراحی سیستم و پوشش",
            topicIds = listOf("t115", "t116", "t117", "t118", "t119", "t120", "t121", "t122", "t123", "t124", "t125")
        ),
        NativeChapterDefinition(
            number = 15,
            title = "فصل ۱۵ — امنیت فیزیکی و اتاق کنترل",
            topicIds = listOf("t195", "t196", "t197", "t198", "t199", "t200", "t201", "t202", "t203", "t204", "t205", "t206", "t207", "t208", "t209", "t210", "t211", "t212", "t213", "t214", "t215", "t216", "t217", "t218", "t219")
        ),
        NativeChapterDefinition(
            number = 16,
            title = "فصل ۱۶ — شرایط محیطی و حفاظت تجهیزات",
            topicIds = listOf("t220", "t221", "t222", "t223", "t224", "t225", "t293", "t226", "t227", "t228", "t229", "t230", "t231", "t232", "t233", "t234", "t235", "t236", "t237", "t238", "t239")
        ),
        NativeChapterDefinition(
            number = 17,
            title = "فصل ۱۷ — امنیت حساب‌ها و تجهیزات",
            topicIds = listOf("t240", "t241", "t242", "t243", "t244", "t245", "t246", "t247", "t248", "t249", "t250", "t251", "t252", "t253", "t254", "t255", "t256", "t257", "t258", "t259", "t260", "t261", "t262", "t263", "t264")
        ),
        NativeChapterDefinition(
            number = 18,
            title = "فصل ۱۸ — رمزنگاری و لاگ",
            topicIds = listOf("t267", "t268", "t269", "t271", "t272", "t274", "t270", "t273", "t275", "t265", "t266", "t276", "t277", "t278", "t279")
        ),
        NativeChapterDefinition(
            number = 19,
            title = "فصل ۱۹ — استانداردها و جمع‌بندی",
            topicIds = listOf("t291", "t292", "t294")
        ),
        NativeChapterDefinition(
            number = 20,
            title = "فصل ۲۰ — ابزار و تجهیزات تکنسین و نصاب",
            topicIds = listOf("t295", "t296", "t297", "t298", "t299", "t300", "t301", "t304", "t306", "t307", "t308", "t309", "t314", "t316")
        ),
        NativeChapterDefinition(
            number = 21,
            title = "فصل ۲۱ — راهنمای ابزار و اندازه‌گیری تکنسین",
            topicIds = listOf("t317", "t318", "t319", "t320", "t321", "t322", "t323", "t324")
        ),
        NativeChapterDefinition(
            number = 22,
            title = "فصل ۲۲ — آموزش جامع دوربین‌های آنالوگ و HD-over-Coax",
            topicIds = listOf("t325", "t326", "t327", "t328", "t329", "t330", "t331", "t332", "t333", "t334", "t335", "t336", "t337", "t338", "t339", "t340", "t341", "t342", "t343", "t344", "t345")
        ),
        NativeChapterDefinition(
            number = 23,
            title = "فصل ۲۳ — دزدگیر و سیم‌کشی آلارم",
            topicIds = listOf("t302", "t303", "t315")
        ),
        NativeChapterDefinition(
            number = 24,
            title = "فصل ۲۴ — دوربین‌های سیم‌کارتی و شبکه سلولی (۱۸ درس)",
            topicIds = listOf("t346", "t347", "t348", "t349", "t350", "t351", "t352", "t353", "t354", "t355", "t356", "t357", "t358", "t359", "t360", "t361", "t362", "t363")
        ),
        NativeChapterDefinition(
            number = 25,
            title = "فصل ۲۵ — راه‌اندازی عملی دوربین IP و NVR",
            topicIds = listOf("t372", "t373", "t374", "t375")
        ),
        NativeChapterDefinition(
            number = 26,
            title = "فصل ۲۶ — راه‌اندازی عملی دوربین آنالوگ و DVR/XVR",
            topicIds = listOf("t376", "t377", "t378", "t379")
        ),
        NativeChapterDefinition(
            number = 27,
            title = "فصل ۲۷ — تمرین‌های عملی",
            topicIds = listOf("t364", "t365", "t366", "t367", "t368", "t369", "t370", "t371")
        )
    )

    val topics: List<NativeTopicDefinition> = listOf(
        NativeTopicDefinition(
            id = "t1",
            chapterNumber = 1,
            learningNumber = 1,
            displayLabel = "فصل ۱ · موضوع ۱",
            title = "شبکه چیست + چرا کارشناس CCTV باید شبکه بداند"
        ),
        NativeTopicDefinition(
            id = "t2",
            chapterNumber = 1,
            learningNumber = 2,
            displayLabel = "فصل ۱ · موضوع ۲",
            title = "LAN و WAN"
        ),
        NativeTopicDefinition(
            id = "t3",
            chapterNumber = 1,
            learningNumber = 3,
            displayLabel = "فصل ۱ · موضوع ۳",
            title = "IP Address و IPv4"
        ),
        NativeTopicDefinition(
            id = "t10",
            chapterNumber = 1,
            learningNumber = 4,
            displayLabel = "فصل ۱ · موضوع ۴",
            title = "MAC Address و تفاوت با IP"
        ),
        NativeTopicDefinition(
            id = "t5",
            chapterNumber = 1,
            learningNumber = 5,
            displayLabel = "فصل ۱ · موضوع ۵",
            title = "Private IP — آدرس‌های خصوصی"
        ),
        NativeTopicDefinition(
            id = "t6",
            chapterNumber = 1,
            learningNumber = 6,
            displayLabel = "فصل ۱ · موضوع ۶",
            title = "Public IP — آدرس‌های عمومی"
        ),
        NativeTopicDefinition(
            id = "t7",
            chapterNumber = 1,
            learningNumber = 7,
            displayLabel = "فصل ۱ · موضوع ۷",
            title = "Subnet Mask"
        ),
        NativeTopicDefinition(
            id = "t381",
            chapterNumber = 1,
            learningNumber = 8,
            displayLabel = "فصل ۱ · موضوع ۸",
            title = "CIDR و ساب‌نت‌بندی: محاسبه شبکه، Broadcast و تعداد میزبان"
        ),
        NativeTopicDefinition(
            id = "t8",
            chapterNumber = 1,
            learningNumber = 9,
            displayLabel = "فصل ۱ · موضوع ۹",
            title = "Default Gateway"
        ),
        NativeTopicDefinition(
            id = "t382",
            chapterNumber = 1,
            learningNumber = 10,
            displayLabel = "فصل ۱ · موضوع ۱۰",
            title = "Router و مسیریابی: چگونه بسته از شبکهٔ دوربین به شبکهٔ دیگر می‌رسد"
        ),
        NativeTopicDefinition(
            id = "t9",
            chapterNumber = 1,
            learningNumber = 11,
            displayLabel = "فصل ۱ · موضوع ۱۱",
            title = "DNS"
        ),
        NativeTopicDefinition(
            id = "t11",
            chapterNumber = 1,
            learningNumber = 12,
            displayLabel = "فصل ۱ · موضوع ۱۲",
            title = "DHCP"
        ),
        NativeTopicDefinition(
            id = "t12",
            chapterNumber = 1,
            learningNumber = 13,
            displayLabel = "فصل ۱ · موضوع ۱۳",
            title = "IP ثابت برای دوربین یا DHCP؟"
        ),
        NativeTopicDefinition(
            id = "t137",
            chapterNumber = 1,
            learningNumber = 14,
            displayLabel = "فصل ۱ · موضوع ۱۴",
            title = "IP Conflict"
        ),
        NativeTopicDefinition(
            id = "t138",
            chapterNumber = 1,
            learningNumber = 15,
            displayLabel = "فصل ۱ · موضوع ۱۵",
            title = "چگونه IP Conflict را تشخیص می‌دهیم؟"
        ),
        NativeTopicDefinition(
            id = "t13",
            chapterNumber = 1,
            learningNumber = 16,
            displayLabel = "فصل ۱ · موضوع ۱۶",
            title = "ARP"
        ),
        NativeTopicDefinition(
            id = "t14",
            chapterNumber = 1,
            learningNumber = 17,
            displayLabel = "فصل ۱ · موضوع ۱۷",
            title = "Ping"
        ),
        NativeTopicDefinition(
            id = "t15",
            chapterNumber = 1,
            learningNumber = 18,
            displayLabel = "فصل ۱ · موضوع ۱۸",
            title = "عیب‌یابی: Ping موفق، ولی تصویر در NVR نیست — ۱۲ مورد"
        ),
        NativeTopicDefinition(
            id = "t4",
            chapterNumber = 1,
            learningNumber = 19,
            displayLabel = "فصل ۱ · موضوع ۱۹",
            title = "IPv6"
        ),
        NativeTopicDefinition(
            id = "t55",
            chapterNumber = 2,
            learningNumber = 20,
            displayLabel = "فصل ۲ · موضوع ۲۰",
            title = "سیستم نظارت تصویری چیست + اجزای آن"
        ),
        NativeTopicDefinition(
            id = "t56",
            chapterNumber = 2,
            learningNumber = 21,
            displayLabel = "فصل ۲ · موضوع ۲۱",
            title = "دوربین IP چیست"
        ),
        NativeTopicDefinition(
            id = "t57",
            chapterNumber = 2,
            learningNumber = 22,
            displayLabel = "فصل ۲ · موضوع ۲۲",
            title = "تفاوت دوربین IP و Analog"
        ),
        NativeTopicDefinition(
            id = "t58",
            chapterNumber = 2,
            learningNumber = 23,
            displayLabel = "فصل ۲ · موضوع ۲۳",
            title = "DVR — Digital Video Recorder"
        ),
        NativeTopicDefinition(
            id = "t59",
            chapterNumber = 2,
            learningNumber = 24,
            displayLabel = "فصل ۲ · موضوع ۲۴",
            title = "NVR — Network Video Recorder"
        ),
        NativeTopicDefinition(
            id = "t60",
            chapterNumber = 2,
            learningNumber = 25,
            displayLabel = "فصل ۲ · موضوع ۲۵",
            title = "XVR — ضبط‌کننده ترکیبی"
        ),
        NativeTopicDefinition(
            id = "t61",
            chapterNumber = 2,
            learningNumber = 26,
            displayLabel = "فصل ۲ · موضوع ۲۶",
            title = "تفاوت DVR، NVR و XVR"
        ),
        NativeTopicDefinition(
            id = "t62",
            chapterNumber = 2,
            learningNumber = 27,
            displayLabel = "فصل ۲ · موضوع ۲۷",
            title = "VMS — Video Management System"
        ),
        NativeTopicDefinition(
            id = "t63",
            chapterNumber = 2,
            learningNumber = 28,
            displayLabel = "فصل ۲ · موضوع ۲۸",
            title = "تفاوت NVR و VMS"
        ),
        NativeTopicDefinition(
            id = "t64",
            chapterNumber = 2,
            learningNumber = 29,
            displayLabel = "فصل ۲ · موضوع ۲۹",
            title = "ONVIF — تعریف و هدف"
        ),
        NativeTopicDefinition(
            id = "t65",
            chapterNumber = 2,
            learningNumber = 30,
            displayLabel = "فصل ۲ · موضوع ۳۰",
            title = "ONVIF — محدودیت سازگاری"
        ),
        NativeTopicDefinition(
            id = "t16",
            chapterNumber = 3,
            learningNumber = 31,
            displayLabel = "فصل ۳ · موضوع ۳۱",
            title = "مدل OSI — هفت لایه"
        ),
        NativeTopicDefinition(
            id = "t17",
            chapterNumber = 3,
            learningNumber = 32,
            displayLabel = "فصل ۳ · موضوع ۳۲",
            title = "لایه Physical"
        ),
        NativeTopicDefinition(
            id = "t18",
            chapterNumber = 3,
            learningNumber = 33,
            displayLabel = "فصل ۳ · موضوع ۳۳",
            title = "لایه Data Link"
        ),
        NativeTopicDefinition(
            id = "t19",
            chapterNumber = 3,
            learningNumber = 34,
            displayLabel = "فصل ۳ · موضوع ۳۴",
            title = "لایه Network"
        ),
        NativeTopicDefinition(
            id = "t20",
            chapterNumber = 3,
            learningNumber = 35,
            displayLabel = "فصل ۳ · موضوع ۳۵",
            title = "لایه Transport"
        ),
        NativeTopicDefinition(
            id = "t21",
            chapterNumber = 3,
            learningNumber = 36,
            displayLabel = "فصل ۳ · موضوع ۳۶",
            title = "TCP"
        ),
        NativeTopicDefinition(
            id = "t22",
            chapterNumber = 3,
            learningNumber = 37,
            displayLabel = "فصل ۳ · موضوع ۳۷",
            title = "UDP"
        ),
        NativeTopicDefinition(
            id = "t23",
            chapterNumber = 3,
            learningNumber = 38,
            displayLabel = "فصل ۳ · موضوع ۳۸",
            title = "تفاوت TCP و UDP"
        ),
        NativeTopicDefinition(
            id = "t24",
            chapterNumber = 3,
            learningNumber = 39,
            displayLabel = "فصل ۳ · موضوع ۳۹",
            title = "Unicast، Multicast، Broadcast و IGMP"
        ),
        NativeTopicDefinition(
            id = "t33",
            chapterNumber = 3,
            learningNumber = 40,
            displayLabel = "فصل ۳ · موضوع ۴۰",
            title = "MTU"
        ),
        NativeTopicDefinition(
            id = "t25",
            chapterNumber = 4,
            learningNumber = 41,
            displayLabel = "فصل ۴ · موضوع ۴۱",
            title = "Switch و Uplink"
        ),
        NativeTopicDefinition(
            id = "t383",
            chapterNumber = 4,
            learningNumber = 42,
            displayLabel = "فصل ۴ · موضوع ۴۲",
            title = "سوئیچ مدیریتی و غیرمدیریتی و جدول MAC"
        ),
        NativeTopicDefinition(
            id = "t26",
            chapterNumber = 4,
            learningNumber = 43,
            displayLabel = "فصل ۴ · موضوع ۴۳",
            title = "PoE — Power over Ethernet"
        ),
        NativeTopicDefinition(
            id = "t27",
            chapterNumber = 4,
            learningNumber = 44,
            displayLabel = "فصل ۴ · موضوع ۴۴",
            title = "استانداردهای PoE"
        ),
        NativeTopicDefinition(
            id = "t28",
            chapterNumber = 4,
            learningNumber = 45,
            displayLabel = "فصل ۴ · موضوع ۴۵",
            title = "PoE Budget"
        ),
        NativeTopicDefinition(
            id = "t29",
            chapterNumber = 4,
            learningNumber = 46,
            displayLabel = "فصل ۴ · موضوع ۴۶",
            title = "VLAN"
        ),
        NativeTopicDefinition(
            id = "t30",
            chapterNumber = 4,
            learningNumber = 47,
            displayLabel = "فصل ۴ · موضوع ۴۷",
            title = "چرا VLAN به‌تنهایی امنیت کامل نیست"
        ),
        NativeTopicDefinition(
            id = "t31",
            chapterNumber = 4,
            learningNumber = 48,
            displayLabel = "فصل ۴ · موضوع ۴۸",
            title = "Trunk و Access Port"
        ),
        NativeTopicDefinition(
            id = "t139",
            chapterNumber = 4,
            learningNumber = 49,
            displayLabel = "فصل ۴ · موضوع ۴۹",
            title = "Network Loop"
        ),
        NativeTopicDefinition(
            id = "t140",
            chapterNumber = 4,
            learningNumber = 50,
            displayLabel = "فصل ۴ · موضوع ۵۰",
            title = "Broadcast Storm"
        ),
        NativeTopicDefinition(
            id = "t141",
            chapterNumber = 4,
            learningNumber = 51,
            displayLabel = "فصل ۴ · موضوع ۵۱",
            title = "STP و RSTP — جلوگیری از Loop"
        ),
        NativeTopicDefinition(
            id = "t142",
            chapterNumber = 4,
            learningNumber = 52,
            displayLabel = "فصل ۴ · موضوع ۵۲",
            title = "STP — Spanning Tree Protocol"
        ),
        NativeTopicDefinition(
            id = "t143",
            chapterNumber = 4,
            learningNumber = 53,
            displayLabel = "فصل ۴ · موضوع ۵۳",
            title = "چرا STP در شبکه بزرگ CCTV اهمیت دارد؟"
        ),
        NativeTopicDefinition(
            id = "t32",
            chapterNumber = 5,
            learningNumber = 54,
            displayLabel = "فصل ۵ · موضوع ۵۴",
            title = "QoS"
        ),
        NativeTopicDefinition(
            id = "t34",
            chapterNumber = 5,
            learningNumber = 55,
            displayLabel = "فصل ۵ · موضوع ۵۵",
            title = "Packet Loss"
        ),
        NativeTopicDefinition(
            id = "t35",
            chapterNumber = 5,
            learningNumber = 56,
            displayLabel = "فصل ۵ · موضوع ۵۶",
            title = "Latency"
        ),
        NativeTopicDefinition(
            id = "t36",
            chapterNumber = 5,
            learningNumber = 57,
            displayLabel = "فصل ۵ · موضوع ۵۷",
            title = "Jitter"
        ),
        NativeTopicDefinition(
            id = "t37",
            chapterNumber = 5,
            learningNumber = 58,
            displayLabel = "فصل ۵ · موضوع ۵۸",
            title = "HTTP و HTTPS"
        ),
        NativeTopicDefinition(
            id = "t38",
            chapterNumber = 5,
            learningNumber = 59,
            displayLabel = "فصل ۵ · موضوع ۵۹",
            title = "SSH و SFTP"
        ),
        NativeTopicDefinition(
            id = "t39",
            chapterNumber = 5,
            learningNumber = 60,
            displayLabel = "فصل ۵ · موضوع ۶۰",
            title = "SNMP"
        ),
        NativeTopicDefinition(
            id = "t40",
            chapterNumber = 5,
            learningNumber = 61,
            displayLabel = "فصل ۵ · موضوع ۶۱",
            title = "پورت‌های مهم در CCTV"
        ),
        NativeTopicDefinition(
            id = "t41",
            chapterNumber = 6,
            learningNumber = 62,
            displayLabel = "فصل ۶ · موضوع ۶۲",
            title = "مدل CIA — سه اصل اصلی امنیت اطلاعات"
        ),
        NativeTopicDefinition(
            id = "t42",
            chapterNumber = 6,
            learningNumber = 63,
            displayLabel = "فصل ۶ · موضوع ۶۳",
            title = "Confidentiality — محرمانگی"
        ),
        NativeTopicDefinition(
            id = "t43",
            chapterNumber = 6,
            learningNumber = 64,
            displayLabel = "فصل ۶ · موضوع ۶۴",
            title = "Integrity — یکپارچگی"
        ),
        NativeTopicDefinition(
            id = "t44",
            chapterNumber = 6,
            learningNumber = 65,
            displayLabel = "فصل ۶ · موضوع ۶۵",
            title = "Availability — دسترس‌پذیری"
        ),
        NativeTopicDefinition(
            id = "t45",
            chapterNumber = 6,
            learningNumber = 66,
            displayLabel = "فصل ۶ · موضوع ۶۶",
            title = "Authentication — احراز هویت"
        ),
        NativeTopicDefinition(
            id = "t46",
            chapterNumber = 6,
            learningNumber = 67,
            displayLabel = "فصل ۶ · موضوع ۶۷",
            title = "Authorization — مجوز دسترسی"
        ),
        NativeTopicDefinition(
            id = "t47",
            chapterNumber = 6,
            learningNumber = 68,
            displayLabel = "فصل ۶ · موضوع ۶۸",
            title = "Least Privilege — اصل حداقل دسترسی"
        ),
        NativeTopicDefinition(
            id = "t48",
            chapterNumber = 6,
            learningNumber = 69,
            displayLabel = "فصل ۶ · موضوع ۶۹",
            title = "MFA — احراز هویت چندعاملی"
        ),
        NativeTopicDefinition(
            id = "t289",
            chapterNumber = 6,
            learningNumber = 70,
            displayLabel = "فصل ۶ · موضوع ۷۰",
            title = "Asset — دارایی"
        ),
        NativeTopicDefinition(
            id = "t287",
            chapterNumber = 6,
            learningNumber = 71,
            displayLabel = "فصل ۶ · موضوع ۷۱",
            title = "Threat — تهدید"
        ),
        NativeTopicDefinition(
            id = "t288",
            chapterNumber = 6,
            learningNumber = 72,
            displayLabel = "فصل ۶ · موضوع ۷۲",
            title = "Vulnerability — آسیب‌پذیری"
        ),
        NativeTopicDefinition(
            id = "t286",
            chapterNumber = 6,
            learningNumber = 73,
            displayLabel = "فصل ۶ · موضوع ۷۳",
            title = "Risk — ریسک"
        ),
        NativeTopicDefinition(
            id = "t290",
            chapterNumber = 6,
            learningNumber = 74,
            displayLabel = "فصل ۶ · موضوع ۷۴",
            title = "Control — اقدام کنترلی"
        ),
        NativeTopicDefinition(
            id = "t49",
            chapterNumber = 6,
            learningNumber = 75,
            displayLabel = "فصل ۶ · موضوع ۷۵",
            title = "Firewall"
        ),
        NativeTopicDefinition(
            id = "t50",
            chapterNumber = 6,
            learningNumber = 76,
            displayLabel = "فصل ۶ · موضوع ۷۶",
            title = "IDS — سیستم تشخیص نفوذ"
        ),
        NativeTopicDefinition(
            id = "t51",
            chapterNumber = 6,
            learningNumber = 77,
            displayLabel = "فصل ۶ · موضوع ۷۷",
            title = "IPS — سیستم جلوگیری از نفوذ"
        ),
        NativeTopicDefinition(
            id = "t52",
            chapterNumber = 6,
            learningNumber = 78,
            displayLabel = "فصل ۶ · موضوع ۷۸",
            title = "VPN — شبکه خصوصی مجازی"
        ),
        NativeTopicDefinition(
            id = "t53",
            chapterNumber = 6,
            learningNumber = 79,
            displayLabel = "فصل ۶ · موضوع ۷۹",
            title = "Port Forwarding و خطرات آن"
        ),
        NativeTopicDefinition(
            id = "t54",
            chapterNumber = 6,
            learningNumber = 80,
            displayLabel = "فصل ۶ · موضوع ۸۰",
            title = "چک‌لیست امن‌سازی CCTV — پاسخ ۱۲ مرحله‌ای PDF"
        ),
        NativeTopicDefinition(
            id = "t66",
            chapterNumber = 7,
            learningNumber = 81,
            displayLabel = "فصل ۷ · موضوع ۸۱",
            title = "Sensor (CMOS/CCD)"
        ),
        NativeTopicDefinition(
            id = "t67",
            chapterNumber = 7,
            learningNumber = 82,
            displayLabel = "فصل ۷ · موضوع ۸۲",
            title = "Megapixel"
        ),
        NativeTopicDefinition(
            id = "t68",
            chapterNumber = 7,
            learningNumber = 83,
            displayLabel = "فصل ۷ · موضوع ۸۳",
            title = "آیا مگاپیکسل بیشتر همیشه به معنی تصویر بهتر است؟"
        ),
        NativeTopicDefinition(
            id = "t69",
            chapterNumber = 7,
            learningNumber = 84,
            displayLabel = "فصل ۷ · موضوع ۸۴",
            title = "FPS — Frames Per Second"
        ),
        NativeTopicDefinition(
            id = "t70",
            chapterNumber = 7,
            learningNumber = 85,
            displayLabel = "فصل ۷ · موضوع ۸۵",
            title = "آیا FPS بالاتر همیشه بهتر است؟"
        ),
        NativeTopicDefinition(
            id = "t77",
            chapterNumber = 7,
            learningNumber = 86,
            displayLabel = "فصل ۷ · موضوع ۸۶",
            title = "Codec"
        ),
        NativeTopicDefinition(
            id = "t78",
            chapterNumber = 7,
            learningNumber = 87,
            displayLabel = "فصل ۷ · موضوع ۸۷",
            title = "I-Frame و P-Frame (ساختار GOP)"
        ),
        NativeTopicDefinition(
            id = "t71",
            chapterNumber = 7,
            learningNumber = 88,
            displayLabel = "فصل ۷ · موضوع ۸۸",
            title = "Bitrate"
        ),
        NativeTopicDefinition(
            id = "t72",
            chapterNumber = 7,
            learningNumber = 89,
            displayLabel = "فصل ۷ · موضوع ۸۹",
            title = "CBR — Constant Bit Rate"
        ),
        NativeTopicDefinition(
            id = "t73",
            chapterNumber = 7,
            learningNumber = 90,
            displayLabel = "فصل ۷ · موضوع ۹۰",
            title = "VBR — Variable Bit Rate"
        ),
        NativeTopicDefinition(
            id = "t74",
            chapterNumber = 7,
            learningNumber = 91,
            displayLabel = "فصل ۷ · موضوع ۹۱",
            title = "H.264"
        ),
        NativeTopicDefinition(
            id = "t75",
            chapterNumber = 7,
            learningNumber = 92,
            displayLabel = "فصل ۷ · موضوع ۹۲",
            title = "H.265 (HEVC)"
        ),
        NativeTopicDefinition(
            id = "t76",
            chapterNumber = 7,
            learningNumber = 93,
            displayLabel = "فصل ۷ · موضوع ۹۳",
            title = "تفاوت H.264 و H.265"
        ),
        NativeTopicDefinition(
            id = "t79",
            chapterNumber = 8,
            learningNumber = 94,
            displayLabel = "فصل ۸ · موضوع ۹۴",
            title = "Lens — لنز دوربین"
        ),
        NativeTopicDefinition(
            id = "t80",
            chapterNumber = 8,
            learningNumber = 95,
            displayLabel = "فصل ۸ · موضوع ۹۵",
            title = "Focal Length — فاصله کانونی"
        ),
        NativeTopicDefinition(
            id = "t85",
            chapterNumber = 8,
            learningNumber = 96,
            displayLabel = "فصل ۸ · موضوع ۹۶",
            title = "FOV — Field of View"
        ),
        NativeTopicDefinition(
            id = "t81",
            chapterNumber = 8,
            learningNumber = 97,
            displayLabel = "فصل ۸ · موضوع ۹۷",
            title = "لنز Wide"
        ),
        NativeTopicDefinition(
            id = "t82",
            chapterNumber = 8,
            learningNumber = 98,
            displayLabel = "فصل ۸ · موضوع ۹۸",
            title = "لنز Telephoto"
        ),
        NativeTopicDefinition(
            id = "t83",
            chapterNumber = 8,
            learningNumber = 99,
            displayLabel = "فصل ۸ · موضوع ۹۹",
            title = "لنز Varifocal"
        ),
        NativeTopicDefinition(
            id = "t84",
            chapterNumber = 8,
            learningNumber = 100,
            displayLabel = "فصل ۸ · موضوع ۱۰۰",
            title = "لنز Fixed"
        ),
        NativeTopicDefinition(
            id = "t108",
            chapterNumber = 8,
            learningNumber = 101,
            displayLabel = "فصل ۸ · موضوع ۱۰۱",
            title = "Digital Zoom و Optical Zoom"
        ),
        NativeTopicDefinition(
            id = "t100",
            chapterNumber = 8,
            learningNumber = 102,
            displayLabel = "فصل ۸ · موضوع ۱۰۲",
            title = "Exposure — نوردهی"
        ),
        NativeTopicDefinition(
            id = "t103",
            chapterNumber = 8,
            learningNumber = 103,
            displayLabel = "فصل ۸ · موضوع ۱۰۳",
            title = "Shutter Speed"
        ),
        NativeTopicDefinition(
            id = "t101",
            chapterNumber = 8,
            learningNumber = 104,
            displayLabel = "فصل ۸ · موضوع ۱۰۴",
            title = "Gain"
        ),
        NativeTopicDefinition(
            id = "t102",
            chapterNumber = 8,
            learningNumber = 105,
            displayLabel = "فصل ۸ · موضوع ۱۰۵",
            title = "Noise — نویز"
        ),
        NativeTopicDefinition(
            id = "t105",
            chapterNumber = 8,
            learningNumber = 106,
            displayLabel = "فصل ۸ · موضوع ۱۰۶",
            title = "DNR — Digital Noise Reduction"
        ),
        NativeTopicDefinition(
            id = "t104",
            chapterNumber = 8,
            learningNumber = 107,
            displayLabel = "فصل ۸ · موضوع ۱۰۷",
            title = "Motion Blur"
        ),
        NativeTopicDefinition(
            id = "t86",
            chapterNumber = 8,
            learningNumber = 108,
            displayLabel = "فصل ۸ · موضوع ۱۰۸",
            title = "WDR — Wide Dynamic Range"
        ),
        NativeTopicDefinition(
            id = "t87",
            chapterNumber = 8,
            learningNumber = 109,
            displayLabel = "فصل ۸ · موضوع ۱۰۹",
            title = "True WDR"
        ),
        NativeTopicDefinition(
            id = "t88",
            chapterNumber = 8,
            learningNumber = 110,
            displayLabel = "فصل ۸ · موضوع ۱۱۰",
            title = "BLC — Backlight Compensation"
        ),
        NativeTopicDefinition(
            id = "t89",
            chapterNumber = 8,
            learningNumber = 111,
            displayLabel = "فصل ۸ · موضوع ۱۱۱",
            title = "HLC — Highlight Compensation"
        ),
        NativeTopicDefinition(
            id = "t90",
            chapterNumber = 8,
            learningNumber = 112,
            displayLabel = "فصل ۸ · موضوع ۱۱۲",
            title = "تفاوت WDR، BLC و HLC"
        ),
        NativeTopicDefinition(
            id = "t106",
            chapterNumber = 8,
            learningNumber = 113,
            displayLabel = "فصل ۸ · موضوع ۱۱۳",
            title = "Defog"
        ),
        NativeTopicDefinition(
            id = "t107",
            chapterNumber = 8,
            learningNumber = 114,
            displayLabel = "فصل ۸ · موضوع ۱۱۴",
            title = "EIS — Electronic Image Stabilization"
        ),
        NativeTopicDefinition(
            id = "t91",
            chapterNumber = 8,
            learningNumber = 115,
            displayLabel = "فصل ۸ · موضوع ۱۱۵",
            title = "IR — Infrared"
        ),
        NativeTopicDefinition(
            id = "t92",
            chapterNumber = 8,
            learningNumber = 116,
            displayLabel = "فصل ۸ · موضوع ۱۱۶",
            title = "Night Vision — دید در شب"
        ),
        NativeTopicDefinition(
            id = "t93",
            chapterNumber = 8,
            learningNumber = 117,
            displayLabel = "فصل ۸ · موضوع ۱۱۷",
            title = "ICR — IR Cut Filter"
        ),
        NativeTopicDefinition(
            id = "t94",
            chapterNumber = 8,
            learningNumber = 118,
            displayLabel = "فصل ۸ · موضوع ۱۱۸",
            title = "دوربین Day/Night"
        ),
        NativeTopicDefinition(
            id = "t95",
            chapterNumber = 8,
            learningNumber = 119,
            displayLabel = "فصل ۸ · موضوع ۱۱۹",
            title = "چرا تصویر دوربین در شب سیاه و سفید می‌شود؟"
        ),
        NativeTopicDefinition(
            id = "t96",
            chapterNumber = 8,
            learningNumber = 120,
            displayLabel = "فصل ۸ · موضوع ۱۲۰",
            title = "IR Range"
        ),
        NativeTopicDefinition(
            id = "t97",
            chapterNumber = 8,
            learningNumber = 121,
            displayLabel = "فصل ۸ · موضوع ۱۲۱",
            title = "آیا IR 50m در همه شرایط ۵۰ متر می‌دهد؟"
        ),
        NativeTopicDefinition(
            id = "t98",
            chapterNumber = 8,
            learningNumber = 122,
            displayLabel = "فصل ۸ · موضوع ۱۲۲",
            title = "Smart IR"
        ),
        NativeTopicDefinition(
            id = "t99",
            chapterNumber = 8,
            learningNumber = 123,
            displayLabel = "فصل ۸ · موضوع ۱۲۳",
            title = "چرا چهره فرد نزدیک دوربین در شب سفید می‌شود؟"
        ),
        NativeTopicDefinition(
            id = "t109",
            chapterNumber = 9,
            learningNumber = 124,
            displayLabel = "فصل ۹ · موضوع ۱۲۴",
            title = "انواع بدنه: Dome، Bullet، Turret، Box"
        ),
        NativeTopicDefinition(
            id = "t110",
            chapterNumber = 9,
            learningNumber = 125,
            displayLabel = "فصل ۹ · موضوع ۱۲۵",
            title = "PTZ — Pan, Tilt, Zoom"
        ),
        NativeTopicDefinition(
            id = "t111",
            chapterNumber = 9,
            learningNumber = 126,
            displayLabel = "فصل ۹ · موضوع ۱۲۶",
            title = "کاربرد دوربین PTZ"
        ),
        NativeTopicDefinition(
            id = "t112",
            chapterNumber = 9,
            learningNumber = 127,
            displayLabel = "فصل ۹ · موضوع ۱۲۷",
            title = "آیا PTZ جایگزین کامل دوربین‌های ثابت است؟"
        ),
        NativeTopicDefinition(
            id = "t113",
            chapterNumber = 9,
            learningNumber = 128,
            displayLabel = "فصل ۹ · موضوع ۱۲۸",
            title = "Fisheye — دوربین چشم‌ماهی"
        ),
        NativeTopicDefinition(
            id = "t114",
            chapterNumber = 9,
            learningNumber = 129,
            displayLabel = "فصل ۹ · موضوع ۱۲۹",
            title = "دوربین حرارتی و LPR/ANPR"
        ),
        NativeTopicDefinition(
            id = "t126",
            chapterNumber = 10,
            learningNumber = 130,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۰",
            title = "Uplink"
        ),
        NativeTopicDefinition(
            id = "t127",
            chapterNumber = 10,
            learningNumber = 131,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۱",
            title = "چرا ظرفیت Uplink مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t128",
            chapterNumber = 10,
            learningNumber = 132,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۲",
            title = "آیا یک Switch گیگابیتی همیشه برای دوربین‌ها کافی است؟"
        ),
        NativeTopicDefinition(
            id = "t129",
            chapterNumber = 10,
            learningNumber = 133,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۳",
            title = "Bandwidth"
        ),
        NativeTopicDefinition(
            id = "t130",
            chapterNumber = 10,
            learningNumber = 134,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۴",
            title = "چگونه پهنای باند مورد نیاز دوربین‌ها را محاسبه می‌کنیم؟"
        ),
        NativeTopicDefinition(
            id = "t131",
            chapterNumber = 10,
            learningNumber = 135,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۵",
            title = "مثال: ۳۲ دوربین ۶ Mbps"
        ),
        NativeTopicDefinition(
            id = "t132",
            chapterNumber = 10,
            learningNumber = 136,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۶",
            title = "چرا نباید دقیقاً به اندازه مجموع Bitrate، ظرفیت انتخاب شود؟"
        ),
        NativeTopicDefinition(
            id = "t133",
            chapterNumber = 10,
            learningNumber = 137,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۷",
            title = "Packet Loss در CCTV"
        ),
        NativeTopicDefinition(
            id = "t134",
            chapterNumber = 10,
            learningNumber = 138,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۸",
            title = "Latency در CCTV"
        ),
        NativeTopicDefinition(
            id = "t135",
            chapterNumber = 10,
            learningNumber = 139,
            displayLabel = "فصل ۱۰ · موضوع ۱۳۹",
            title = "Jitter در CCTV"
        ),
        NativeTopicDefinition(
            id = "t136",
            chapterNumber = 10,
            learningNumber = 140,
            displayLabel = "فصل ۱۰ · موضوع ۱۴۰",
            title = "چه عواملی باعث قطع یا ناپایداری تصویر دوربین IP می‌شوند؟"
        ),
        NativeTopicDefinition(
            id = "t144",
            chapterNumber = 11,
            learningNumber = 141,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۱",
            title = "کابل شبکه مناسب: Cat5e، Cat6، Cat6A"
        ),
        NativeTopicDefinition(
            id = "t145",
            chapterNumber = 11,
            learningNumber = 142,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۲",
            title = "حداکثر طول معمول لینک مسی Ethernet"
        ),
        NativeTopicDefinition(
            id = "t146",
            chapterNumber = 11,
            learningNumber = 143,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۳",
            title = "اگر فاصله دوربین تا Switch بیش از ۱۰۰ متر باشد چه می‌کنیم؟"
        ),
        NativeTopicDefinition(
            id = "t147",
            chapterNumber = 11,
            learningNumber = 144,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۴",
            title = "فیبر نوری چیست؟"
        ),
        NativeTopicDefinition(
            id = "t148",
            chapterNumber = 11,
            learningNumber = 145,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۵",
            title = "Multi Mode و Single Mode"
        ),
        NativeTopicDefinition(
            id = "t149",
            chapterNumber = 11,
            learningNumber = 146,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۶",
            title = "آیا می‌توان برق دوربین را از فیبر منتقل کرد؟"
        ),
        NativeTopicDefinition(
            id = "t150",
            chapterNumber = 11,
            learningNumber = 147,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۷",
            title = "PoE Extender"
        ),
        NativeTopicDefinition(
            id = "t151",
            chapterNumber = 11,
            learningNumber = 148,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۸",
            title = "Patch Panel"
        ),
        NativeTopicDefinition(
            id = "t152",
            chapterNumber = 11,
            learningNumber = 149,
            displayLabel = "فصل ۱۱ · موضوع ۱۴۹",
            title = "Rack"
        ),
        NativeTopicDefinition(
            id = "t153",
            chapterNumber = 11,
            learningNumber = 150,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۰",
            title = "PDU — Power Distribution Unit"
        ),
        NativeTopicDefinition(
            id = "t154",
            chapterNumber = 11,
            learningNumber = 151,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۱",
            title = "چرا کابل‌کشی CCTV باید استاندارد و مستندسازی شود؟"
        ),
        NativeTopicDefinition(
            id = "t155",
            chapterNumber = 11,
            learningNumber = 152,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۲",
            title = "Labeling"
        ),
        NativeTopicDefinition(
            id = "t156",
            chapterNumber = 11,
            learningNumber = 153,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۳",
            title = "چرا مستندسازی شبکه اهمیت دارد؟"
        ),
        NativeTopicDefinition(
            id = "t305",
            chapterNumber = 11,
            learningNumber = 154,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۴",
            title = "ترتیب رنگ‌ها: T568A و T568B"
        ),
        NativeTopicDefinition(
            id = "t310",
            chapterNumber = 11,
            learningNumber = 155,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۵",
            title = "مراحل کابل‌کشی"
        ),
        NativeTopicDefinition(
            id = "t311",
            chapterNumber = 11,
            learningNumber = 156,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۶",
            title = "مراحل سر‌زدن RJ45 قدم‌به‌قدم"
        ),
        NativeTopicDefinition(
            id = "t312",
            chapterNumber = 11,
            learningNumber = 157,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۷",
            title = "پانچ Keystone و Patch Panel"
        ),
        NativeTopicDefinition(
            id = "t313",
            chapterNumber = 11,
            learningNumber = 158,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۸",
            title = "انواع کانکتور و فیش"
        ),
        NativeTopicDefinition(
            id = "t380",
            chapterNumber = 11,
            learningNumber = 159,
            displayLabel = "فصل ۱۱ · موضوع ۱۵۹",
            title = "Wi-Fi در CCTV: بریج بی‌سیم، ظرفیت واقعی و امنیت WPA2/WPA3"
        ),
        NativeTopicDefinition(
            id = "t157",
            chapterNumber = 12,
            learningNumber = 160,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۰",
            title = "Storage چیست؟"
        ),
        NativeTopicDefinition(
            id = "t158",
            chapterNumber = 12,
            learningNumber = 161,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۱",
            title = "چه عواملی حجم Storage مورد نیاز را تعیین می‌کنند؟"
        ),
        NativeTopicDefinition(
            id = "t159",
            chapterNumber = 12,
            learningNumber = 162,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۲",
            title = "رابطه تقریبی محاسبه Storage"
        ),
        NativeTopicDefinition(
            id = "t160",
            chapterNumber = 12,
            learningNumber = 163,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۳",
            title = "مثال: یک دوربین ۴Mbps، ۳۰ روز"
        ),
        NativeTopicDefinition(
            id = "t161",
            chapterNumber = 12,
            learningNumber = 164,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۴",
            title = "مثال: ۱۰ دوربین ۴Mbps، ۳۰ روز"
        ),
        NativeTopicDefinition(
            id = "t162",
            chapterNumber = 12,
            learningNumber = 165,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۵",
            title = "آیا محاسبه Storage همیشه دقیق است؟"
        ),
        NativeTopicDefinition(
            id = "t163",
            chapterNumber = 12,
            learningNumber = 166,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۶",
            title = "Continuous Recording"
        ),
        NativeTopicDefinition(
            id = "t164",
            chapterNumber = 12,
            learningNumber = 167,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۷",
            title = "Motion Recording"
        ),
        NativeTopicDefinition(
            id = "t165",
            chapterNumber = 12,
            learningNumber = 168,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۸",
            title = "آیا Motion Recording همیشه بهتر است؟"
        ),
        NativeTopicDefinition(
            id = "t166",
            chapterNumber = 12,
            learningNumber = 169,
            displayLabel = "فصل ۱۲ · موضوع ۱۶۹",
            title = "Pre-Recording"
        ),
        NativeTopicDefinition(
            id = "t167",
            chapterNumber = 12,
            learningNumber = 170,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۰",
            title = "Post-Recording"
        ),
        NativeTopicDefinition(
            id = "t193",
            chapterNumber = 12,
            learningNumber = 171,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۱",
            title = "Storage Retention"
        ),
        NativeTopicDefinition(
            id = "t194",
            chapterNumber = 12,
            learningNumber = 172,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۲",
            title = "آیا تعیین Retention فقط به ظرفیت هارد بستگی دارد؟"
        ),
        NativeTopicDefinition(
            id = "t168",
            chapterNumber = 12,
            learningNumber = 173,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۳",
            title = "RAID چیست؟"
        ),
        NativeTopicDefinition(
            id = "t169",
            chapterNumber = 12,
            learningNumber = 174,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۴",
            title = "آیا RAID جایگزین Backup است؟ (بخش سوم)"
        ),
        NativeTopicDefinition(
            id = "t170",
            chapterNumber = 12,
            learningNumber = 175,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۵",
            title = "RAID 0"
        ),
        NativeTopicDefinition(
            id = "t171",
            chapterNumber = 12,
            learningNumber = 176,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۶",
            title = "RAID 1"
        ),
        NativeTopicDefinition(
            id = "t172",
            chapterNumber = 12,
            learningNumber = 177,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۷",
            title = "RAID 5"
        ),
        NativeTopicDefinition(
            id = "t173",
            chapterNumber = 12,
            learningNumber = 178,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۸",
            title = "RAID 6"
        ),
        NativeTopicDefinition(
            id = "t174",
            chapterNumber = 12,
            learningNumber = 179,
            displayLabel = "فصل ۱۲ · موضوع ۱۷۹",
            title = "RAID 10"
        ),
        NativeTopicDefinition(
            id = "t175",
            chapterNumber = 12,
            learningNumber = 180,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۰",
            title = "NAS"
        ),
        NativeTopicDefinition(
            id = "t176",
            chapterNumber = 12,
            learningNumber = 181,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۱",
            title = "SAN — Storage Area Network"
        ),
        NativeTopicDefinition(
            id = "t177",
            chapterNumber = 12,
            learningNumber = 182,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۲",
            title = "تفاوت NAS و SAN"
        ),
        NativeTopicDefinition(
            id = "t178",
            chapterNumber = 12,
            learningNumber = 183,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۳",
            title = "چرا HDD مخصوص Surveillance اهمیت دارد؟"
        ),
        NativeTopicDefinition(
            id = "t280",
            chapterNumber = 12,
            learningNumber = 184,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۴",
            title = "Backup"
        ),
        NativeTopicDefinition(
            id = "t281",
            chapterNumber = 12,
            learningNumber = 185,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۵",
            title = "آیا RAID جایگزین Backup است؟ (بخش ششم)"
        ),
        NativeTopicDefinition(
            id = "t282",
            chapterNumber = 12,
            learningNumber = 186,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۶",
            title = "Disaster Recovery"
        ),
        NativeTopicDefinition(
            id = "t283",
            chapterNumber = 12,
            learningNumber = 187,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۷",
            title = "RPO — Recovery Point Objective"
        ),
        NativeTopicDefinition(
            id = "t284",
            chapterNumber = 12,
            learningNumber = 188,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۸",
            title = "RTO — Recovery Time Objective"
        ),
        NativeTopicDefinition(
            id = "t285",
            chapterNumber = 12,
            learningNumber = 189,
            displayLabel = "فصل ۱۲ · موضوع ۱۸۹",
            title = "تفاوت RPO و RTO"
        ),
        NativeTopicDefinition(
            id = "t179",
            chapterNumber = 13,
            learningNumber = 190,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۰",
            title = "UPS چیست؟"
        ),
        NativeTopicDefinition(
            id = "t180",
            chapterNumber = 13,
            learningNumber = 191,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۱",
            title = "چرا UPS برای CCTV مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t181",
            chapterNumber = 13,
            learningNumber = 192,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۲",
            title = "آیا UPS فقط برای NVR لازم است؟"
        ),
        NativeTopicDefinition(
            id = "t182",
            chapterNumber = 13,
            learningNumber = 193,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۳",
            title = "اگر دوربین PoE باشد و NVR روی UPS باشد، سیستم کار می‌کند؟"
        ),
        NativeTopicDefinition(
            id = "t183",
            chapterNumber = 13,
            learningNumber = 194,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۴",
            title = "زنجیره برق CCTV"
        ),
        NativeTopicDefinition(
            id = "t184",
            chapterNumber = 13,
            learningNumber = 195,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۵",
            title = "چرا ظرفیت UPS باید محاسبه شود؟"
        ),
        NativeTopicDefinition(
            id = "t185",
            chapterNumber = 13,
            learningNumber = 196,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۶",
            title = "Failover"
        ),
        NativeTopicDefinition(
            id = "t186",
            chapterNumber = 13,
            learningNumber = 197,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۷",
            title = "مثال Failover در CCTV"
        ),
        NativeTopicDefinition(
            id = "t187",
            chapterNumber = 13,
            learningNumber = 198,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۸",
            title = "Health Monitoring"
        ),
        NativeTopicDefinition(
            id = "t188",
            chapterNumber = 13,
            learningNumber = 199,
            displayLabel = "فصل ۱۳ · موضوع ۱۹۹",
            title = "چرا Monitoring برای CCTV مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t189",
            chapterNumber = 13,
            learningNumber = 200,
            displayLabel = "فصل ۱۳ · موضوع ۲۰۰",
            title = "NTP — Network Time Protocol"
        ),
        NativeTopicDefinition(
            id = "t190",
            chapterNumber = 13,
            learningNumber = 201,
            displayLabel = "فصل ۱۳ · موضوع ۲۰۱",
            title = "چرا زمان صحیح در CCTV بسیار مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t191",
            chapterNumber = 13,
            learningNumber = 202,
            displayLabel = "فصل ۱۳ · موضوع ۲۰۲",
            title = "اگر ساعت دوربین با NVR اختلاف داشته باشد چه مشکلی ایجاد می‌شود؟"
        ),
        NativeTopicDefinition(
            id = "t192",
            chapterNumber = 13,
            learningNumber = 203,
            displayLabel = "فصل ۱۳ · موضوع ۲۰۳",
            title = "Time Drift"
        ),
        NativeTopicDefinition(
            id = "t115",
            chapterNumber = 14,
            learningNumber = 204,
            displayLabel = "فصل ۱۴ · موضوع ۲۰۴",
            title = "طراحی سیستم نظارت تصویری از کجا شروع می‌شود؟"
        ),
        NativeTopicDefinition(
            id = "t116",
            chapterNumber = 14,
            learningNumber = 205,
            displayLabel = "فصل ۱۴ · موضوع ۲۰۵",
            title = "اولین سؤال در طراحی دوربین چیست؟"
        ),
        NativeTopicDefinition(
            id = "t117",
            chapterNumber = 14,
            learningNumber = 206,
            displayLabel = "فصل ۱۴ · موضوع ۲۰۶",
            title = "چرا تعیین هدف دوربین مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t118",
            chapterNumber = 14,
            learningNumber = 207,
            displayLabel = "فصل ۱۴ · موضوع ۲۰۷",
            title = "نقاط حساس در یک محیط"
        ),
        NativeTopicDefinition(
            id = "t119",
            chapterNumber = 14,
            learningNumber = 208,
            displayLabel = "فصل ۱۴ · موضوع ۲۰۸",
            title = "آیا باید تمام محیط را با یک نوع دوربین پوشش داد؟"
        ),
        NativeTopicDefinition(
            id = "t120",
            chapterNumber = 14,
            learningNumber = 209,
            displayLabel = "فصل ۱۴ · موضوع ۲۰۹",
            title = "Camera Coverage"
        ),
        NativeTopicDefinition(
            id = "t121",
            chapterNumber = 14,
            learningNumber = 210,
            displayLabel = "فصل ۱۴ · موضوع ۲۱۰",
            title = "Overlap — همپوشانی دوربین‌ها"
        ),
        NativeTopicDefinition(
            id = "t122",
            chapterNumber = 14,
            learningNumber = 211,
            displayLabel = "فصل ۱۴ · موضوع ۲۱۱",
            title = "آیا همپوشانی دوربین‌ها همیشه ضروری است؟"
        ),
        NativeTopicDefinition(
            id = "t123",
            chapterNumber = 14,
            learningNumber = 212,
            displayLabel = "فصل ۱۴ · موضوع ۲۱۲",
            title = "Redundancy — افزونگی"
        ),
        NativeTopicDefinition(
            id = "t124",
            chapterNumber = 14,
            learningNumber = 213,
            displayLabel = "فصل ۱۴ · موضوع ۲۱۳",
            title = "Single Point of Failure (SPOF)"
        ),
        NativeTopicDefinition(
            id = "t125",
            chapterNumber = 14,
            learningNumber = 214,
            displayLabel = "فصل ۱۴ · موضوع ۲۱۴",
            title = "چگونه Single Point of Failure را کاهش می‌دهیم؟"
        ),
        NativeTopicDefinition(
            id = "t195",
            chapterNumber = 15,
            learningNumber = 215,
            displayLabel = "فصل ۱۵ · موضوع ۲۱۵",
            title = "امنیت فیزیکی چیست؟"
        ),
        NativeTopicDefinition(
            id = "t196",
            chapterNumber = 15,
            learningNumber = 216,
            displayLabel = "فصل ۱۵ · موضوع ۲۱۶",
            title = "هدف امنیت فیزیکی در سیستم نظارت تصویری"
        ),
        NativeTopicDefinition(
            id = "t197",
            chapterNumber = 15,
            learningNumber = 217,
            displayLabel = "فصل ۱۵ · موضوع ۲۱۷",
            title = "چرا امنیت فیزیکی و امنیت سایبری به یکدیگر مرتبط هستند؟"
        ),
        NativeTopicDefinition(
            id = "t198",
            chapterNumber = 15,
            learningNumber = 218,
            displayLabel = "فصل ۱۵ · موضوع ۲۱۸",
            title = "مهم‌ترین تهدیدهای فیزیکی برای دوربین"
        ),
        NativeTopicDefinition(
            id = "t199",
            chapterNumber = 15,
            learningNumber = 219,
            displayLabel = "فصل ۱۵ · موضوع ۲۱۹",
            title = "اصل دفاع در عمق (Defense in Depth)"
        ),
        NativeTopicDefinition(
            id = "t200",
            chapterNumber = 15,
            learningNumber = 220,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۰",
            title = "Tamper Detection"
        ),
        NativeTopicDefinition(
            id = "t201",
            chapterNumber = 15,
            learningNumber = 221,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۱",
            title = "اگر فردی دوربین را به سمت دیگری بچرخاند چه راهکاری داریم؟"
        ),
        NativeTopicDefinition(
            id = "t202",
            chapterNumber = 15,
            learningNumber = 222,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۲",
            title = "آیا Tamper Detection جایگزین امنیت فیزیکی است؟"
        ),
        NativeTopicDefinition(
            id = "t203",
            chapterNumber = 15,
            learningNumber = 223,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۳",
            title = "حفاظت کابل دوربین در برابر خرابکاری"
        ),
        NativeTopicDefinition(
            id = "t204",
            chapterNumber = 15,
            learningNumber = 224,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۴",
            title = "آیا کابل شبکه دوربین باید در معرض دید باشد؟"
        ),
        NativeTopicDefinition(
            id = "t205",
            chapterNumber = 15,
            learningNumber = 225,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۵",
            title = "چرا رک باید قفل داشته باشد؟"
        ),
        NativeTopicDefinition(
            id = "t206",
            chapterNumber = 15,
            learningNumber = 226,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۶",
            title = "Access Control"
        ),
        NativeTopicDefinition(
            id = "t207",
            chapterNumber = 15,
            learningNumber = 227,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۷",
            title = "انواع کنترل دسترسی فیزیکی"
        ),
        NativeTopicDefinition(
            id = "t208",
            chapterNumber = 15,
            learningNumber = 228,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۸",
            title = "اصل Least Privilege در کنترل دسترسی فیزیکی"
        ),
        NativeTopicDefinition(
            id = "t209",
            chapterNumber = 15,
            learningNumber = 229,
            displayLabel = "فصل ۱۵ · موضوع ۲۲۹",
            title = "Visitor Management"
        ),
        NativeTopicDefinition(
            id = "t210",
            chapterNumber = 15,
            learningNumber = 230,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۰",
            title = "چرا ثبت ورود و خروج مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t211",
            chapterNumber = 15,
            learningNumber = 231,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۱",
            title = "Mantrap"
        ),
        NativeTopicDefinition(
            id = "t212",
            chapterNumber = 15,
            learningNumber = 232,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۲",
            title = "Anti-Tailgating"
        ),
        NativeTopicDefinition(
            id = "t213",
            chapterNumber = 15,
            learningNumber = 233,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۳",
            title = "Single Point of Failure (تکمیلی)"
        ),
        NativeTopicDefinition(
            id = "t214",
            chapterNumber = 15,
            learningNumber = 234,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۴",
            title = "رک امن"
        ),
        NativeTopicDefinition(
            id = "t215",
            chapterNumber = 15,
            learningNumber = 235,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۵",
            title = "اتاق مانیتورینگ چیست؟"
        ),
        NativeTopicDefinition(
            id = "t216",
            chapterNumber = 15,
            learningNumber = 236,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۶",
            title = "ویژگی‌های مهم اتاق مانیتورینگ"
        ),
        NativeTopicDefinition(
            id = "t217",
            chapterNumber = 15,
            learningNumber = 237,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۷",
            title = "آیا همه افراد باید اجازه ورود به اتاق مانیتورینگ داشته باشند؟"
        ),
        NativeTopicDefinition(
            id = "t218",
            chapterNumber = 15,
            learningNumber = 238,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۸",
            title = "چرا مانیتورهای اتاق کنترل باید به شکل مناسب قرار بگیرند؟"
        ),
        NativeTopicDefinition(
            id = "t219",
            chapterNumber = 15,
            learningNumber = 239,
            displayLabel = "فصل ۱۵ · موضوع ۲۳۹",
            title = "آیا اتاق مانیتورینگ باید فقط به یک اپراتور وابسته باشد؟"
        ),
        NativeTopicDefinition(
            id = "t220",
            chapterNumber = 16,
            learningNumber = 240,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۰",
            title = "Environmental Monitoring"
        ),
        NativeTopicDefinition(
            id = "t221",
            chapterNumber = 16,
            learningNumber = 241,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۱",
            title = "چرا دمای بالا برای تجهیزات شبکه و Storage خطرناک است؟"
        ),
        NativeTopicDefinition(
            id = "t222",
            chapterNumber = 16,
            learningNumber = 242,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۲",
            title = "چرا رطوبت مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t223",
            chapterNumber = 16,
            learningNumber = 243,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۳",
            title = "HVAC"
        ),
        NativeTopicDefinition(
            id = "t224",
            chapterNumber = 16,
            learningNumber = 244,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۴",
            title = "CRAC و CRAH"
        ),
        NativeTopicDefinition(
            id = "t225",
            chapterNumber = 16,
            learningNumber = 245,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۵",
            title = "Cold Aisle و Hot Aisle"
        ),
        NativeTopicDefinition(
            id = "t293",
            chapterNumber = 16,
            learningNumber = 246,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۶",
            title = "TIA-942 و استانداردهای دیتاسنتر"
        ),
        NativeTopicDefinition(
            id = "t226",
            chapterNumber = 16,
            learningNumber = 247,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۷",
            title = "Fire Detection — تشخیص حریق"
        ),
        NativeTopicDefinition(
            id = "t227",
            chapterNumber = 16,
            learningNumber = 248,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۸",
            title = "Fire Suppression — اطفای حریق"
        ),
        NativeTopicDefinition(
            id = "t228",
            chapterNumber = 16,
            learningNumber = 249,
            displayLabel = "فصل ۱۶ · موضوع ۲۴۹",
            title = "آیا برای اتاق تجهیزات فقط از کپسول آتش‌نشانی معمولی استفاده می‌شود؟"
        ),
        NativeTopicDefinition(
            id = "t229",
            chapterNumber = 16,
            learningNumber = 250,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۰",
            title = "چرا آب برای تجهیزات الکتریکی مشکل‌ساز است؟"
        ),
        NativeTopicDefinition(
            id = "t230",
            chapterNumber = 16,
            learningNumber = 251,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۱",
            title = "UPS چه نقشی در امنیت فیزیکی دارد؟"
        ),
        NativeTopicDefinition(
            id = "t231",
            chapterNumber = 16,
            learningNumber = 252,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۲",
            title = "Generator — مولد برق اضطراری"
        ),
        NativeTopicDefinition(
            id = "t232",
            chapterNumber = 16,
            learningNumber = 253,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۳",
            title = "تفاوت UPS و Generator"
        ),
        NativeTopicDefinition(
            id = "t233",
            chapterNumber = 16,
            learningNumber = 254,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۴",
            title = "Surge Protection — SPD"
        ),
        NativeTopicDefinition(
            id = "t234",
            chapterNumber = 16,
            learningNumber = 255,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۵",
            title = "ارت (Earthing)"
        ),
        NativeTopicDefinition(
            id = "t235",
            chapterNumber = 16,
            learningNumber = 256,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۶",
            title = "آیا ارت جایگزین UPS است؟"
        ),
        NativeTopicDefinition(
            id = "t236",
            chapterNumber = 16,
            learningNumber = 257,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۷",
            title = "IP Rating"
        ),
        NativeTopicDefinition(
            id = "t237",
            chapterNumber = 16,
            learningNumber = 258,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۸",
            title = "IK Rating"
        ),
        NativeTopicDefinition(
            id = "t238",
            chapterNumber = 16,
            learningNumber = 259,
            displayLabel = "فصل ۱۶ · موضوع ۲۵۹",
            title = "Camera Housing"
        ),
        NativeTopicDefinition(
            id = "t239",
            chapterNumber = 16,
            learningNumber = 260,
            displayLabel = "فصل ۱۶ · موضوع ۲۶۰",
            title = "چک‌لیست نهایی امنیت فیزیکی"
        ),
        NativeTopicDefinition(
            id = "t240",
            chapterNumber = 17,
            learningNumber = 261,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۱",
            title = "چرا استفاده از Password پیش‌فرض خطرناک است؟"
        ),
        NativeTopicDefinition(
            id = "t241",
            chapterNumber = 17,
            learningNumber = 262,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۲",
            title = "Password مناسب چه ویژگی‌هایی دارد؟"
        ),
        NativeTopicDefinition(
            id = "t242",
            chapterNumber = 17,
            learningNumber = 263,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۳",
            title = "Password Manager"
        ),
        NativeTopicDefinition(
            id = "t243",
            chapterNumber = 17,
            learningNumber = 264,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۴",
            title = "چرا نباید یک Password را برای همه دوربین‌ها استفاده کرد؟"
        ),
        NativeTopicDefinition(
            id = "t244",
            chapterNumber = 17,
            learningNumber = 265,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۵",
            title = "Account Management"
        ),
        NativeTopicDefinition(
            id = "t245",
            chapterNumber = 17,
            learningNumber = 266,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۶",
            title = "چرا حساب کاربری فردی بهتر از حساب مشترک است؟"
        ),
        NativeTopicDefinition(
            id = "t246",
            chapterNumber = 17,
            learningNumber = 267,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۷",
            title = "Accountability"
        ),
        NativeTopicDefinition(
            id = "t247",
            chapterNumber = 17,
            learningNumber = 268,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۸",
            title = "RBAC — Role-Based Access Control"
        ),
        NativeTopicDefinition(
            id = "t248",
            chapterNumber = 17,
            learningNumber = 269,
            displayLabel = "فصل ۱۷ · موضوع ۲۶۹",
            title = "Administrator"
        ),
        NativeTopicDefinition(
            id = "t249",
            chapterNumber = 17,
            learningNumber = 270,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۰",
            title = "Operator"
        ),
        NativeTopicDefinition(
            id = "t250",
            chapterNumber = 17,
            learningNumber = 271,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۱",
            title = "Viewer"
        ),
        NativeTopicDefinition(
            id = "t251",
            chapterNumber = 17,
            learningNumber = 272,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۲",
            title = "Firmware"
        ),
        NativeTopicDefinition(
            id = "t252",
            chapterNumber = 17,
            learningNumber = 273,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۳",
            title = "چرا Firmware Update مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t253",
            chapterNumber = 17,
            learningNumber = 274,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۴",
            title = "آیا باید هر Firmware جدید را بدون بررسی نصب کرد؟"
        ),
        NativeTopicDefinition(
            id = "t254",
            chapterNumber = 17,
            learningNumber = 275,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۵",
            title = "Patch Management"
        ),
        NativeTopicDefinition(
            id = "t255",
            chapterNumber = 17,
            learningNumber = 276,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۶",
            title = "چرا Firmware غیررسمی خطرناک است؟"
        ),
        NativeTopicDefinition(
            id = "t256",
            chapterNumber = 17,
            learningNumber = 277,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۷",
            title = "Secure Configuration"
        ),
        NativeTopicDefinition(
            id = "t257",
            chapterNumber = 17,
            learningNumber = 278,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۸",
            title = "Attack Surface"
        ),
        NativeTopicDefinition(
            id = "t258",
            chapterNumber = 17,
            learningNumber = 279,
            displayLabel = "فصل ۱۷ · موضوع ۲۷۹",
            title = "چگونه Attack Surface دوربین را کاهش می‌دهیم؟"
        ),
        NativeTopicDefinition(
            id = "t259",
            chapterNumber = 17,
            learningNumber = 280,
            displayLabel = "فصل ۱۷ · موضوع ۲۸۰",
            title = "UPnP"
        ),
        NativeTopicDefinition(
            id = "t260",
            chapterNumber = 17,
            learningNumber = 281,
            displayLabel = "فصل ۱۷ · موضوع ۲۸۱",
            title = "Port Forwarding"
        ),
        NativeTopicDefinition(
            id = "t261",
            chapterNumber = 17,
            learningNumber = 282,
            displayLabel = "فصل ۱۷ · موضوع ۲۸۲",
            title = "چرا نباید دوربین را مستقیم روی اینترنت قرار داد؟"
        ),
        NativeTopicDefinition(
            id = "t262",
            chapterNumber = 17,
            learningNumber = 283,
            displayLabel = "فصل ۱۷ · موضوع ۲۸۳",
            title = "اولین کار پس از نصب دوربین IP"
        ),
        NativeTopicDefinition(
            id = "t263",
            chapterNumber = 17,
            learningNumber = 284,
            displayLabel = "فصل ۱۷ · موضوع ۲۸۴",
            title = "Hardening NVR — ۱۱ قدم اساسی"
        ),
        NativeTopicDefinition(
            id = "t264",
            chapterNumber = 17,
            learningNumber = 285,
            displayLabel = "فصل ۱۷ · موضوع ۲۸۵",
            title = "پاسخ کلاسیک مصاحبه — چطور CCTV را امن می‌کنید؟"
        ),
        NativeTopicDefinition(
            id = "t267",
            chapterNumber = 18,
            learningNumber = 286,
            displayLabel = "فصل ۱۸ · موضوع ۲۸۶",
            title = "Hash"
        ),
        NativeTopicDefinition(
            id = "t268",
            chapterNumber = 18,
            learningNumber = 287,
            displayLabel = "فصل ۱۸ · موضوع ۲۸۷",
            title = "Hash vs Encryption"
        ),
        NativeTopicDefinition(
            id = "t269",
            chapterNumber = 18,
            learningNumber = 288,
            displayLabel = "فصل ۱۸ · موضوع ۲۸۸",
            title = "MD5، SHA-1، SHA-256"
        ),
        NativeTopicDefinition(
            id = "t271",
            chapterNumber = 18,
            learningNumber = 289,
            displayLabel = "فصل ۱۸ · موضوع ۲۸۹",
            title = "Symmetric Encryption — رمزنگاری متقارن"
        ),
        NativeTopicDefinition(
            id = "t272",
            chapterNumber = 18,
            learningNumber = 290,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۰",
            title = "Asymmetric Encryption — رمزنگاری نامتقارن"
        ),
        NativeTopicDefinition(
            id = "t274",
            chapterNumber = 18,
            learningNumber = 291,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۱",
            title = "تفاوت Symmetric و Asymmetric"
        ),
        NativeTopicDefinition(
            id = "t270",
            chapterNumber = 18,
            learningNumber = 292,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۲",
            title = "AES"
        ),
        NativeTopicDefinition(
            id = "t273",
            chapterNumber = 18,
            learningNumber = 293,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۳",
            title = "AES-256"
        ),
        NativeTopicDefinition(
            id = "t275",
            chapterNumber = 18,
            learningNumber = 294,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۴",
            title = "Certificate — گواهی دیجیتال"
        ),
        NativeTopicDefinition(
            id = "t265",
            chapterNumber = 18,
            learningNumber = 295,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۵",
            title = "TLS"
        ),
        NativeTopicDefinition(
            id = "t266",
            chapterNumber = 18,
            learningNumber = 296,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۶",
            title = "SSL"
        ),
        NativeTopicDefinition(
            id = "t276",
            chapterNumber = 18,
            learningNumber = 297,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۷",
            title = "Logging"
        ),
        NativeTopicDefinition(
            id = "t277",
            chapterNumber = 18,
            learningNumber = 298,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۸",
            title = "چرا Log مهم است؟"
        ),
        NativeTopicDefinition(
            id = "t278",
            chapterNumber = 18,
            learningNumber = 299,
            displayLabel = "فصل ۱۸ · موضوع ۲۹۹",
            title = "SIEM"
        ),
        NativeTopicDefinition(
            id = "t279",
            chapterNumber = 18,
            learningNumber = 300,
            displayLabel = "فصل ۱۸ · موضوع ۳۰۰",
            title = "آیا هر CCTV به SIEM نیاز دارد؟"
        ),
        NativeTopicDefinition(
            id = "t291",
            chapterNumber = 19,
            learningNumber = 301,
            displayLabel = "فصل ۱۹ · موضوع ۳۰۱",
            title = "ISO/IEC 27001"
        ),
        NativeTopicDefinition(
            id = "t292",
            chapterNumber = 19,
            learningNumber = 302,
            displayLabel = "فصل ۱۹ · موضوع ۳۰۲",
            title = "ISO 22301"
        ),
        NativeTopicDefinition(
            id = "t294",
            chapterNumber = 19,
            learningNumber = 303,
            displayLabel = "فصل ۱۹ · موضوع ۳۰۳",
            title = "عیب‌یابی گام‌به‌گام + مصاحبه + چک‌لیست"
        ),
        NativeTopicDefinition(
            id = "t295",
            chapterNumber = 20,
            learningNumber = 304,
            displayLabel = "فصل ۲۰ · موضوع ۳۰۴",
            title = "ابزار عمومی نصب"
        ),
        NativeTopicDefinition(
            id = "t296",
            chapterNumber = 20,
            learningNumber = 305,
            displayLabel = "فصل ۲۰ · موضوع ۳۰۵",
            title = "ابزار کابل و شبکه"
        ),
        NativeTopicDefinition(
            id = "t297",
            chapterNumber = 20,
            learningNumber = 306,
            displayLabel = "فصل ۲۰ · موضوع ۳۰۶",
            title = "ابزار تست و تنظیم دوربین"
        ),
        NativeTopicDefinition(
            id = "t298",
            chapterNumber = 20,
            learningNumber = 307,
            displayLabel = "فصل ۲۰ · موضوع ۳۰۷",
            title = "انواع دوربین برای نصاب"
        ),
        NativeTopicDefinition(
            id = "t299",
            chapterNumber = 20,
            learningNumber = 308,
            displayLabel = "فصل ۲۰ · موضوع ۳۰۸",
            title = "انواع سوئیچ"
        ),
        NativeTopicDefinition(
            id = "t300",
            chapterNumber = 20,
            learningNumber = 309,
            displayLabel = "فصل ۲۰ · موضوع ۳۰۹",
            title = "انواع رک"
        ),
        NativeTopicDefinition(
            id = "t301",
            chapterNumber = 20,
            learningNumber = 310,
            displayLabel = "فصل ۲۰ · موضوع ۳۱۰",
            title = "انواع کابل"
        ),
        NativeTopicDefinition(
            id = "t304",
            chapterNumber = 20,
            learningNumber = 311,
            displayLabel = "فصل ۲۰ · موضوع ۳۱۱",
            title = "لوازم نصب و تغذیه"
        ),
        NativeTopicDefinition(
            id = "t306",
            chapterNumber = 20,
            learningNumber = 312,
            displayLabel = "فصل ۲۰ · موضوع ۳۱۲",
            title = "ایمنی کار نصاب"
        ),
        NativeTopicDefinition(
            id = "t307",
            chapterNumber = 20,
            learningNumber = 313,
            displayLabel = "فصل ۲۰ · موضوع ۳۱۳",
            title = "چک‌لیست کیف تکنسین"
        ),
        NativeTopicDefinition(
            id = "t308",
            chapterNumber = 20,
            learningNumber = 314,
            displayLabel = "فصل ۲۰ · موضوع ۳۱۴",
            title = "مقایسه‌ی انواع کابل"
        ),
        NativeTopicDefinition(
            id = "t309",
            chapterNumber = 20,
            learningNumber = 315,
            displayLabel = "فصل ۲۰ · موضوع ۳۱۵",
            title = "آزمایشگاه: Budget PoE و منبع تغذیه"
        ),
        NativeTopicDefinition(
            id = "t314",
            chapterNumber = 20,
            learningNumber = 316,
            displayLabel = "فصل ۲۰ · موضوع ۳۱۶",
            title = "اتصال BNC و DC"
        ),
        NativeTopicDefinition(
            id = "t316",
            chapterNumber = 20,
            learningNumber = 317,
            displayLabel = "فصل ۲۰ · موضوع ۳۱۷",
            title = "تست و عیب‌یابی کابل"
        ),
        NativeTopicDefinition(
            id = "t317",
            chapterNumber = 21,
            learningNumber = 318,
            displayLabel = "فصل ۲۱ · موضوع ۳۱۸",
            title = "مسیر کار تکنسین: از بازدید تا تحویل"
        ),
        NativeTopicDefinition(
            id = "t318",
            chapterNumber = 21,
            learningNumber = 319,
            displayLabel = "فصل ۲۱ · موضوع ۳۱۹",
            title = "مولتی‌متر: ولتاژ، پیوستگی و مقاومت"
        ),
        NativeTopicDefinition(
            id = "t319",
            chapterNumber = 21,
            learningNumber = 320,
            displayLabel = "فصل ۲۱ · موضوع ۳۲۰",
            title = "کابل‌تستر، Toner و Certifier: هر کدام چه می‌گویند؟"
        ),
        NativeTopicDefinition(
            id = "t320",
            chapterNumber = 21,
            learningNumber = 321,
            displayLabel = "فصل ۲۱ · موضوع ۳۲۱",
            title = "ابزار فیبر نوری برای تازه‌کار"
        ),
        NativeTopicDefinition(
            id = "t321",
            chapterNumber = 21,
            learningNumber = 322,
            displayLabel = "فصل ۲۱ · موضوع ۳۲۲",
            title = "ابزارهای لپ‌تاپ برای تکنسین"
        ),
        NativeTopicDefinition(
            id = "t322",
            chapterNumber = 21,
            learningNumber = 323,
            displayLabel = "فصل ۲۱ · موضوع ۳۲۳",
            title = "اندازه‌گیری تصویر: میدان دید، PPM و DORI"
        ),
        NativeTopicDefinition(
            id = "t323",
            chapterNumber = 21,
            learningNumber = 324,
            displayLabel = "فصل ۲۱ · موضوع ۳۲۴",
            title = "برچسب‌زنی و مستندسازی میدانی"
        ),
        NativeTopicDefinition(
            id = "t324",
            chapterNumber = 21,
            learningNumber = 325,
            displayLabel = "فصل ۲۱ · موضوع ۳۲۵",
            title = "عیب‌یابی میدانی با ابزار: دوربین تصویر ندارد"
        ),
        NativeTopicDefinition(
            id = "t325",
            chapterNumber = 22,
            learningNumber = 326,
            displayLabel = "فصل ۲۲ · موضوع ۳۲۶",
            title = "ساختار سامانه دوربین آنالوگ و مسیر تصویر"
        ),
        NativeTopicDefinition(
            id = "t326",
            chapterNumber = 22,
            learningNumber = 327,
            displayLabel = "فصل ۲۲ · موضوع ۳۲۷",
            title = "CVBS و HD-over-Coax؛ تفاوت نسل‌ها"
        ),
        NativeTopicDefinition(
            id = "t327",
            chapterNumber = 22,
            learningNumber = 328,
            displayLabel = "فصل ۲۲ · موضوع ۳۲۸",
            title = "مقایسه AHD، HD-TVI و HD-CVI"
        ),
        NativeTopicDefinition(
            id = "t328",
            chapterNumber = 22,
            learningNumber = 329,
            displayLabel = "فصل ۲۲ · موضوع ۳۲۹",
            title = "انتخاب دوربین آنالوگ، لنز و بدنه"
        ),
        NativeTopicDefinition(
            id = "t329",
            chapterNumber = 22,
            learningNumber = 330,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۰",
            title = "انتخاب DVR و XVR برای سامانه آنالوگ"
        ),
        NativeTopicDefinition(
            id = "t330",
            chapterNumber = 22,
            learningNumber = 331,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۱",
            title = "کابل کواکسیال RG59 و RG6 در CCTV"
        ),
        NativeTopicDefinition(
            id = "t331",
            chapterNumber = 22,
            learningNumber = 332,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۲",
            title = "ساخت و نصب BNC و انتخاب Video Balun"
        ),
        NativeTopicDefinition(
            id = "t332",
            chapterNumber = 22,
            learningNumber = 333,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۳",
            title = "کابل‌کشی کواکسیال، مسیر و اتصال زمین"
        ),
        NativeTopicDefinition(
            id = "t333",
            chapterNumber = 22,
            learningNumber = 334,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۴",
            title = "محاسبه منبع تغذیه و افت ولتاژ دوربین"
        ),
        NativeTopicDefinition(
            id = "t334",
            chapterNumber = 22,
            learningNumber = 335,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۵",
            title = "جانمایی و نصب فیزیکی دوربین آنالوگ"
        ),
        NativeTopicDefinition(
            id = "t335",
            chapterNumber = 22,
            learningNumber = 336,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۶",
            title = "راه‌اندازی اولیه DVR و تنظیم ورودی تصویر"
        ),
        NativeTopicDefinition(
            id = "t336",
            chapterNumber = 22,
            learningNumber = 337,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۷",
            title = "منوی OSD و کنترل UTC روی کواکسیال"
        ),
        NativeTopicDefinition(
            id = "t337",
            chapterNumber = 22,
            learningNumber = 338,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۸",
            title = "تنظیم نور، رنگ، WDR و دید در شب"
        ),
        NativeTopicDefinition(
            id = "t338",
            chapterNumber = 22,
            learningNumber = 339,
            displayLabel = "فصل ۲۲ · موضوع ۳۳۹",
            title = "فوکوس و لنز"
        ),
        NativeTopicDefinition(
            id = "t339",
            chapterNumber = 22,
            learningNumber = 340,
            displayLabel = "فصل ۲۲ · موضوع ۳۴۰",
            title = "ضبط، زمان‌بندی و بازپخش DVR"
        ),
        NativeTopicDefinition(
            id = "t340",
            chapterNumber = 22,
            learningNumber = 341,
            displayLabel = "فصل ۲۲ · موضوع ۳۴۱",
            title = "عیب‌یابی تصویر سیاه و NO VIDEO"
        ),
        NativeTopicDefinition(
            id = "t341",
            chapterNumber = 22,
            learningNumber = 342,
            displayLabel = "فصل ۲۲ · موضوع ۳۴۲",
            title = "عیب‌یابی نویز و خطوط تصویر"
        ),
        NativeTopicDefinition(
            id = "t342",
            chapterNumber = 22,
            learningNumber = 343,
            displayLabel = "فصل ۲۲ · موضوع ۳۴۳",
            title = "ابزار تست دوربین آنالوگ"
        ),
        NativeTopicDefinition(
            id = "t343",
            chapterNumber = 22,
            learningNumber = 344,
            displayLabel = "فصل ۲۲ · موضوع ۳۴۴",
            title = "PTZ آنالوگ، RS-485 و کنترل حرکت"
        ),
        NativeTopicDefinition(
            id = "t344",
            chapterNumber = 22,
            learningNumber = 345,
            displayLabel = "فصل ۲۲ · موضوع ۳۴۵",
            title = "بازرسی و تحویل سامانه آنالوگ"
        ),
        NativeTopicDefinition(
            id = "t345",
            chapterNumber = 22,
            learningNumber = 346,
            displayLabel = "فصل ۲۲ · موضوع ۳۴۶",
            title = "ارتقای سامانه آنالوگ به XVR یا IP"
        ),
        NativeTopicDefinition(
            id = "t302",
            chapterNumber = 23,
            learningNumber = 347,
            displayLabel = "فصل ۲۳ · موضوع ۳۴۷",
            title = "اجزای دزدگیر"
        ),
        NativeTopicDefinition(
            id = "t303",
            chapterNumber = 23,
            learningNumber = 348,
            displayLabel = "فصل ۲۳ · موضوع ۳۴۸",
            title = "زون‌بندی و سیم‌کشی دزدگیر"
        ),
        NativeTopicDefinition(
            id = "t315",
            chapterNumber = 23,
            learningNumber = 349,
            displayLabel = "فصل ۲۳ · موضوع ۳۴۹",
            title = "اتصالات و ترمینال‌های دزدگیر"
        ),
        NativeTopicDefinition(
            id = "t346",
            chapterNumber = 24,
            learningNumber = 350,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۰",
            title = "شناخت معماری دوربین سیم‌کارتی و انواع سامانه سلولی"
        ),
        NativeTopicDefinition(
            id = "t347",
            chapterNumber = 24,
            learningNumber = 351,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۱",
            title = "شبکه سلولی، LTE/4G، 5G و سازگاری سیم‌کارت"
        ),
        NativeTopicDefinition(
            id = "t348",
            chapterNumber = 24,
            learningNumber = 352,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۲",
            title = "انتخاب، فعال‌سازی و تنظیم SIM و APN"
        ),
        NativeTopicDefinition(
            id = "t349",
            chapterNumber = 24,
            learningNumber = 353,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۳",
            title = "بازدید رادیویی، آنتن و سنجش کیفیت سیگنال"
        ),
        NativeTopicDefinition(
            id = "t350",
            chapterNumber = 24,
            learningNumber = 354,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۴",
            title = "طراحی برق، باتری و سامانه خورشیدی"
        ),
        NativeTopicDefinition(
            id = "t351",
            chapterNumber = 24,
            learningNumber = 355,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۵",
            title = "محاسبه مصرف اینترنت و انتخاب بسته داده"
        ),
        NativeTopicDefinition(
            id = "t352",
            chapterNumber = 24,
            learningNumber = 356,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۶",
            title = "CGNAT، IP عمومی و روش‌های دسترسی از راه دور"
        ),
        NativeTopicDefinition(
            id = "t353",
            chapterNumber = 24,
            learningNumber = 357,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۷",
            title = "راه‌اندازی اولیه، اپلیکیشن و اتصال به پلتفرم"
        ),
        NativeTopicDefinition(
            id = "t354",
            chapterNumber = 24,
            learningNumber = 358,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۸",
            title = "ضبط محلی، کارت حافظه، ابر و مدیریت رخداد"
        ),
        NativeTopicDefinition(
            id = "t355",
            chapterNumber = 24,
            learningNumber = 359,
            displayLabel = "فصل ۲۴ · موضوع ۳۵۹",
            title = "انتخاب محل، نصب فیزیکی و حفاظت محیطی"
        ),
        NativeTopicDefinition(
            id = "t356",
            chapterNumber = 24,
            learningNumber = 360,
            displayLabel = "فصل ۲۴ · موضوع ۳۶۰",
            title = "عیب‌یابی مرحله‌ای دوربین سیم‌کارتی"
        ),
        NativeTopicDefinition(
            id = "t357",
            chapterNumber = 24,
            learningNumber = 361,
            displayLabel = "فصل ۲۴ · موضوع ۳۶۱",
            title = "امنیت سایبری، حریم خصوصی، نگهداری و تحویل"
        ),
        NativeTopicDefinition(
            id = "t358",
            chapterNumber = 24,
            learningNumber = 362,
            displayLabel = "فصل ۲۴ · موضوع ۳۶۲",
            title = "طراحی شبکه محلی چنددوربینه پشت روتر سلولی"
        ),
        NativeTopicDefinition(
            id = "t359",
            chapterNumber = 24,
            learningNumber = 363,
            displayLabel = "فصل ۲۴ · موضوع ۳۶۳",
            title = "آزمون مصرف داده و ظرفیت واقعی ارتباط سلولی"
        ),
        NativeTopicDefinition(
            id = "t360",
            chapterNumber = 24,
            learningNumber = 364,
            displayLabel = "فصل ۲۴ · موضوع ۳۶۴",
            title = "راه‌اندازی، آزمون پذیرش و تحویل سامانه سیم‌کارتی"
        ),
        NativeTopicDefinition(
            id = "t361",
            chapterNumber = 24,
            learningNumber = 365,
            displayLabel = "فصل ۲۴ · موضوع ۳۶۵",
            title = "عیب‌یابی لایه‌ای از برق تا تصویر راه دور"
        ),
        NativeTopicDefinition(
            id = "t362",
            chapterNumber = 24,
            learningNumber = 366,
            displayLabel = "فصل ۲۴ · موضوع ۳۶۶",
            title = "امنیت حساب، مالکیت دستگاه و حریم خصوصی"
        ),
        NativeTopicDefinition(
            id = "t363",
            chapterNumber = 24,
            learningNumber = 367,
            displayLabel = "فصل ۲۴ · موضوع ۳۶۷",
            title = "نگهداری دوره‌ای و طراحی پروژه یکپارچه"
        ),
        NativeTopicDefinition(
            id = "t372",
            chapterNumber = 25,
            learningNumber = 368,
            displayLabel = "فصل ۲۵ · موضوع ۳۶۸",
            title = "پیداکردن و فعال‌سازی امن دوربین IP جدید"
        ),
        NativeTopicDefinition(
            id = "t373",
            chapterNumber = 25,
            learningNumber = 369,
            displayLabel = "فصل ۲۵ · موضوع ۳۶۹",
            title = "Main Stream و Sub Stream — کدام برای چه کاری؟"
        ),
        NativeTopicDefinition(
            id = "t374",
            chapterNumber = 25,
            learningNumber = 370,
            displayLabel = "فصل ۲۵ · موضوع ۳۷۰",
            title = "RTSP — آدرس جریان، تست با VLC و افزودن دوربین"
        ),
        NativeTopicDefinition(
            id = "t375",
            chapterNumber = 25,
            learningNumber = 371,
            displayLabel = "فصل ۲۵ · موضوع ۳۷۱",
            title = "تشخیص حرکت، Line Crossing و کاهش آلارم کاذب"
        ),
        NativeTopicDefinition(
            id = "t376",
            chapterNumber = 26,
            learningNumber = 372,
            displayLabel = "فصل ۲۶ · موضوع ۳۷۲",
            title = "تنظیم نوع سیگنال کانال‌های DVR/XVR در عمل"
        ),
        NativeTopicDefinition(
            id = "t377",
            chapterNumber = 26,
            learningNumber = 373,
            displayLabel = "فصل ۲۶ · موضوع ۳۷۳",
            title = "تعویض نوع سیگنال دوربین چندفرمتی (AHD/TVI/CVI/CVBS)"
        ),
        NativeTopicDefinition(
            id = "t378",
            chapterNumber = 26,
            learningNumber = 374,
            displayLabel = "فصل ۲۶ · موضوع ۳۷۴",
            title = "دسترسی از راه دور به DVR/XVR با موبایل (P2P)"
        ),
        NativeTopicDefinition(
            id = "t379",
            chapterNumber = 26,
            learningNumber = 375,
            displayLabel = "فصل ۲۶ · موضوع ۳۷۵",
            title = "تشخیص حرکت و آلارم در DVR/XVR"
        ),
        NativeTopicDefinition(
            id = "t364",
            chapterNumber = 27,
            learningNumber = null,
            displayLabel = "فصل ۲۷ · تمرین‌های عملی · دستهٔ ۱ (مبانی شبکه تا نظارت تصویری)",
            title = "تمرین‌های مهارتی شبکه، PoE، امنیت و انتخاب تجهیز"
        ),
        NativeTopicDefinition(
            id = "t365",
            chapterNumber = 27,
            learningNumber = null,
            displayLabel = "فصل ۲۷ · تمرین‌های عملی · دستهٔ ۲ (کدک، لنز، طراحی، پهنای باند و پایداری لینک)",
            title = "تمرین‌های مهارتی تصویر، لنز، نور، طراحی پوشش و پهنای باند"
        ),
        NativeTopicDefinition(
            id = "t366",
            chapterNumber = 27,
            learningNumber = null,
            displayLabel = "فصل ۲۷ · تمرین‌های عملی · دستهٔ ۳ (دوربین‌های آنالوگ)",
            title = "تمرین‌های مهارتی دوربین آنالوگ، BNC، کابل، تغذیه، DVR/XVR و عیب‌یابی"
        ),
        NativeTopicDefinition(
            id = "t367",
            chapterNumber = 27,
            learningNumber = null,
            displayLabel = "فصل ۲۷ · تمرین‌های عملی · دستهٔ ۴ (ابزار، کابل‌کشی، PoE و عیب‌یابی)",
            title = "تمرین‌های مهارتی ابزار، کابل‌کشی، سرزدن، تست کابل، PoE و عیب‌یابی میدانی"
        ),
        NativeTopicDefinition(
            id = "t368",
            chapterNumber = 27,
            learningNumber = null,
            displayLabel = "فصل ۲۷ · تمرین‌های عملی · دستهٔ ۵ (Loop/STP، فیبر، ذخیره‌سازی، RAID، UPS و امنیت فیزیکی)",
            title = "تمرین‌های مهارتی فاصله و فیبر، رک، محاسبهٔ Storage و RAID، UPS، NTP و امنیت فیزیکی"
        ),
        NativeTopicDefinition(
            id = "t369",
            chapterNumber = 27,
            learningNumber = null,
            displayLabel = "فصل ۲۷ · تمرین‌های عملی · دستهٔ ۶ (امنیت فیزیکی، برق، امنیت دستگاه، رمزنگاری، ریسک و سیم‌کارت)",
            title = "تمرین‌های مهارتی امنیت فیزیکی، برق و محافظت، امنیت دستگاه و سیستم‌های سیم‌کارتی"
        ),
        NativeTopicDefinition(
            id = "t370",
            chapterNumber = 27,
            learningNumber = null,
            displayLabel = "فصل ۲۷ · تمرین‌های عملی · دستهٔ ۷ (تعمیق موضوع‌های کم‌عمق)",
            title = "تعمیق مهارت‌های عیب‌یابی، BNC/DC، RJ45/Keystone، تستر، PoE و شبکه"
        ),
        NativeTopicDefinition(
            id = "t371",
            chapterNumber = 27,
            learningNumber = null,
            displayLabel = "فصل ۲۷ · تمرین‌های عملی · دستهٔ ۸ (تمرین‌های تصویری SVG)",
            title = "تمرین‌های تصویری: شماتیک، تشخیص و محاسبه روی شکل"
        )
    )

    private val topicsById: Map<String, NativeTopicDefinition> by lazy {
        topics.associateBy { it.id }
    }

    fun topic(id: String): NativeTopicDefinition? = topicsById[id]

    fun topicsInChapter(number: Int): List<NativeTopicDefinition> =
        chapters.firstOrNull { it.number == number }
            ?.topicIds
            ?.mapNotNull(::topic)
            .orEmpty()
}
