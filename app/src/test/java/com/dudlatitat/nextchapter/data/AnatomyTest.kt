package com.dudlatitat.nextchapter.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnatomyTest {
    private val sample = """
        {"好":{"d":"good, excellent, fine; proper, suitable; well","p":"hǎo","i":"⿰女子","t":"ideographic","h":"A woman 女 with a son 子","s":"","f":""},
         "妈":{"d":"mother, mama","p":"mā","i":"⿰女马","t":"pictophonetic","h":"woman","s":"女","f":"马"},
         "女":{"d":"woman, girl; female","p":"nǚ","i":"？","t":"pictographic","h":"A woman turned to the side","s":"","f":""},
         "马":{"d":"horse; surname","p":"mǎ","i":"⿹？一","t":"pictographic","h":"Simplified form of 馬, a horse galloping to the left","s":"","f":""},
         "子":{"d":"son, child; seed, egg; fruit","p":"zǐ, zi","i":"？","t":"pictographic","h":"A child in a wrapping cloth","s":"","f":""},
         "人":{"d":"man; people; mankind; someone else","p":"rén","i":"？","t":"pictographic","h":"","s":"","f":""}}
    """.trimIndent()
    private val all = Anatomy.parse(sample)

    @Test fun parsesEveryEntry() {
        assertEquals(6, all.size)
        val hao = all.getValue("好")
        assertEquals("hǎo", hao.pinyin)
        assertEquals("⿰女子", hao.ids)
        assertEquals("ideographic", hao.type)
    }

    @Test fun partsDropOperatorsAndUnknowns() {
        assertEquals(listOf("女", "子"), Anatomy.parts(all.getValue("好")))
        assertEquals(listOf("一"), Anatomy.parts(all.getValue("马")))
        assertTrue(Anatomy.parts(all.getValue("女")).isEmpty())
    }

    @Test fun rolesComeFromEtymology() {
        val ma = all.getValue("妈")
        assertEquals("meaning", Anatomy.role(ma, "女"))
        assertEquals("sound", Anatomy.role(ma, "马"))
        assertNull(Anatomy.role(all.getValue("好"), "女"))
        assertNull(Anatomy.role(all.getValue("好"), ""))
    }

    @Test fun shortMeaningIsFirstSense() {
        assertEquals("good", Anatomy.meaningShort(all.getValue("好")))
        assertEquals("mother", Anatomy.meaningShort(all.getValue("妈")))
        assertEquals("to believe", Anatomy.meaningShort(Anatomy.Entry("想", "to believe, to wish for", "", "", "", "", "", "")))
        assertEquals("one two three", Anatomy.meaningShort(Anatomy.Entry("x", "one two three four; five", "", "", "", "", "", "")))
    }

    @Test fun stories() {
        assertEquals("女 (woman) hints at the meaning; 马 (mǎ) gives the sound", Anatomy.story(all.getValue("妈"), all))
        assertEquals("女 woman + 子 son — A woman 女 with a son 子", Anatomy.story(all.getValue("好"), all))
        assertEquals("A picture of a woman turned to the side", Anatomy.story(all.getValue("女"), all))
        assertEquals("A picture of man", Anatomy.story(all.getValue("人"), all))
        assertEquals("A picture: Simplified form of 馬, a horse galloping to the left", Anatomy.story(all.getValue("马"), all))
        assertNull(Anatomy.story(Anatomy.Entry("x", "", "", "", "", "", "", ""), all))
    }

    @Test fun pictophoneticWithoutLookupStillHonest() {
        assertEquals("女 (woman) hints at the meaning; 马 gives the sound", Anatomy.story(all.getValue("妈"), emptyMap()))
    }

    @Test fun malformedInputGivesEmptyMap() {
        assertTrue(Anatomy.parse("").isEmpty())
        assertTrue(Anatomy.parse("not json").isEmpty())
        assertTrue(Anatomy.parse("[1,2]").isEmpty())
        assertEquals(1, Anatomy.parse("""{"好":{"d":"good"},"坏":5}""").size)
    }
}
