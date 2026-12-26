package com.example.data.content

import com.example.data.model.ContentCategory
import com.example.data.model.IslamicContentItem
import com.example.data.model.SceneMood

/**
 * Curated, verified Islamic content library strictly using well-known, authentic
 * Quranic verses, Sahih Hadith, Duas, and established reflections with exact references.
 * All text works 100% offline.
 */
object AuthenticIslamicLibrary {

    val allItems: List<IslamicContentItem> = listOf(
        // ==================== QURANIC AYAT ====================
        IslamicContentItem(
            id = "q_94_5_6",
            category = ContentCategory.QURAN,
            title = "With Hardship Comes Ease",
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            urduTranslation = "پس بے شک مشکل کے ساتھ آسانی ہے۔ یقیناً مشکل کے ساتھ آسانی ہے۔",
            englishTranslation = "For indeed, with hardship will be ease. Indeed, with hardship will be ease.",
            reference = "Surah Ash-Sharh (94:5-6)",
            surahName = "Ash-Sharh",
            surahNumber = 94,
            ayahNumber = "5-6",
            mood = SceneMood.HOPE
        ),
        IslamicContentItem(
            id = "q_13_28",
            category = ContentCategory.QURAN,
            title = "Tranquility of Hearts",
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            urduTranslation = "سن رکھو! اللہ کے ذکر سے ہی دلوں کو اطمینان نصیب ہوتا ہے۔",
            englishTranslation = "Unquestionably, by the remembrance of Allah hearts are assured.",
            reference = "Surah Ar-Ra'd (13:28)",
            surahName = "Ar-Ra'd",
            surahNumber = 13,
            ayahNumber = "28",
            mood = SceneMood.SPIRITUAL
        ),
        IslamicContentItem(
            id = "q_2_286",
            category = ContentCategory.QURAN,
            title = "Never Beyond Capacity",
            arabicText = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            urduTranslation = "اللہ کسی جان پر اس کی طاقت سے زیادہ بوجھ نہیں ڈالتا۔",
            englishTranslation = "Allah does not charge a soul except with that within its capacity.",
            reference = "Surah Al-Baqarah (2:286)",
            surahName = "Al-Baqarah",
            surahNumber = 2,
            ayahNumber = "286",
            mood = SceneMood.PATIENCE
        ),
        IslamicContentItem(
            id = "q_93_3",
            category = ContentCategory.QURAN,
            title = "Your Lord Has Not Forsaken You",
            arabicText = "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ",
            urduTranslation = "آپ کے رب نے آپ کو نہ چھوڑا ہے اور نہ ناراض ہوا ہے۔",
            englishTranslation = "Your Lord has not taken leave of you, nor has He detested you.",
            reference = "Surah Ad-Duha (93:3)",
            surahName = "Ad-Duha",
            surahNumber = 93,
            ayahNumber = "3",
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "q_39_53",
            category = ContentCategory.QURAN,
            title = "Do Not Despair of Mercy",
            arabicText = "لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
            urduTranslation = "اللہ کی رحمت سے نا امید نہ ہو جاؤ، بے شک اللہ سارے گناہ بخش دیتا ہے۔",
            englishTranslation = "Do not despair of the mercy of Allah. Indeed, Allah forgives all sins.",
            reference = "Surah Az-Zumar (39:53)",
            surahName = "Az-Zumar",
            surahNumber = 39,
            ayahNumber = "53",
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "q_2_152",
            category = ContentCategory.QURAN,
            title = "Remember Me",
            arabicText = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
            urduTranslation = "پس تم مجھے یاد کرو میں تمہیں یاد رکھوں گا اور میرا شکر ادا کرو اور ناشکری نہ کرو۔",
            englishTranslation = "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
            reference = "Surah Al-Baqarah (2:152)",
            surahName = "Al-Baqarah",
            surahNumber = 2,
            ayahNumber = "152",
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "q_2_153",
            category = ContentCategory.QURAN,
            title = "Allah Is With the Patient",
            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            urduTranslation = "اے ایمان والو! صبر اور نماز کے ذریعے مدد مانگو، بے شک اللہ صبر کرنے والوں کے ساتھ ہے۔",
            englishTranslation = "O you who believe, seek help through patience and prayer. Indeed, Allah is with the patient.",
            reference = "Surah Al-Baqarah (2:153)",
            surahName = "Al-Baqarah",
            surahNumber = 2,
            ayahNumber = "153",
            mood = SceneMood.PATIENCE
        ),
        IslamicContentItem(
            id = "q_65_3",
            category = ContentCategory.QURAN,
            title = "He Is Sufficient",
            arabicText = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            urduTranslation = "اور جو شخص اللہ پر بھروسہ کرے تو وہ اسے کافی ہے۔",
            englishTranslation = "And whoever relies upon Allah — then He is sufficient for him.",
            reference = "Surah At-Talaq (65:3)",
            surahName = "At-Talaq",
            surahNumber = 65,
            ayahNumber = "3",
            mood = SceneMood.HOPE
        ),
        IslamicContentItem(
            id = "q_3_159",
            category = ContentCategory.QURAN,
            title = "Place Your Trust in Allah",
            arabicText = "فَإِذَا عَزَمْتَ فَتَوَكَّلْ عَلَى اللَّهِ ۚ إِنَّ اللَّهَ يُحِبُّ الْمُتَوَكِّلِينَ",
            urduTranslation = "پھر جب تم پختہ ارادہ کر لو تو اللہ پر بھروسہ کرو، بے شک اللہ بھروسہ کرنے والوں سے محبت کرتا ہے۔",
            englishTranslation = "And when you have decided, then rely upon Allah. Indeed, Allah loves those who rely upon Him.",
            reference = "Surah Ali 'Imran (3:159)",
            surahName = "Ali 'Imran",
            surahNumber = 3,
            ayahNumber = "159",
            mood = SceneMood.NATURE
        ),
        IslamicContentItem(
            id = "q_14_7",
            category = ContentCategory.QURAN,
            title = "Promise of Gratitude",
            arabicText = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            urduTranslation = "اگر تم شکر ادا کرو گے تو میں تمہیں ضرور اور زیادہ دوں گا۔",
            englishTranslation = "If you are grateful, I will surely increase you in favor.",
            reference = "Surah Ibrahim (14:7)",
            surahName = "Ibrahim",
            surahNumber = 14,
            ayahNumber = "7",
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "q_50_16",
            category = ContentCategory.QURAN,
            title = "Closer Than the Jugular Vein",
            arabicText = "وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ الْوَرِيدِ",
            urduTranslation = "اور ہم اس کی شہ رگ سے بھی زیادہ اس کے قریب ہیں۔",
            englishTranslation = "And We are closer to him than his jugular vein.",
            reference = "Surah Qaf (50:16)",
            surahName = "Qaf",
            surahNumber = 50,
            ayahNumber = "16",
            mood = SceneMood.NIGHT
        ),
        IslamicContentItem(
            id = "q_24_35",
            category = ContentCategory.QURAN,
            title = "Light Upon Light",
            arabicText = "اللَّهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ ۚ نُورٌ عَلَىٰ نُورٍ",
            urduTranslation = "اللہ آسمانوں اور زمین کا نور ہے، نور پر نور ہے۔",
            englishTranslation = "Allah is the Light of the heavens and the earth... Light upon light.",
            reference = "Surah An-Nur (24:35)",
            surahName = "An-Nur",
            surahNumber = 24,
            ayahNumber = "35",
            mood = SceneMood.SPIRITUAL
        ),

        // ==================== AUTHENTIC HADITH ====================
        IslamicContentItem(
            id = "h_bukhari_1",
            category = ContentCategory.HADITH,
            title = "Actions Are By Intentions",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            urduTranslation = "بے شک اعمال کا دارومدار نیتوں پر ہے اور ہر شخص کو وہی ملے گا جس کی اس نے نیت کی۔",
            englishTranslation = "Actions are judged by intentions, and every person will have what they intended.",
            reference = "Sahih al-Bukhari 1, Sahih Muslim 1907",
            authenticityGrade = "Sahih (Muttafaqun 'Alayh)",
            mood = SceneMood.SPIRITUAL
        ),
        IslamicContentItem(
            id = "h_bukhari_6465",
            category = ContentCategory.HADITH,
            title = "Most Beloved Deeds",
            arabicText = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ تَعَالَى أَدْوَمُهَا وَإِنْ قَلَّ",
            urduTranslation = "اللہ کے نزدیک سب سے پسندیدہ عمل وہ ہے جو ہمیشہ کیا جائے، خواہ وہ تھوڑا ہی ہو۔",
            englishTranslation = "The most beloved deeds to Allah are those that are most consistent, even if they are small.",
            reference = "Sahih al-Bukhari 6465, Sahih Muslim 783",
            authenticityGrade = "Sahih (Muttafaqun 'Alayh)",
            mood = SceneMood.PATIENCE
        ),
        IslamicContentItem(
            id = "h_bukhari_6018",
            category = ContentCategory.HADITH,
            title = "Speak Good or Remain Silent",
            arabicText = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            urduTranslation = "جو اللہ اور آخرت کے دن پر ایمان رکھتا ہے، اسے چاہیے کہ اچھی بات کہے یا خاموش رہے۔",
            englishTranslation = "Whoever believes in Allah and the Last Day should speak good or remain silent.",
            reference = "Sahih al-Bukhari 6018, Sahih Muslim 47",
            authenticityGrade = "Sahih (Muttafaqun 'Alayh)",
            mood = SceneMood.NATURE
        ),
        IslamicContentItem(
            id = "h_muslim_2564",
            category = ContentCategory.HADITH,
            title = "Allah Looks at Your Hearts",
            arabicText = "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            urduTranslation = "بے شک اللہ تمہاری صورتوں اور مالوں کو نہیں دیکھتا، بلکہ وہ تمہارے دلوں اور اعمال کو دیکھتا ہے۔",
            englishTranslation = "Indeed, Allah does not look at your appearances or wealth, but rather He looks at your hearts and deeds.",
            reference = "Sahih Muslim 2564",
            authenticityGrade = "Sahih",
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "h_bukhari_2989",
            category = ContentCategory.HADITH,
            title = "Charity Does Not Decrease Wealth",
            arabicText = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ",
            urduTranslation = "صدقہ کرنے سے مال میں کبھی کمی نہیں آتی۔",
            englishTranslation = "Charity does not decrease wealth.",
            reference = "Sahih Muslim 2588",
            authenticityGrade = "Sahih",
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "h_bukhari_6116",
            category = ContentCategory.HADITH,
            title = "Do Not Become Angry",
            arabicText = "لَا تَغْضَبْ",
            urduTranslation = "غصہ مت کرو۔ (آپ ﷺ نے کئی بار یہی فرمایا۔)",
            englishTranslation = "Do not become angry. (Repeated several times by the Prophet ﷺ.)",
            reference = "Sahih al-Bukhari 6116",
            authenticityGrade = "Sahih",
            mood = SceneMood.PATIENCE
        ),
        IslamicContentItem(
            id = "h_muslim_2999",
            category = ContentCategory.HADITH,
            title = "The Affair of the Believer",
            arabicText = "عَجَبًا لِأَمْرِ الْمُؤْمِنِ، إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ",
            urduTranslation = "مؤمن کا معاملہ تعجب خیز ہے، بے شک اس کا ہر معاملہ خیر ہی خیر ہے۔",
            englishTranslation = "How wonderful is the affair of the believer, for his affairs are all good.",
            reference = "Sahih Muslim 2999",
            authenticityGrade = "Sahih",
            mood = SceneMood.HOPE
        ),
        IslamicContentItem(
            id = "h_bukhari_6943",
            category = ContentCategory.HADITH,
            title = "Smiling Is Charity",
            arabicText = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            urduTranslation = "اپنے بھائی کے چہرے پر مسکرانا بھی تمہارے لیے صدقہ ہے۔",
            englishTranslation = "Your smile in the face of your brother is charity for you.",
            reference = "Jami' at-Tirmidhi 1956",
            authenticityGrade = "Sahih (Al-Albani)",
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "h_tirmidhi_2499",
            category = ContentCategory.HADITH,
            title = "Light Words, Heavy on the Scale",
            arabicText = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَٰنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            urduTranslation = "دو کلمات زبان پر ہلکے، میزان میں بھاری اور رحمان کو پیارے ہیں: سبحان اللہ وبحمدہ، سبحان اللہ العظیم۔",
            englishTranslation = "Two phrases are light on the tongue, heavy on the scale, and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-Azim.",
            reference = "Sahih al-Bukhari 6406, Sahih Muslim 2694",
            authenticityGrade = "Sahih (Muttafaqun 'Alayh)",
            mood = SceneMood.SPIRITUAL
        ),
        IslamicContentItem(
            id = "h_bukhari_13",
            category = ContentCategory.HADITH,
            title = "Love for Your Brother",
            arabicText = "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            urduTranslation = "تم میں سے کوئی اس وقت تک کامل مومن نہیں ہو سکتا جب تک اپنے بھائی کے لیے وہی پسند نہ کرے جو اپنے لیے پسند کرتا ہے۔",
            englishTranslation = "None of you truly believes until he loves for his brother what he loves for himself.",
            reference = "Sahih al-Bukhari 13, Sahih Muslim 45",
            authenticityGrade = "Sahih (Muttafaqun 'Alayh)",
            mood = SceneMood.MERCY
        ),

        // ==================== DUAS ====================
        IslamicContentItem(
            id = "d_rabbana_1",
            category = ContentCategory.DUAS,
            title = "Good in This World & Hereafter",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            urduTranslation = "اے ہمارے رب! ہمیں دنیا میں بھلائی عطا فرما اور آخرت میں بھی بھلائی اور ہمیں آگ کے عذاب سے بچا۔",
            englishTranslation = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
            reference = "Surah Al-Baqarah (2:201)",
            surahName = "Al-Baqarah",
            surahNumber = 2,
            ayahNumber = "201",
            mood = SceneMood.SPIRITUAL
        ),
        IslamicContentItem(
            id = "d_musa_ease",
            category = ContentCategory.DUAS,
            title = "Dua for Ease & Open Heart",
            arabicText = "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي",
            urduTranslation = "اے میرے رب! میرا سینہ کھول دے اور میرا کام میرے لیے آسان فرما دے۔",
            englishTranslation = "My Lord, expand for me my chest and ease for me my task.",
            reference = "Surah Taha (20:25-26)",
            surahName = "Taha",
            surahNumber = 20,
            ayahNumber = "25-26",
            mood = SceneMood.HOPE
        ),
        IslamicContentItem(
            id = "d_knowledge",
            category = ContentCategory.DUAS,
            title = "Dua for Beneficial Knowledge",
            arabicText = "رَّبِّ زِدْنِي عِلْمًا",
            urduTranslation = "اے میرے رب! میرے علم میں اضافہ فرما۔",
            englishTranslation = "My Lord, increase me in knowledge.",
            reference = "Surah Taha (20:114)",
            surahName = "Taha",
            surahNumber = 20,
            ayahNumber = "114",
            mood = SceneMood.NATURE
        ),
        IslamicContentItem(
            id = "d_steadfast",
            category = ContentCategory.DUAS,
            title = "Dua for a Steadfast Heart",
            arabicText = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            urduTranslation = "اے دلوں کو پھیرنے والے! میرے دل کو اپنے دین پر ثابت قدم رکھ۔",
            englishTranslation = "O Turner of the hearts, keep my heart firm upon Your religion.",
            reference = "Jami' at-Tirmidhi 2140",
            authenticityGrade = "Sahih (Al-Albani)",
            mood = SceneMood.NIGHT
        ),
        IslamicContentItem(
            id = "d_forgiveness",
            category = ContentCategory.DUAS,
            title = "Dua of Prophet Yunus (AS)",
            arabicText = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            urduTranslation = "تیرے سوا کوئی معبود نہیں، تو پاک ہے، بے شک میں ہی زیادتی کرنے والوں میں سے تھا۔",
            englishTranslation = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            reference = "Surah Al-Anbiya (21:87)",
            surahName = "Al-Anbiya",
            surahNumber = 21,
            ayahNumber = "87",
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "d_parents",
            category = ContentCategory.DUAS,
            title = "Dua for Parents",
            arabicText = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            urduTranslation = "اے میرے رب! ان دونوں پر رحم فرما جیسا کہ انہوں نے بچپن میں میری پرورش کی۔",
            englishTranslation = "My Lord, have mercy upon them both as they brought me up when I was small.",
            reference = "Surah Al-Isra (17:24)",
            surahName = "Al-Isra",
            surahNumber = 17,
            ayahNumber = "24",
            mood = SceneMood.GRATITUDE
        ),

        // ==================== DAILY REMINDERS ====================
        IslamicContentItem(
            id = "r_dhikr_calm",
            category = ContentCategory.REMINDERS,
            title = "Pause for Istighfar",
            arabicText = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
            urduTranslation = "میں عظمت والے اللہ سے مغفرت طلب کرتا ہوں اور اسی کی طرف توبہ کرتا ہوں۔",
            englishTranslation = "Take a quiet breath today and seek forgiveness from Allah. Mercy opens doors no plan can.",
            reference = "Daily Remembrance — Istighfar",
            mood = SceneMood.NIGHT
        ),
        IslamicContentItem(
            id = "r_tawakkul",
            category = ContentCategory.REMINDERS,
            title = "Trust the Timing of Allah",
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            urduTranslation = "ہمارے لیے اللہ ہی کافی ہے اور وہ بہترین کارساز ہے۔",
            englishTranslation = "What is written for you will reach you with ease, even if it lies between two mountains. Place your trust in Allah.",
            reference = "Reminder — Inspired by 3:173",
            mood = SceneMood.NATURE
        ),
        IslamicContentItem(
            id = "r_fajr",
            category = ContentCategory.REMINDERS,
            title = "Guard Your Daily Prayers",
            arabicText = "الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ",
            urduTranslation = "نماز نیند سے بہتر ہے۔ اپنی صبح کا آغاز رب کے سجدے سے کیجیے۔",
            englishTranslation = "Begin your morning before the world awakens. Five quiet moments with Allah bring barakah to the entire day.",
            reference = "Daily Reminder — Salah",
            mood = SceneMood.SPIRITUAL
        ),
        IslamicContentItem(
            id = "r_shukr",
            category = ContentCategory.REMINDERS,
            title = "Count Hidden Blessings",
            arabicText = "الْحَمْدُ لِلَّهِ حَمْدًا كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ",
            urduTranslation = "اللہ کے لیے بہت، پاکیزہ اور بابرکت تعریف ہے۔ ہر حال میں شکر ادا کریں۔",
            englishTranslation = "A grateful heart finds peace in what it already holds. Say Alhamdulillah for today's seen and unseen mercies.",
            reference = "Daily Reminder — Gratitude",
            mood = SceneMood.GRATITUDE
        ),
        IslamicContentItem(
            id = "r_salam",
            category = ContentCategory.REMINDERS,
            title = "Protect Your Peace",
            arabicText = "إِنَّ اللَّهَ لَا يُضِيعُ أَجْرَ الْمُحْسِنِينَ",
            urduTranslation = "بے شک اللہ نیکی کرنے والوں کا اجر ضائع نہیں کرتا۔",
            englishTranslation = "Keep being kind even when unseen. Allah never wastes the reward of those who do good quietly.",
            reference = "Surah At-Tawbah (9:120)",
            surahName = "At-Tawbah",
            surahNumber = 9,
            ayahNumber = "120",
            mood = SceneMood.PATIENCE
        ),

        // ==================== ISLAMIC WISDOM ====================
        IslamicContentItem(
            id = "w_sabir",
            category = ContentCategory.WISDOM,
            title = "Beauty of Patience",
            arabicText = "فَصَبْرٌ جَمِيلٌ",
            urduTranslation = "پس خوبصورت صبر ہے۔ بغیر شکوے کے اللہ پر بھروسہ رکھنا صبرِ جمیل ہے۔",
            englishTranslation = "Patience is not waiting with bitterness; it is resting calmly in the wisdom of Allah's decree.",
            reference = "Inspired by Surah Yusuf (12:18)",
            surahName = "Yusuf",
            surahNumber = 12,
            ayahNumber = "18",
            mood = SceneMood.PATIENCE
        ),
        IslamicContentItem(
            id = "w_duniy",
            category = ContentCategory.WISDOM,
            title = "Be Soft in Speech",
            arabicText = "فَقُولَا لَهُ قَوْلًا لَّيِّنًا",
            urduTranslation = "نرم گفتگو دلوں کو جوڑتی ہے، خواہ مخاطب کتنا ہی سخت کیوں نہ ہو۔",
            englishTranslation = "Gentle words soften hardened hearts and reflect the prophetic mercy of Islam.",
            reference = "Inspired by Surah Taha (20:44)",
            surahName = "Taha",
            surahNumber = 20,
            ayahNumber = "44",
            mood = SceneMood.MERCY
        ),
        IslamicContentItem(
            id = "w_night",
            category = ContentCategory.WISDOM,
            title = "Quiet Strength of Tahajjud",
            arabicText = "وَمِنَ اللَّيْلِ فَتَهَجَّدْ بِهِ",
            urduTranslation = "رات کی تنہائی میں مانگی گئی دعائیں دل کے بوجھ کو سکون میں بدل دیتی ہیں۔",
            englishTranslation = "When every door closes at night, the door of the Most Merciful stays open to those who call upon Him.",
            reference = "Inspired by Surah Al-Isra (17:79)",
            surahName = "Al-Isra",
            surahNumber = 17,
            ayahNumber = "79",
            mood = SceneMood.NIGHT
        ),
        IslamicContentItem(
            id = "w_time",
            category = ContentCategory.WISDOM,
            title = "Honor the Gift of Today",
            arabicText = "وَالْعَصْرِ ۝ إِنَّ الْإِنسَانَ لَفِي خُسْرٍ",
            urduTranslation = "زمانے کی قسم! ہر لمحہ امانت ہے، اسے ایمان، نیکی اور حق کی نصیحت میں گزاریے۔",
            englishTranslation = "Time is the capital of the believer; invest each day in faith, sincere deeds, and gentle counsel.",
            reference = "Inspired by Surah Al-Asr (103:1-2)",
            surahName = "Al-Asr",
            surahNumber = 103,
            ayahNumber = "1-2",
            mood = SceneMood.NATURE
        ),
        IslamicContentItem(
            id = "w_hasan",
            category = ContentCategory.WISDOM,
            title = "The Heart in Remembrance",
            arabicText = "يَا أَيَّتُهَا النَّفْسُ الْمُطْمَئِنَّةُ",
            urduTranslation = "مطمئن دل وہ ہے جو اللہ کی رضا پر راضی رہے اور اسی کی طرف لوٹ کر جائے۔",
            englishTranslation = "True wealth is serenity of the soul — a heart content with Allah's decree and anchored in remembrance.",
            reference = "Inspired by Surah Al-Fajr (89:27)",
            surahName = "Al-Fajr",
            surahNumber = 89,
            ayahNumber = "27",
            mood = SceneMood.HOPE
        )
    )

    fun byCategory(category: ContentCategory): List<IslamicContentItem> =
        allItems.filter { it.category == category }

    fun findById(id: String): IslamicContentItem? = allItems.find { it.id == id }

    fun search(query: String, category: ContentCategory? = null): List<IslamicContentItem> {
        val base = if (category != null) byCategory(category) else allItems
        val q = query.trim().lowercase()
        if (q.isEmpty()) return base
        return base.filter {
            it.title.lowercase().contains(q) ||
                it.englishTranslation.lowercase().contains(q) ||
                it.urduTranslation.contains(q) ||
                it.arabicText.contains(q) ||
                it.reference.lowercase().contains(q) ||
                it.surahName.lowercase().contains(q)
        }
    }
}
