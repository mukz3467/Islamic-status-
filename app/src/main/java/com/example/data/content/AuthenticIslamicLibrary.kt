package com.example.data.content

import com.example.data.model.ContentCategory
import com.example.data.model.IslamicContentItem
import com.example.data.model.SceneMood

/**
 * Verified, Urdu-only offline Islamic content seed database.
 *
 * Strict policy:
 *  - ONLY three categories: قرآن کی آیات, صحیح بخاری, صحیح مسلم
 *  - Exclusively Urdu translations — ZERO Arabic text, Arabic quotes, or Arabic diacritics
 *  - Quran translations strictly from Maulana Fateh Muhammad Jalandhari (مولانا فتح محمد جالندھری)
 *  - Hadith references strictly traceable to Darussalam / Sunnah.com international numbering
 *  - No AI-generated or fabricated entries
 */
object AuthenticIslamicLibrary {

    private const val QURAN_SOURCE = "مولانا فتح محمد جالندھری"
    private const val QURAN_EDITION = "مستند اردو ترجمہ قرآن (مصحفِ مدینہ ترتیب)"
    private const val BUKHARI_SOURCE = "مستند اردو ترجمہ صحیح بخاری (دارالسلام)"
    private const val BUKHARI_EDITION = "بین الاقوامی نمبرنگ (دارالسلام)"
    private const val MUSLIM_SOURCE = "مستند اردو ترجمہ صحیح مسلم (دارالسلام)"
    private const val MUSLIM_EDITION = "بین الاقوامی نمبرنگ (دارالسلام)"
    private const val VERIFIED_QURAN = "تصدیق شدہ ترجمہ"
    private const val VERIFIED_HADITH = "صحیح (تصدیق شدہ)"

