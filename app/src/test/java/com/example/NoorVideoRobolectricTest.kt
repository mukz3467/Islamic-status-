package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.AuthenticIslamicLibrary
import com.example.data.content.BuiltInScenes
import com.example.data.content.TypographyPresets
import com.example.data.local.FavoriteContentEntity
import com.example.data.local.FavoriteMediaEntity
import com.example.data.local.ImportedAudioEntity
import com.example.data.local.IslamicContentEntity
import com.example.data.local.NoorDatabase
import com.example.data.local.ProjectJsonSerializer
import com.example.data.local.SavedVideoEntity
import com.example.data.local.VideoProjectEntity
import com.example.data.model.AmbientSound
import com.example.data.model.AnimationStyle
import com.example.data.model.AudioTrackConfig
import com.example.data.model.BackgroundCategory
import com.example.data.model.ContentCategory
import com.example.data.model.FontChoice
import com.example.data.model.SceneMood
import com.example.data.model.TextLayerKind
import com.example.data.model.TypographyPreset
import com.example.data.model.VideoProject
import com.example.editing.ProjectUndoStack
import com.example.editing.TimelineOperations
import com.example.video.AmbientAudioGenerator
import com.example.video.AnimationMath
import com.example.video.MediaExporterHelper
import com.example.video.SceneCanvasRenderer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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

    // Arabic-only tashkeel / Quranic annotation marks (allows standard Urdu izafat \u0650 and khari zabar \u0670)
    private val arabicDiacriticsRegex = Regex("[\\u064B-\\u064F\\u0651-\\u065F\\u06D6-\\u06ED]")
    private val bismillahRegex = Regex("بسم\\s*الل[هہ]")
    private val latinLettersRegex = Regex("[A-Za-z]")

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

    private fun sampleProject(): VideoProject {
        val scene = BuiltInScenes.allScenes.first()
        val sampleItem = AuthenticIslamicLibrary.allItems.first()
        val layers = TypographyPresets.buildLayers(
            preset = TypographyPreset.ELEGANT_QURAN,
            urduText = sampleItem.urduText,
            referenceText = sampleItem.sourceReference,
            durationMs = 15_000L
        )
        return VideoProject(
            title = sampleItem.titleUrdu,
            contentId = sampleItem.id,
            backgroundId = scene.id,
            urduText = sampleItem.urduText,
            referenceText = sampleItem.sourceReference,
            durationSeconds = 15,
            typographyPreset = TypographyPreset.ELEGANT_QURAN,
            videoClips = listOf(TimelineOperations.makeClipFromScene(scene, 0L, 15_000L)),
            textLayers = layers,
            audioConfig = AudioTrackConfig(sound = AmbientSound.RAIN, volume = 0.5f, trimEndMs = 15_000L)
        )
    }

    @Test
    fun appNameMatchesNoorVideo() {
        assertEquals("NoorVideo", context.getString(R.string.app_name))
    }

    @Test
    fun exactlyThreeApprovedUrduCategoriesExist() {
        assertEquals(3, ContentCategory.entries.size)
        assertEquals(
            listOf(
                ContentCategory.QURAN,
                ContentCategory.SAHIH_BUKHARI,
                ContentCategory.SAHIH_MUSLIM
            ),
            ContentCategory.entries
        )
        assertEquals("قرآن کی آیات", ContentCategory.QURAN.displayName)
        assertEquals("صحیح بخاری", ContentCategory.SAHIH_BUKHARI.displayName)
        assertEquals("صحیح مسلم", ContentCategory.SAHIH_MUSLIM.displayName)
    }

    @Test
    fun libraryHasZeroDuplicatesAndZeroArabicOrEnglishInUrduFields() {
        val items = AuthenticIslamicLibrary.allItems
        assertTrue("Library should contain verified entries", items.size >= 20)
        assertEquals(
            "Duplicate content IDs detected",
            items.size,
            items.map { it.id }.distinct().size
        )

        items.forEach { item ->
            val fieldsToCheck = listOf(
                "titleUrdu" to item.titleUrdu,
                "urduText" to item.urduText,
                "surahOrCollectionUrdu" to item.surahOrCollectionUrdu,
                "bookNameUrdu" to item.bookNameUrdu,
                "sourceReference" to item.sourceReference
            )
            fieldsToCheck.forEach { (fieldName, value) ->
                assertFalse(
                    "Arabic diacritic found in ${item.id}.$fieldName: $value",
                    arabicDiacriticsRegex.containsMatchIn(value)
                )
                assertFalse(
                    "Bismillah phrase found in ${item.id}.$fieldName: $value",
                    bismillahRegex.containsMatchIn(value)
                )
                assertFalse(
                    "Latin/English letters found in ${item.id}.$fieldName: $value",
                    latinLettersRegex.containsMatchIn(value)
                )
            }
        }
    }

    @Test
    fun quranEntriesHaveCompleteUrduSourcesAndSurahNumbers() {
        val quran = AuthenticIslamicLibrary.byCategory(ContentCategory.QURAN)
        assertTrue("Expected at least 10 Quranic verses", quran.size >= 10)
        quran.forEach { item ->
            assertTrue("Urdu text missing for ${item.id}", item.urduText.isNotBlank())
            assertTrue("Surah name missing for ${item.id}", item.surahOrCollectionUrdu.isNotBlank())
            assertTrue("Surah number invalid for ${item.id}", item.surahNumber in 1..114)
            assertTrue("Ayah number missing for ${item.id}", item.itemNumber.isNotBlank())
            assertTrue("Translation source missing for ${item.id}", item.translationSource.isNotBlank())
            assertTrue("Source reference missing for ${item.id}", item.sourceReference.isNotBlank())
            assertTrue("Source edition missing for ${item.id}", item.sourceEdition.isNotBlank())
            assertTrue("Verification status missing for ${item.id}", item.verificationStatus.isNotBlank())
        }
    }

    @Test
    fun sahihBukhariAndMuslimEntriesHaveCompleteVerifiedReferences() {
        val bukhari = AuthenticIslamicLibrary.byCategory(ContentCategory.SAHIH_BUKHARI)
        val muslim = AuthenticIslamicLibrary.byCategory(ContentCategory.SAHIH_MUSLIM)
        assertTrue("Expected at least 5 Sahih Bukhari Hadiths", bukhari.size >= 5)
        assertTrue("Expected at least 5 Sahih Muslim Hadiths", muslim.size >= 5)

        (bukhari + muslim).forEach { item ->
            assertTrue("Urdu text missing for ${item.id}", item.urduText.isNotBlank())
            assertTrue("Collection name missing for ${item.id}", item.surahOrCollectionUrdu.isNotBlank())
            assertTrue("Book name missing for ${item.id}", item.bookNameUrdu.isNotBlank())
            assertTrue("Hadith number missing for ${item.id}", item.itemNumber.isNotBlank())
            assertTrue("Translation source missing for ${item.id}", item.translationSource.isNotBlank())
            assertTrue("Source reference missing for ${item.id}", item.sourceReference.isNotBlank())
            assertTrue("Source edition missing for ${item.id}", item.sourceEdition.isNotBlank())
            assertTrue("Verification status missing for ${item.id}", item.verificationStatus.isNotBlank())
        }
    }

    @Test
    fun urduLibrarySearchFindsQuranBukhariAndMuslim() {
        val ease = AuthenticIslamicLibrary.search("آسانی", ContentCategory.QURAN)
        assertTrue("Should find Surah Ash-Sharh ease ayah", ease.any { it.surahNumber == 94 })

        val intentions = AuthenticIslamicLibrary.search("نیت", ContentCategory.SAHIH_BUKHARI)
        assertTrue("Should find Sahih Bukhari Hadith 1", intentions.any { it.itemNumber == "1" })

        val muslim = AuthenticIslamicLibrary.search("مسلم", ContentCategory.SAHIH_MUSLIM)
        assertTrue("Should find Sahih Muslim entries", muslim.isNotEmpty())
    }

    @Test
    fun tenTypographyPresetsProduceDistinctUrduOnlyNastaliqLayers() {
        assertEquals(10, TypographyPreset.entries.size)
        val signatures = TypographyPreset.entries.map { preset ->
            val layers = TypographyPresets.buildLayers(
                preset = preset,
                urduText = "بے شک ہر مشکل کے ساتھ آسانی ہے۔",
                referenceText = "سورۃ الشرح، آیت 6",
                durationMs = 15_000L
            )
            assertTrue("Preset $preset produced no layers", layers.isNotEmpty())
            layers.forEach { layer ->
                assertTrue(
                    "Preset $preset generated non-Urdu kind: ${layer.kind}",
                    layer.kind == TextLayerKind.URDU || layer.kind == TextLayerKind.REFERENCE
                )
                assertEquals(
                    "Preset $preset must default to Noto Nastaliq Urdu",
                    FontChoice.NASTALIQ,
                    layer.fontChoice
                )
                assertTrue(
                    "Preset $preset lineSpacingMult too tight for Nastaliq: ${layer.lineSpacingMult}",
                    layer.lineSpacingMult >= 1.85f
                )
                assertFalse(
                    "Preset $preset introduced Arabic diacritics",
                    arabicDiacriticsRegex.containsMatchIn(layer.text)
                )
                assertFalse(
                    "Preset $preset introduced Bismillah",
                    bismillahRegex.containsMatchIn(layer.text)
                )
            }
            val urdu = layers.first { it.kind == TextLayerKind.URDU }
            Triple(urdu.alignment, urdu.posY, urdu.bgOpacity) to Pair(urdu.textColorArgb, urdu.fontSizeSp)
        }.toSet()
        assertTrue("Expected distinct visual layouts across presets", signatures.size >= 8)
    }

    @Test
    fun builtInScenesIncludeRealMp4ClipsAndExpandedCategories() {
        val realVideos = BuiltInScenes.allScenes.filter { it.isRealVideo }
        assertTrue("Expected at least 4 bundled real MP4 video scenes", realVideos.size >= 4)
        realVideos.forEach { scene ->
            assertNotNull("Missing rawVideoRes for ${scene.id}", scene.rawVideoRes)
            assertTrue(scene.durationMs >= 1_000L)
        }
        val categories = BuiltInScenes.allScenes.map { it.category }.toSet()
        assertTrue(categories.contains(BackgroundCategory.MAKKAH))
        assertTrue(categories.contains(BackgroundCategory.MADINAH))
        assertTrue(categories.contains(BackgroundCategory.WATERFALLS))
        assertTrue(categories.contains(BackgroundCategory.OCEAN))
        assertNotNull(BuiltInScenes.matchForMood(SceneMood.MERCY))
    }

    @Test
    fun timelineOperationsSupportVideoAndUrduTextEditing() {
        val base = sampleProject()
        val clipId = base.videoClips.first().id

        val split = TimelineOperations.splitVideoClipAt(base, clipId, 6_000L)
        assertEquals(2, split.videoClips.size)
        assertEquals(6_000L, split.videoClips[0].durationMs)
        assertEquals(6_000L, split.videoClips[1].startMs)
        assertEquals(9_000L, split.videoClips[1].durationMs)

        val duped = TimelineOperations.duplicateVideoClip(split, split.videoClips.first().id)
        assertEquals(3, duped.videoClips.size)
        val deleted = TimelineOperations.deleteVideoClip(duped, duped.videoClips.last().id)
        assertEquals(2, deleted.videoClips.size)

        val singleClip = TimelineOperations.deleteVideoClip(base, clipId)
        assertEquals(1, singleClip.videoClips.size)

        val trimmed = TimelineOperations.trimVideoClip(base, clipId, 20_000L)
        assertEquals(20_000L, trimmed.videoClips.first().durationMs)
        assertEquals(20, trimmed.durationSeconds)

        val withCustom = TimelineOperations.addCustomTextLayer(base, "جمعہ مبارک", 2_000L)
        val customLayer = withCustom.textLayers.last()
        assertEquals(FontChoice.NASTALIQ, customLayer.fontChoice)
        assertTrue(customLayer.lineSpacingMult >= 1.85f)

        val customId = customLayer.id
        val shifted = TimelineOperations.shiftTextLayer(withCustom, customId, 1_500L)
        assertEquals(3_500L, shifted.textLayers.first { it.id == customId }.startMs)

        val trimmedTxt = TimelineOperations.trimTextLayer(shifted, customId, 2_000L, 10_000L)
        assertEquals(8_000L, trimmedTxt.textLayers.first { it.id == customId }.durationMs)

        val splitTxt = TimelineOperations.splitTextLayerAt(trimmedTxt, customId, 6_000L)
        assertEquals(trimmedTxt.textLayers.size + 1, splitTxt.textLayers.size)

        val dupTxt = TimelineOperations.duplicateTextLayer(splitTxt, customId)
        assertEquals(splitTxt.textLayers.size + 1, dupTxt.textLayers.size)

        val beforeOrder = dupTxt.textLayers.first { it.id == customId }.layerOrder
        val reordered = TimelineOperations.moveLayerOrder(dupTxt, customId, bringForward = false)
        assertNotEquals(beforeOrder, reordered.textLayers.first { it.id == customId }.layerOrder)

        val afterDelete = TimelineOperations.deleteTextLayer(reordered, customId)
        assertFalse(afterDelete.textLayers.any { it.id == customId })
    }

    @Test
    fun undoRedoStackWorksWithinBounds() {
        val stack = ProjectUndoStack(maxHistory = 2)
        val p0 = sampleProject().copy(title = "ورژن 0")
        val p1 = p0.copy(title = "ورژن 1")
        val p2 = p0.copy(title = "ورژن 2")
        val p3 = p0.copy(title = "ورژن 3")

        assertFalse(stack.canUndo)
        stack.pushSnapshot(p0)
        stack.pushSnapshot(p1)
        stack.pushSnapshot(p2)

        assertTrue(stack.canUndo)
        val undo1 = stack.undo(p3)
        assertEquals("ورژن 2", undo1?.title)
        assertTrue(stack.canRedo)

        val undo2 = stack.undo(undo1!!)
        assertEquals("ورژن 1", undo2?.title)
        assertFalse(stack.canUndo)

        val redo1 = stack.redo(undo2!!)
        assertEquals("ورژن 2", redo1?.title)
    }

    @Test
    fun projectJsonSerializerRoundTripsUrduTracks() {
        val project = sampleProject()
        val clipsJson = ProjectJsonSerializer.encodeVideoClips(project.videoClips)
        val layersJson = ProjectJsonSerializer.encodeTextLayers(project.textLayers)
        val audioJson = ProjectJsonSerializer.encodeAudioConfig(project.audioConfig)

        val decodedClips = ProjectJsonSerializer.decodeVideoClips(clipsJson)
        val decodedLayers = ProjectJsonSerializer.decodeTextLayers(layersJson)
        val decodedAudio = ProjectJsonSerializer.decodeAudioConfig(audioJson)

        assertEquals(project.videoClips.size, decodedClips.size)
        assertEquals(project.videoClips.first().backgroundId, decodedClips.first().backgroundId)
        assertEquals(project.textLayers.size, decodedLayers.size)
        assertEquals(project.textLayers.first().text, decodedLayers.first().text)
        assertEquals(FontChoice.NASTALIQ, decodedLayers.first().fontChoice)
        assertEquals(project.audioConfig.sound, decodedAudio.sound)
        assertEquals(project.audioConfig.fadeInMs, decodedAudio.fadeInMs)
        assertEquals(project.audioConfig.fadeOutMs, decodedAudio.fadeOutMs)
    }

    @Test
    fun animationMathAndTextRevealWorkSmoothly() {
        val start = AnimationMath.compute(AnimationStyle.FADE_IN, 0f, 15f)
        val mid = AnimationMath.compute(AnimationStyle.FADE_IN, 7.5f, 15f)
        val end = AnimationMath.compute(AnimationStyle.FADE_IN, 15f, 15f)
        assertEquals(0f, start.alpha, 0.01f)
        assertEquals(1f, mid.alpha, 0.01f)
        assertEquals(0f, end.alpha, 0.01f)

        val revealed = AnimationMath.applyTextReveal("ہر مشکل کے ساتھ آسانی ہے", 0.4f)
        assertTrue(revealed.split(" ").size in 1..4)
    }

    @Test
    fun ambientAudioGeneratorSupportsFadeAndMute() {
        val rain = AmbientAudioGenerator.generatePcm(
            AmbientSound.RAIN,
            durationSec = 1.0f,
            volume = 0.6f,
            fadeInMs = 200L,
            fadeOutMs = 200L,
            muted = false
        )
        assertEquals(AmbientAudioGenerator.SAMPLE_RATE, rain.size)
        assertTrue("Rain audio should contain non-zero samples", rain.any { it != 0.toShort() })
        assertEquals("First sample should fade from 0", 0.toShort(), rain.first())

        val muted = AmbientAudioGenerator.generatePcm(AmbientSound.RAIN, 1.0f, 0.6f, muted = true)
        assertTrue("Muted audio must be silent", muted.all { it == 0.toShort() })

        val silent = AmbientAudioGenerator.generatePcm(AmbientSound.NONE, 1.0f, 0.6f)
        assertTrue("NONE sound must be silent", silent.all { it == 0.toShort() })
    }

    @Test
    fun roomV3SeedsDeduplicatedIslamicContentAndRoundTripsProjects() = runTest {
        val dao = db.noorDao()
        val entities = AuthenticIslamicLibrary.allItems.map { IslamicContentEntity.fromDomain(it) }

        // Seed twice to verify zero duplicates accumulate
        dao.upsertAllIslamicContent(entities)
        dao.upsertAllIslamicContent(entities)
        assertEquals(entities.size, dao.countIslamicContent())

        val storedQuran = dao.observeContentByCategory(ContentCategory.QURAN.name).first()
        val storedBukhari = dao.observeContentByCategory(ContentCategory.SAHIH_BUKHARI.name).first()
        val storedMuslim = dao.observeContentByCategory(ContentCategory.SAHIH_MUSLIM.name).first()
        assertEquals(AuthenticIslamicLibrary.byCategory(ContentCategory.QURAN).size, storedQuran.size)
        assertEquals(AuthenticIslamicLibrary.byCategory(ContentCategory.SAHIH_BUKHARI).size, storedBukhari.size)
        assertEquals(AuthenticIslamicLibrary.byCategory(ContentCategory.SAHIH_MUSLIM).size, storedMuslim.size)

        val project = sampleProject()
        val id = dao.upsertProject(VideoProjectEntity.fromDomain(project))
        assertTrue(id > 0)

        val fetched = dao.getProjectById(id)?.toDomain()
        assertNotNull(fetched)
        assertEquals(project.urduText, fetched?.urduText)
        assertEquals(project.referenceText, fetched?.referenceText)
        assertEquals(project.textLayers.size, fetched?.textLayers?.size)
        assertEquals(project.videoClips.size, fetched?.videoClips?.size)

        dao.renameProject(id, "نیا نام", 2000L)
        assertEquals("نیا نام", dao.getProjectById(id)?.toDomain()?.title)

        val firstId = AuthenticIslamicLibrary.allItems.first().id
        dao.addFavorite(FavoriteContentEntity(firstId))
        assertTrue(dao.observeFavoriteIds().first().contains(firstId))

        dao.addFavoriteMedia(FavoriteMediaEntity("bg_makkah_twilight"))
        assertTrue(dao.observeFavoriteMediaIds().first().contains("bg_makkah_twilight"))

        dao.insertImportedAudio(
            ImportedAudioEntity(
                id = "aud_1",
                title = "Rain Loop",
                filePath = "/tmp/rain.m4a",
                durationMs = 12_000L,
                createdAt = 1000L
            )
        )
        assertEquals(1, dao.observeImportedAudio().first().size)

        dao.insertSavedVideo(
            SavedVideoEntity(
                projectId = id,
                title = "اردو ویڈیو",
                filePath = "/tmp/test.mp4",
                galleryUri = null,
                durationSeconds = 15,
                width = 720,
                height = 1280,
                fps = 30,
                fileSizeBytes = 2_400_000L,
                backgroundId = "bg_makkah_twilight",
                referenceText = "سورۃ الشرح، آیت 6",
                createdAt = 1000L
            )
        )
        val saved = dao.observeSavedVideos().first()
        assertEquals(1, saved.size)
        assertEquals(30, saved.first().fps)
        assertEquals("2.3 MB", MediaExporterHelper.formatFileSize(saved.first().fileSizeBytes))
    }

    @Test
    fun sceneCanvasRendererDrawsUrduNastaliqFrameWithoutCrash() {
        val renderer = SceneCanvasRenderer(context)
        val project = sampleProject()
        val scene = BuiltInScenes.allScenes.first()
        val bitmap = Bitmap.createBitmap(360, 640, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        renderer.renderFrame(
            canvas = canvas,
            width = 360,
            height = 640,
            project = project,
            activeClip = project.videoClips.first(),
            scene = scene,
            bgBitmap = null,
            timeMs = 5_000L
        )
        assertFalse(bitmap.isRecycled)
        bitmap.recycle()
    }
}
