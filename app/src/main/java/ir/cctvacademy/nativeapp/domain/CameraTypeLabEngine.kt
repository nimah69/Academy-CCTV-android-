package ir.cctvacademy.nativeapp.domain

object CameraTypeLabEngine {
    fun evaluate(values: List<String>): SourceLabResult {
        require(values.size == 3)
        val correct = values.zip(listOf("face", "wide", "ptz")).count { it.first == it.second }
        return if (correct == 3) SourceLabResult(SourceLabTone.SUCCESS,
            "✓ همه درست\nورودی (چهره) → ۴MP لنز ۴mm · پارکینگ (پوشش) → ۲MP لنز ۲٫۸mm با WDR · محوطه وسیع → PTZ.")
        else SourceLabResult(SourceLabTone.ERROR,
            "$correct از ۳ درست\nورودی → دوربین شناسایی چهره · پارکینگ → پوشش با WDR · محوطه وسیع → PTZ.")
    }
}
