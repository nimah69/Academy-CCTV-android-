package ir.cctvacademy.nativeapp.domain
import org.junit.Assert.*
import org.junit.Test
class LabEnginesTest {
 @Test fun subnet26MatchesHtmlExample() {
  val r=calculateSubnet("192.168.10.77",26)!!
  assertEquals("255.255.255.192",r.mask); assertEquals("192.168.10.64",r.network)
  assertEquals("192.168.10.127",r.broadcast); assertEquals("192.168.10.65",r.firstHost)
  assertEquals("192.168.10.126",r.lastHost); assertEquals("62",r.usableHosts)
 }
 @Test fun subnet31And32SpecialCases() {
  assertEquals("2 (point-to-point, RFC 3021)",calculateSubnet("10.0.0.1",31)!!.usableHosts)
  assertEquals("1 (host route)",calculateSubnet("10.0.0.1",32)!!.usableHosts)
 }
 @Test fun invalidSubnetInputsRejected() {
  assertNull(calculateSubnet("192.168.1.256",24)); assertNull(calculateSubnet("192.168.1.1",33))
 }
 @Test fun pingScenariosMatchHtml() {
  assertEquals("ok",simulatePing("192.168.1.50",PingCondition.OK).kind)
  assertEquals("warning",simulatePing("192.168.1.50",PingCondition.ICMP_BLOCKED).kind)
  assertEquals("error",simulatePing("192.168.1.50",PingCondition.WRONG_VLAN).kind)
  assertEquals("error",simulatePing("bad-ip",PingCondition.OK).kind)
 }
 @Test fun macSwitchLearnsThenForwards() {
  val first=sendMacFrame(MacState(),1,3); assertTrue(first.message.contains("یادگیری")); assertTrue(first.message.contains("Flooding"))
  val second=sendMacFrame(first.state,3,1); assertTrue(second.message.contains("ارسال مستقیم")); assertEquals(2,second.state.learned.size)
 }
 @Test fun allFivePracticeTypesUseExactAnswerRules() {
  val s=PracticeItem("s",1,"single","","",listOf("a","b"),listOf(1),explanation="",commonError="")
  assertTrue(validatePractice(s,selected=setOf(1)))
  val m=PracticeItem("m",1,"multi","","",listOf("a","b","c"),listOf(0,2),explanation="",commonError="")
  assertFalse(validatePractice(m,selected=setOf(0))); assertTrue(validatePractice(m,selected=setOf(0,2)))
  val n=PracticeItem("n",1,"numeric","","",numericAnswer=30.0,explanation="",commonError="")
  assertTrue(validatePractice(n,numericInput="30"))
  val o=PracticeItem("o",1,"order","","",listOf("a","b"),listOf(1,0),explanation="",commonError="")
  assertTrue(validatePractice(o,order=listOf(1,0)))
  val p=PracticeItem("p",1,"spot","","",spotAnswer="D",explanation="",commonError="")
  assertTrue(validatePractice(p,spot="D"))
 }
 @Test fun currentPingChecklistMatchesJsArraySize() { assertEquals(17, pingChecklistItems.size) }
}