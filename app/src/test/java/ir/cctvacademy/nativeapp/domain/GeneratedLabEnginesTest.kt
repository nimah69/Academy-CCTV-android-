package ir.cctvacademy.nativeapp.domain

import org.junit.Assert.*
import org.junit.Test

class GeneratedLabEnginesTest {
    @Test fun allSevenChecklistLabsUseExactSourceItemCounts() {
        assertEquals(7, GeneratedLabEngines.checklists.size)
        assertEquals(17, GeneratedLabEngines.checklists.getValue("#t15 .lab[1]").items.size)
        assertEquals(18, GeneratedLabEngines.checklists.getValue("#t54 .lab[1]").items.size)
        assertEquals(8, GeneratedLabEngines.checklists.getValue("#t214 .lab[1]").items.size)
        assertEquals(15, GeneratedLabEngines.checklists.getValue("#t239 .lab[1]").items.size)
        assertEquals(11, GeneratedLabEngines.checklists.getValue("#t263 .lab[1]").items.size)
        assertEquals(12, GeneratedLabEngines.checklists.getValue("#t294 .lab[1]").items.size)
        assertEquals(30, GeneratedLabEngines.checklists.getValue("#t294 .lab[2]").items.size)
    }

    @Test fun preservesWhichSourceChecklistsShowAnInitialResult() {
        assertFalse(GeneratedLabEngines.checklists.getValue("#t15 .lab[1]").showInitialResult)
        assertFalse(GeneratedLabEngines.checklists.getValue("#t54 .lab[1]").showInitialResult)
        assertFalse(GeneratedLabEngines.checklists.getValue("#t214 .lab[1]").showInitialResult)
        assertFalse(GeneratedLabEngines.checklists.getValue("#t239 .lab[1]").showInitialResult)
        assertTrue(GeneratedLabEngines.checklists.getValue("#t263 .lab[1]").showInitialResult)
        assertTrue(GeneratedLabEngines.checklists.getValue("#t294 .lab[1]").showInitialResult)
        assertTrue(GeneratedLabEngines.checklists.getValue("#t294 .lab[2]").showInitialResult)
    }

    @Test fun t54CompletionMessageMatchesAllEighteenChecklistItems() {
        val result = GeneratedLabEngines.evaluateChecklist("#t54 .lab[1]", (0..17).toSet())!!
        assertEquals(18, result.total)
        assertEquals(18, result.completed)
        assertEquals(LabResultTone.SUCCESS, result.tone)
        assertEquals("✓ امن‌سازی کامل! همه ۱۸ مرحله انجام شد. سیستم شما در برابر اکثر حملات رایج مقاوم است.", result.message)
    }

    @Test fun checklistResultsFollowSourceThresholdsAndCounts() {
        val rack = "#t214 .lab[1]"
        assertEquals(LabResultTone.DANGER, GeneratedLabEngines.evaluateChecklist(rack, emptySet())!!.tone)
        assertEquals(LabResultTone.WARNING, GeneratedLabEngines.evaluateChecklist(rack, (0..4).toSet())!!.tone)
        assertEquals(LabResultTone.SUCCESS, GeneratedLabEngines.evaluateChecklist(rack, (0..7).toSet())!!.tone)

        val hardening = "#t263 .lab[1]"
        val partial = GeneratedLabEngines.evaluateChecklist(hardening, setOf(0, 1, 2))!!
        assertEquals(3, partial.completed)
        assertEquals(11, partial.total)
        assertEquals(27, partial.percent)
        assertEquals(LabResultTone.WARNING, partial.tone)
    }

    @Test fun cardLabsReturnExactSourceFeedback() {
        assertEquals("لایه ۱ — Physical: انتقال بیت روی رسانه فیزیکی.", GeneratedLabEngines.cardAnswer("#t16 .lab[1]", 0)!!.answer)
        assertEquals("UDP: پیام‌های DHCP از UDP پورت‌های ۶۷ و ۶۸ استفاده می‌کنند.", GeneratedLabEngines.cardAnswer("#t23 .lab[1]", 2)!!.answer)
        assertNull(GeneratedLabEngines.cardAnswer("#t16 .lab[1]", 99))
    }

    @Test fun eolLabHasFourDistinctElectricalStates() {
        assertEquals(4, GeneratedLabEngines.eolCases.size)
        assertTrue(GeneratedLabEngines.eolCase("n")!!.explanation.contains("زون عادی"))
        assertTrue(GeneratedLabEngines.eolCase("a")!!.explanation.contains("بی‌نهایت"))
        assertTrue(GeneratedLabEngines.eolCase("c")!!.explanation.contains("دو EOL"))
        assertTrue(GeneratedLabEngines.eolCase("s")!!.explanation.contains("صفر"))
    }

    @Test fun cableTesterMapsEachWireToItsActualReceiverPins() {
        assertEquals((1..8).associateWith { listOf(it) }, GeneratedLabEngines.cableTesterCase("ok")!!.transmitToReceiver)
        assertEquals(emptyList<Int>(), GeneratedLabEngines.cableTesterCase("o4")!!.transmitToReceiver[4])
        assertEquals(listOf(3, 4), GeneratedLabEngines.cableTesterCase("sh")!!.transmitToReceiver[3])
        assertEquals(listOf(2), GeneratedLabEngines.cableTesterCase("rv")!!.transmitToReceiver[1])
        assertEquals(listOf(3), GeneratedLabEngines.cableTesterCase("cx")!!.transmitToReceiver[1])
    }

    @Test fun troubleshootingWizardFollowsBothBranchesAndCanRestart() {
        val first = GeneratedLabEngines.wizardNode("s") as WizardNode.Question
        assertEquals("چراغ پورت سوئیچ برای این دوربین روشن است؟", first.value.prompt)
        val yes = GeneratedLabEngines.wizardAnswer("s", true) as WizardNode.Question
        assertEquals("q2", yes.value.key)
        val no = GeneratedLabEngines.wizardAnswer("s", false) as WizardNode.Terminal
        assertEquals("a1", no.value.key)
        assertTrue(no.value.explanation.startsWith("برق یا کابل:"))
        assertEquals("a6", (GeneratedLabEngines.wizardAnswer("q5", true) as WizardNode.Terminal).value.key)
        assertEquals("a5", (GeneratedLabEngines.wizardAnswer("q5", false) as WizardNode.Terminal).value.key)
    }
}