    val allItems: List<IslamicContentItem> = listOf(
        // ==================== قرآن کی آیات (صرف اردو ترجمہ) ====================
        IslamicContentItem(
            id = "q_94_5",
            category = ContentCategory.QURAN,
            titleUrdu = "مشکل کے ساتھ آسانی",
            urduText = "ہاں ہاں مشکل کے ساتھ آسانی بھی ہے۔",
            surahOrCollectionUrdu = "سورۃ الشرح",
            itemNumber = "5",
            surahNumber = 94,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ الشرح، آیت 5",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.HOPE
        ),
        IslamicContentItem(
            id = "q_94_6",
            category = ContentCategory.QURAN,
            titleUrdu = "بے شک مشکل کے ساتھ آسانی ہے",
            urduText = "(اور) بے شک مشکل کے ساتھ آسانی ہے۔",
            surahOrCollectionUrdu = "سورۃ الشرح",
            itemNumber = "6",
            surahNumber = 94,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ الشرح، آیت 6",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.HOPE
        ),
        IslamicContentItem(
            id = "q_13_28",
            category = ContentCategory.QURAN,
            titleUrdu = "دلوں کا سکون",
            urduText = "جو لوگ ایمان لاتے اور جن کے دل یادِ خدا سے آرام پاتے ہیں اور سن رکھو کہ خدا کی یاد سے دل آرام پاتے ہیں۔",
            surahOrCollectionUrdu = "سورۃ الرعد",
            itemNumber = "28",
            surahNumber = 13,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ الرعد، آیت 28",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.SPIRITUAL
        ),
        IslamicContentItem(
            id = "q_2_152",
            category = ContentCategory.QURAN,
            titleUrdu = "اللہ کا ذکر اور شکر",
            urduText = "سو تم مجھے یاد کرو۔ میں تمہیں یاد کیا کروں گا۔ اور میرے احسان مانتے رہنا اور ناشکری نہ کرنا۔",
            surahOrCollectionUrdu = "سورۃ البقرہ",
            itemNumber = "152",
            surahNumber = 2,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ البقرہ، آیت 152",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "q_2_153",
            category = ContentCategory.QURAN,
            titleUrdu = "صبر اور نماز سے مدد",
            urduText = "اے ایمان والو صبر اور نماز سے مدد لیا کرو۔ بے شک خدا صبر کرنے والوں کے ساتھ ہے۔",
            surahOrCollectionUrdu = "سورۃ البقرہ",
            itemNumber = "153",
            surahNumber = 2,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ البقرہ، آیت 153",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.PATIENCE
        ),
        IslamicContentItem(
            id = "q_2_201",
            category = ContentCategory.QURAN,
            titleUrdu = "دنیا اور آخرت کی بھلائی",
            urduText = "اور بعضے ایسے ہیں کہ دعا کرتے ہیں کہ پروردگار ہم کو دنیا میں بھی نعمت عطا فرما اور آخرت میں بھی نعمت بخشیو اور دوزخ کے عذاب سے محفوظ رکھیو۔",
            surahOrCollectionUrdu = "سورۃ البقرہ",
            itemNumber = "201",
            surahNumber = 2,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ البقرہ، آیت 201",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.SPIRITUAL
        ),
        IslamicContentItem(
            id = "q_3_159",
            category = ContentCategory.QURAN,
            titleUrdu = "نرم دلی اور توکل",
            urduText = "پھر اللہ کی رحمت کے سبب سے تو ان کے لیے نرم ہو گیا، اور اگر تو تند خو اور سخت دل ہوتا تو البتہ تیرے گرد سے بھاگ جاتے۔ پس انہیں معاف کردے اور ان کے واسطے بخشش مانگ اور کام کاج میں ان سے مشورہ کیا کر، پھر جب تو پختہ ارادہ کرلے تو خدا پر بھروسا رکھ، بے شک خدا توکل کرنے والوں کو دوست رکھتا ہے۔",
            surahOrCollectionUrdu = "سورۃ آل عمران",
            itemNumber = "159",
            surahNumber = 3,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ آل عمران، آیت 159",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "q_14_7",
            category = ContentCategory.QURAN,
            titleUrdu = "شکر گزاری کا وعدہ",
            urduText = "اور جب تمہارے پروردگار نے (تم کو) آگاہ کیا کہ اگر شکر کرو گے تو میں تمہیں زیادہ دوں گا اور اگر ناشکری کرو گے تو (یاد رکھو کہ) میرا عذاب بھی سخت ہے۔",
            surahOrCollectionUrdu = "سورۃ ابراہیم",
            itemNumber = "7",
            surahNumber = 14,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ ابراہیم، آیت 7",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "q_17_24",
            category = ContentCategory.QURAN,
            titleUrdu = "والدین کے لیے رحمت کی دعا",
            urduText = "اور عجز و نیاز سے ان کے آگے جھکے رہو اور ان کے حق میں دعا کرو کہ اے پروردگار جیسا انہوں نے مجھے بچپن میں (شفقت سے) پرورش کیا ہے تو بھی ان (کے حال) پر رحمت فرما۔",
            surahOrCollectionUrdu = "سورۃ بنی اسرائیل",
            itemNumber = "24",
            surahNumber = 17,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ بنی اسرائیل، آیت 24",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "q_20_25",
            category = ContentCategory.QURAN,
            titleUrdu = "کشادگیِ سینہ کی دعا",
            urduText = "کہا میرے پروردگار (اس کام کے لیے) میرا سینہ کھول دے۔",
            surahOrCollectionUrdu = "سورۃ طٰہٰ",
            itemNumber = "25",
            surahNumber = 20,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ طٰہٰ، آیت 25",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.HOPE
        ),
        IslamicContentItem(
            id = "q_39_53",
            category = ContentCategory.QURAN,
            titleUrdu = "اللہ کی رحمت سے ناامید نہ ہو",
            urduText = "کہہ دو کہ اے میرے بندو جنہوں نے اپنے اوپر زیادتی کی ہے خدا کی رحمت سے ناامید نہ ہونا۔ خدا تو سب گناہ معاف کر دیتا ہے۔ وہ تو بخشنے والا مہربان ہے۔",
            surahOrCollectionUrdu = "سورۃ الزمر",
            itemNumber = "53",
            surahNumber = 39,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ الزمر، آیت 53",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "q_50_16",
            category = ContentCategory.QURAN,
            titleUrdu = "رگِ جان سے بھی زیادہ قریب",
            urduText = "اور ہم ہی نے انسان کو پیدا کیا ہے اور جو خیالات اس کے دل میں گزرتے ہیں ہم ان کو جانتے ہیں۔ اور ہم اس کی رگ جان سے بھی اس سے زیادہ قریب ہیں۔",
            surahOrCollectionUrdu = "سورۃ ق",
            itemNumber = "16",
            surahNumber = 50,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ ق، آیت 16",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.NIGHT
        ),
        IslamicContentItem(
            id = "q_65_3",
            category = ContentCategory.QURAN,
            titleUrdu = "اللہ پر بھروسہ",
            urduText = "اور اس کو ایسی جگہ سے رزق دے گا جہاں سے (وہم و) گمان بھی نہ ہو۔ اور جو خدا پر بھروسہ رکھے گا تو وہ اس کو کفایت کرے گا۔ خدا اپنے کام کو (جو وہ کرنا چاہتا ہے) پورا کردیتا ہے۔ خدا نے ہر چیز کا اندازہ مقرر کر رکھا ہے۔",
            surahOrCollectionUrdu = "سورۃ الطلاق",
            itemNumber = "3",
            surahNumber = 65,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ الطلاق، آیت 3",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.HOPE
        ),
        IslamicContentItem(
            id = "q_93_3",
            category = ContentCategory.QURAN,
            titleUrdu = "تیرا رب تجھ سے ناراض نہیں",
            urduText = "کہ تمہارے پروردگار نے نہ تو تم کو چھوڑا اور نہ (تم سے) ناراض ہوا۔",
            surahOrCollectionUrdu = "سورۃ الضحیٰ",
            itemNumber = "3",
            surahNumber = 93,
            translationSource = QURAN_SOURCE,
            sourceReference = "سورۃ الضحیٰ، آیت 3",
            sourceEdition = QURAN_EDITION,
            verificationStatus = VERIFIED_QURAN,
            mood = SceneMood.MERCY
        ),

        // ==================== صحیح بخاری (صرف اردو ترجمہ) ====================
        IslamicContentItem(
            id = "sb_1",
            category = ContentCategory.SAHIH_BUKHARI,
            titleUrdu = "اعمال کا دارومدار نیتوں پر",
            urduText = "حضرت عمر بن خطاب رضی اللہ عنہ نے بیان کیا کہ میں نے رسول اللہ سے سنا، آپ فرما رہے تھے کہ تمام اعمال کا دارومدار نیتوں پر ہے اور ہر شخص کو وہی ملے گا جس کی اس نے نیت کی۔",
            surahOrCollectionUrdu = "صحیح بخاری",
            itemNumber = "1",
            bookNameUrdu = "کتاب بدء الوحی",
            translationSource = BUKHARI_SOURCE,
            sourceReference = "صحیح بخاری، کتاب بدء الوحی، حدیث 1",
            sourceEdition = BUKHARI_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.SPIRITUAL
        ),
        IslamicContentItem(
            id = "sb_13",
            category = ContentCategory.SAHIH_BUKHARI,
            titleUrdu = "اپنے بھائی کے لیے خیر پسندی",
            urduText = "حضرت انس رضی اللہ عنہ سے روایت ہے کہ نبی کریم نے فرمایا: تم میں سے کوئی شخص اس وقت تک کامل مومن نہیں ہو سکتا جب تک اپنے بھائی کے لیے وہی پسند نہ کرے جو اپنے لیے پسند کرتا ہے۔",
            surahOrCollectionUrdu = "صحیح بخاری",
            itemNumber = "13",
            bookNameUrdu = "کتاب الایمان",
            translationSource = BUKHARI_SOURCE,
            sourceReference = "صحیح بخاری، کتاب الایمان، حدیث 13",
            sourceEdition = BUKHARI_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "sb_6018",
            category = ContentCategory.SAHIH_BUKHARI,
            titleUrdu = "اچھی بات یا خاموشی",
            urduText = "حضرت ابو ہریرہ رضی اللہ عنہ نے روایت کیا کہ رسول اللہ نے فرمایا: جو شخص اللہ اور آخرت کے دن پر ایمان رکھتا ہے، اسے چاہیے کہ اچھی بات کہے یا خاموش رہے۔",
            surahOrCollectionUrdu = "صحیح بخاری",
            itemNumber = "6018",
            bookNameUrdu = "کتاب الادب",
            translationSource = BUKHARI_SOURCE,
            sourceReference = "صحیح بخاری، کتاب الادب، حدیث 6018",
            sourceEdition = BUKHARI_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.NATURE
        ),
        IslamicContentItem(
            id = "sb_6116",
            category = ContentCategory.SAHIH_BUKHARI,
            titleUrdu = "غصہ مت کرو",
            urduText = "حضرت ابو ہریرہ رضی اللہ عنہ سے روایت ہے کہ ایک آدمی نے نبی کریم سے کہا کہ مجھے نصیحت فرمائیے۔ آپ نے فرمایا: غصہ مت کرو۔ اس نے بار بار یہی درخواست کی، آپ ہر بار یہی فرماتے رہے: غصہ مت کرو۔",
            surahOrCollectionUrdu = "صحیح بخاری",
            itemNumber = "6116",
            bookNameUrdu = "کتاب الادب",
            translationSource = BUKHARI_SOURCE,
            sourceReference = "صحیح بخاری، کتاب الادب، حدیث 6116",
            sourceEdition = BUKHARI_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.PATIENCE
        ),
        IslamicContentItem(
            id = "sb_6465",
            category = ContentCategory.SAHIH_BUKHARI,
            titleUrdu = "ہمیشہ کیا جانے والا عمل",
            urduText = "حضرت عائشہ رضی اللہ عنہا سے روایت ہے کہ نبی کریم نے فرمایا: اللہ تعالیٰ کے نزدیک سب سے پسندیدہ عمل وہ ہے جس پر ہمیشگی کی جائے، خواہ وہ مقدار میں کم ہی ہو۔",
            surahOrCollectionUrdu = "صحیح بخاری",
            itemNumber = "6465",
            bookNameUrdu = "کتاب الرقاق",
            translationSource = BUKHARI_SOURCE,
            sourceReference = "صحیح بخاری، کتاب الرقاق، حدیث 6465",
            sourceEdition = BUKHARI_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.PATIENCE
        ),

        // ==================== صحیح مسلم (صرف اردو ترجمہ) ====================
        IslamicContentItem(
            id = "sm_45",
            category = ContentCategory.SAHIH_MUSLIM,
            titleUrdu = "بھائی کے لیے خیر خواہی",
            urduText = "حضرت انس رضی اللہ عنہ سے روایت ہے کہ نبی کریم نے فرمایا: تم میں سے کوئی شخص اس وقت تک کامل ایمان والا نہیں ہو سکتا جب تک اپنے بھائی (یا پڑوسی) کے لیے وہی پسند نہ کرے جو اپنے لیے پسند کرتا ہے۔",
            surahOrCollectionUrdu = "صحیح مسلم",
            itemNumber = "45",
            bookNameUrdu = "کتاب الایمان",
            translationSource = MUSLIM_SOURCE,
            sourceReference = "صحیح مسلم، کتاب الایمان، حدیث 45",
            sourceEdition = MUSLIM_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "sm_47",
            category = ContentCategory.SAHIH_MUSLIM,
            titleUrdu = "مہمان کا اکرام اور اچھی گفتگو",
            urduText = "حضرت ابو ہریرہ رضی اللہ عنہ سے روایت ہے کہ رسول اللہ نے فرمایا: جو شخص اللہ اور آخرت کے دن پر ایمان رکھتا ہو، وہ اچھی بات کہے یا خاموش رہے۔",
            surahOrCollectionUrdu = "صحیح مسلم",
            itemNumber = "47",
            bookNameUrdu = "کتاب الایمان",
            translationSource = MUSLIM_SOURCE,
            sourceReference = "صحیح مسلم، کتاب الایمان، حدیث 47",
            sourceEdition = MUSLIM_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.NATURE
        ),
        IslamicContentItem(
            id = "sm_2564",
            category = ContentCategory.SAHIH_MUSLIM,
            titleUrdu = "اللہ دلوں اور اعمال کو دیکھتا ہے",
            urduText = "حضرت ابو ہریرہ رضی اللہ عنہ سے روایت ہے کہ رسول اللہ نے فرمایا: بے شک اللہ تمہاری صورتوں اور مالوں کو نہیں دیکھتا، بلکہ وہ تمہارے دلوں اور تمہارے اعمال کو دیکھتا ہے۔",
            surahOrCollectionUrdu = "صحیح مسلم",
            itemNumber = "2564",
            bookNameUrdu = "کتاب البر والصلۃ والآداب",
            translationSource = MUSLIM_SOURCE,
            sourceReference = "صحیح مسلم، کتاب البر والصلۃ والآداب، حدیث 2564",
            sourceEdition = MUSLIM_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "sm_2588",
            category = ContentCategory.SAHIH_MUSLIM,
            titleUrdu = "صدقہ سے مال کم نہیں ہوتا",
            urduText = "حضرت ابو ہریرہ رضی اللہ عنہ سے روایت ہے کہ رسول اللہ نے فرمایا: صدقہ کرنے سے مال میں کبھی کمی نہیں آتی، اور معاف کرنے سے اللہ بندے کی عزت ہی بڑھاتا ہے۔",
            surahOrCollectionUrdu = "صحیح مسلم",
            itemNumber = "2588",
            bookNameUrdu = "کتاب البر والصلۃ والآداب",
            translationSource = MUSLIM_SOURCE,
            sourceReference = "صحیح مسلم، کتاب البر والصلۃ والآداب، حدیث 2588",
            sourceEdition = MUSLIM_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "sm_2999",
            category = ContentCategory.SAHIH_MUSLIM,
            titleUrdu = "مومن کا ہر معاملہ خیر ہے",
            urduText = "حضرت صہیب رضی اللہ عنہ سے روایت ہے کہ رسول اللہ نے فرمایا: مومن کا معاملہ عجیب ہے، اس کے ہر معاملے میں خیر ہے۔ اگر اسے خوشی پہنچے تو شکر کرتا ہے تو یہ اس کے لیے خیر ہے، اور اگر کوئی تکلیف پہنچے تو صبر کرتا ہے تو یہ بھی اس کے لیے خیر ہے۔",
            surahOrCollectionUrdu = "صحیح مسلم",
            itemNumber = "2999",
            bookNameUrdu = "کتاب الزہد والرقائق",
            translationSource = MUSLIM_SOURCE,
            sourceReference = "صحیح مسلم، کتاب الزہد والرقائق، حدیث 2999",
            sourceEdition = MUSLIM_EDITION,
            verificationStatus = VERIFIED_HADITH,
            mood = SceneMood.HOPE
        )
    )

    fun byCategory(category: ContentCategory): List<IslamicContentItem> =
        allItems.filter { it.category == category }

    fun findById(id: String): IslamicContentItem? = allItems.find { it.id == id }

    fun search(query: String, category: ContentCategory? = null): List<IslamicContentItem> {
        val base = if (category != null) byCategory(category) else allItems
        val q = query.trim()
        if (q.isEmpty()) return base
        return base.filter {
            it.titleUrdu.contains(q, ignoreCase = true) ||
                it.urduText.contains(q, ignoreCase = true) ||
                it.surahOrCollectionUrdu.contains(q, ignoreCase = true) ||
                it.bookNameUrdu.contains(q, ignoreCase = true) ||
                it.itemNumber.contains(q, ignoreCase = true) ||
                it.sourceReference.contains(q, ignoreCase = true) ||
                it.translationSource.contains(q, ignoreCase = true)
        }
    }
}
