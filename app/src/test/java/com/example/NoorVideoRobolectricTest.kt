package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.AuthenticIslamicLibrary
import com.example.data.content.BuiltInScenes
import com.example.data.local.FavoriteContentEntity
import com.example.data.local.NoorDatabase
import com.example.data.local.SavedVideoEntity
import com.example.data.local.VideoProjectEntity
import com.example.data.model.AmbientSound
import com.example.data.model.AnimationStyle
import com.example.data.model.BackgroundCategory
import com.example.data.model.ContentCategory
import com.example.data.model.SceneMood
import com.example.data.model.VideoProject
import com.example.video.AmbientAudioGenerator
import com.example.video.AnimationMath
import com.example.video.MediaExporterHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorVideoRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: NoorDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, NoorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appNameMatchesNoorVideo() {
        assertEquals("NoorVideo", context.getString(R.string.app_name))
    }

    @Test
    fun quranLibraryHasCompleteVerifiedFields() {
        val quran = AuthenticIslamicLibrary.byCategory(ContentCategory.QURAN)
        assertTrue("Expected at least 10 Quranic verses", quran.size >= 10)
        quran.forEach { item ->
            assertTrue("Arabic missing for ${item.id}", item.arabicText.isNotBlank())
            assertTrue("Urdu missing for ${item.id}", item.urduTranslation.isNotBlank())
            assertTrue("English missing for ${item.id}", item.englishTranslation.isNotBlank())
            assertTrue("Surah name missing for ${item.id}", item.surahName.isNotBlank())
            assertTrue("Surah number invalid for ${item.id}", item.surahNumber in 1..114)
            assertTrue("Ayah number missing for ${item.id}", item.ayahNumber.isNotBlank())
        }
    }

    @Test
    fun hadithLibraryHasCompleteSourcesAndGrading() {
        val hadiths = AuthenticIslamicLibrary.byCategory(ContentCategory.HADITH)
        assertTrue("Expected at least 8 authentic Hadiths", hadiths.size >= 8)
        hadiths.forEach { item ->
            assertTrue("Arabic missing for ${item.id}", item.arabicText.isNotBlank())
            assertTrue("Urdu missing for ${item.id}", item.urduTranslation.isNotBlank())
            assertTrue("English missing for ${item.id}", item.englishTranslation.isNotBlank())
            assertTrue("Reference missing for ${item.id}", item.reference.isNotBlank())
            assertTrue("Authenticity grading missing for ${item.id}", item.authenticityGrade.isNotBlank())
        }
    }

    @Test
    fun librarySearchFindsQuranAndHadith() {
        val hardship = AuthenticIslamicLibrary.search("hardship", ContentCategory.QURAN)
        assertTrue(hardship.any { it.surahNumber == 94 })

        val bukhari = AuthenticIslamicLibrary.search("bukhari", ContentCategory.HADITH)
        assertTrue(bukhari.isNotEmpty())
    }

    @Test
    fun builtInScenesCoverKeyIslamicAndNatureCategories() {
        val categories = BuiltInScenes.allScenes.map { it.category }.toSet()
        assertTrue(categories.contains(BackgroundCategory.MAKKAH_MADINAH))
        assertTrue(categories.contains(BackgroundCategory.WATERFALL))
        assertTrue(categories.contains(BackgroundCategory.OCEAN_SUNSET))
        assertTrue(categories.contains(BackgroundCategory.RAIN_CLOUDS))
        assertTrue(categories.contains(BackgroundCategory.MOUNTAINS_FOREST))
        assertTrue(categories.contains(BackgroundCategory.BIRDS_NATURE))
        assertTrue(categories.contains(BackgroundCategory.MASJID))
        assertNotNull(BuiltInScenes.matchForMood(SceneMood.MERCY))
    }

    @Test
    fun animationMathAndTextRevealWorkSmoothly() {
        val start = AnimationMath.compute(AnimationStyle.FADE_IN, 0f, 15f)
        val mid = AnimationMath.compute(AnimationStyle.FADE_IN, 7.5f, 15f)
        val end = AnimationMath.compute(AnimationStyle.FADE_IN, 15f, 15f)
        assertEquals(0f, start.alpha, 0.01f)
        assertEquals(1f, mid.alpha, 0.01f)
        assertEquals(0f, end.alpha, 0.01f)

        val revealed = AnimationMath.applyTextReveal("With hardship will be ease", 0.4f)
        assertTrue(revealed.split(" ").size in 1..3)
    }

    @Test
    fun ambientAudioGeneratorProducesExpectedSamples() {
        val rain = AmbientAudioGenerator.generatePcm(AmbientSound.RAIN, 1.0f, 0.6f)
        assertEquals(AmbientAudioGenerator.SAMPLE_RATE, rain.size)
        assertTrue("Rain audio should contain non-zero samples", rain.any { it != 0.toShort() })

        val silent = AmbientAudioGenerator.generatePcm(AmbientSound.NONE, 1.0f, 0.6f)
        assertTrue("NONE sound must be silent", silent.all { it == 0.toShort() })
    }

    @Test
    fun roomPersistenceRoundTripsProjectsSavedVideosAndFavorites() = runTest {
        val dao = db.noorDao()
        val project = VideoProject(
            title = "Test Reminder",
            contentId = "q_94_5_6",
            backgroundId = "bg_makkah_twilight",
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
            urduText = "پس بے شک مشکل کے ساتھ آسانی ہے۔",
            englishText = "Indeed with hardship comes ease.",
            referenceText = "Surah Ash-Sharh (94:5-6)"
        )
        val id = dao.upsertProject(VideoProjectEntity.fromDomain(project))
        assertTrue(id > 0)

        val fetched = dao.getProjectById(id)?.toDomain()
        assertNotNull(fetched)
        assertEquals("Test Reminder", fetched?.title)

        dao.addFavorite(FavoriteContentEntity("q_94_5_6"))
        assertTrue(dao.observeFavoriteIds().first().contains("q_94_5_6"))

        dao.insertSavedVideo(
            SavedVideoEntity(
                projectId = id,
                title = "Exported Video",
                filePath = "/tmp/test.mp4",
                galleryUri = null,
                durationSeconds = 15,
                width = 720,
                height = 1280,
                fileSizeBytes = 2_400_000L,
                backgroundId = "bg_makkah_twilight",
                referenceText = "94:5-6",
                createdAt = 1000L
            )
        )
        val saved = dao.observeSavedVideos().first()
        assertEquals(1, saved.size)
        assertEquals("2.3 MB", MediaExporterHelper.formatFileSize(saved.first().fileSizeBytes))
    }
}
