package app.korakeys.ui

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.view.MotionEvent
import android.view.View
import app.korakeys.clipboard.ClipboardEntity
import app.korakeys.emoji.EmojiCatalog
import app.korakeys.emoji.EmojiCategory
import app.korakeys.emoji.EmojiEntry
import app.korakeys.emoji.EmojiHistoryStore
import app.korakeys.engine.KeyKind
import app.korakeys.engine.KeySpec
import app.korakeys.engine.KeyboardLayer
import app.korakeys.engine.KeyboardLayouts
import app.korakeys.engine.KeyboardMode
import app.korakeys.engine.LanguageId
import app.korakeys.engine.ShiftState
import app.korakeys.ime.FieldPolicy
import app.korakeys.themes.KeyboardTheme
import app.korakeys.themes.PresetThemes
import java.io.File
import kotlin.math.abs

class KeyboardCanvasView(
    context: Context,
    private val listener: Listener,
    private val emojiStore: EmojiHistoryStore? = null,
    private val isPreviewMode: Boolean = false,
) : View(context) {

    interface Listener {
        fun onKeyPress(key: KeySpec)
        fun onCommitText(text: String)
        fun onCursorMove(delta: Int)
        fun onSuggestionClick(word: String)
        fun onUndoAutocorrect()
        fun onAddPersonalWord(word: String)
        fun onToolbarClipboard()
        fun onToolbarEmoji()
        fun onToolbarIncognito()
        fun onToolbarNumberRow()
        fun onToolbarModeCycle()
        fun onResetModeStandard()
        fun onToolbarOpenSettings()
        fun onClipboardItemClick(entry: ClipboardEntity)
        fun onRequestReadClipText(entry: ClipboardEntity): String
        fun onLanguageSwitch()
    }

    private enum class DrawerMode { NONE, CLIPBOARD, EMOJI }
    private enum class ClipFilter(val label: String) {
        ALL("All"),
        PINNED("Pinned"),
        STAR("Star"),
        IMAGES("Images"),
    }

    private data class HitBox(val rect: RectF, val key: KeySpec)
    private data class ToolbarHit(val rect: RectF, val id: String, val label: String)
    private data class SimpleHit(val rect: RectF, val index: Int)
    private data class StringHit(val rect: RectF, val value: String)

    private val density = resources.displayMetrics.density
    private val spScale = resources.displayMetrics.scaledDensity

    private var theme: KeyboardTheme = PresetThemes.PureBlack
    private var language: LanguageId = LanguageId.EN_US
    private var layer: KeyboardLayer = KeyboardLayer.ALPHA
    private var shiftState: ShiftState = ShiftState.OFF
    private var mode: KeyboardMode = KeyboardMode.STANDARD
    private var showNumberRow: Boolean = false
    private var incognito: Boolean = false
    private var policy: FieldPolicy? = null
    private var suggestions: List<String> = emptyList()
    private var lastAutocorrectOriginal: String? = null
    private var addableWord: String? = null
    private var clipboardItems: List<ClipboardEntity> = emptyList()
    private var drawerMode: DrawerMode = DrawerMode.NONE

    // Emoji drawer state
    private var activeEmojiCategory: EmojiCategory = EmojiCategory.SMILEYS
    private var emojiTabScrollX: Float = 0f
    private var emojiGridScrollY: Float = 0f
    private var emojiToast: String? = null
    private var activeSkinTone: String = emojiStore?.getSkinTone().orEmpty()
    private var activeEmojiItems: List<Pair<String, EmojiEntry?>> = emptyList()

    // Clipboard drawer state
    private var clipFilter: ClipFilter = ClipFilter.ALL
    private var clipScrollY: Float = 0f
    private var filteredClipItems: List<ClipboardEntity> = emptyList()

    // Touch scroll tracking inside drawers
    private var drawerTouchDownX: Float = 0f
    private var drawerTouchDownY: Float = 0f
    private var drawerLastTouchX: Float = 0f
    private var drawerLastTouchY: Float = 0f
    private var drawerDragging: Boolean = false
    private var drawerInTabStrip: Boolean = false
    private var longPressEmojiIndex: Int = -1

    private val keyHits = mutableListOf<HitBox>()
    private val toolbarHits = mutableListOf<ToolbarHit>()
    private val suggestionHits = mutableListOf<SimpleHit>()
    private var undoChipRect: RectF? = null
    private var addWordChipRect: RectF? = null
    private val drawerHits = mutableListOf<SimpleHit>()
    private val emojiTabHits = mutableListOf<Pair<RectF, EmojiCategory>>()
    private val skinToneHits = mutableListOf<StringHit>()
    private val clipFilterHits = mutableListOf<Pair<RectF, ClipFilter>>()
    private var emojiClearRect: RectF? = null
    private var emojiBackRect: RectF? = null
    private var emojiTabStripRect: RectF = RectF()
    private var drawerContentRect: RectF = RectF()

    private val altPopupHits = mutableListOf<Pair<RectF, String>>()
    private val boardFrameRect = RectF()
    private val clipPath = Path()

    private var activeKey: HitBox? = null
    private var activePointerId: Int = MotionEvent.INVALID_POINTER_ID
    private var altPopupKey: KeySpec? = null
    private var spaceDownX: Float = 0f
    private var spaceLastStep: Int = 0
    private var spaceScrubbed: Boolean = false
    private var lastShiftTapMs: Long = 0L

    private var loadedPhotoPath: String? = null
    private var loadedPhotoBlur: Float = -1f
    private var photoBitmap: Bitmap? = null
    private val photoRect = RectF()
    private val photoSrcRect = Rect()

    // Bounded thumbnail cache for clipboard image previews
    private val thumbCache = LruCache<String, Bitmap>(16)

    private val handler = Handler(Looper.getMainLooper())
    private var longPressRunnable: Runnable? = null
    private var repeatRunnable: Runnable? = null
    private var emojiToastClearRunnable: Runnable? = null

    private val bgPaint = Paint()
    private val photoPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val scrimPaint = Paint()
    private val barPaint = Paint()
    private val dividerPaint = Paint()
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.RIGHT }
    private val barTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val drawerCardPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val drawerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.LEFT }
    private val tempRect = RectF()
    private val thumbDestRect = RectF()

    fun updateState(
        theme: KeyboardTheme,
        language: LanguageId,
        mode: KeyboardMode,
        showNumberRow: Boolean,
        incognito: Boolean,
        policy: FieldPolicy,
        suggestions: List<String>,
        clipboardItems: List<ClipboardEntity>,
        lastAutocorrectOriginal: String? = null,
        addableWord: String? = null,
    ) {
        this.theme = theme
        this.language = language
        this.mode = if (policy.useNumericKeypad) KeyboardMode.NUMPAD else mode
        this.showNumberRow = showNumberRow
        this.incognito = incognito
        this.policy = policy
        this.suggestions = suggestions
        this.lastAutocorrectOriginal = lastAutocorrectOriginal
        this.addableWord = addableWord
        this.clipboardItems = clipboardItems
        maybeLoadPhotoBitmap()
        requestLayout()
        invalidate()
    }

    fun setShift(state: ShiftState) {
        shiftState = state
        invalidate()
    }

    fun getShift(): ShiftState = shiftState

    fun setLayer(next: KeyboardLayer) {
        layer = next
        altPopupKey = null
        invalidate()
    }

    fun getLayer(): KeyboardLayer = layer

    fun toggleClipboardDrawer() {
        drawerMode = if (drawerMode == DrawerMode.CLIPBOARD) DrawerMode.NONE else DrawerMode.CLIPBOARD
        altPopupKey = null
        clipScrollY = 0f
        invalidate()
    }

    fun toggleEmojiDrawer() {
        drawerMode = if (drawerMode == DrawerMode.EMOJI) DrawerMode.NONE else DrawerMode.EMOJI
        altPopupKey = null
        emojiGridScrollY = 0f
        activeSkinTone = emojiStore?.getSkinTone().orEmpty()
        invalidate()
    }

    fun closeDrawers() {
        if (drawerMode != DrawerMode.NONE) {
            drawerMode = DrawerMode.NONE
            invalidate()
        }
    }

    private fun modeButtonLabel(): String = when (mode) {
        KeyboardMode.STANDARD -> "Mode"
        KeyboardMode.ONE_HAND_LEFT -> "Left"
        KeyboardMode.ONE_HAND_RIGHT -> "Right"
        KeyboardMode.FLOATING -> "Float"
        KeyboardMode.SPLIT -> "Split"
        KeyboardMode.COMPACT -> "Small"
        KeyboardMode.NUMPAD -> "Num"
    }

    // No duplicate theme switcher inside the keyboard toolbar; Themes live in the app's Themes tab.
    private fun buildToolbarItems(): List<Pair<String, String>> = listOf(
        "clip" to "Clips",
        "emoji" to "Emoji",
        "num" to "123",
        "mode" to modeButtonLabel(),
        "inc" to "Inc.",
        "set" to "Set",
    )

    private fun maybeLoadPhotoBitmap() {
        val path = theme.photo?.localFilePath
        val blur = theme.photo?.blurRadius ?: 0f
        if (path == loadedPhotoPath && blur == loadedPhotoBlur) return
        loadedPhotoPath = path
        loadedPhotoBlur = blur
        photoBitmap?.recycle()
        photoBitmap = null
        if (path.isNullOrBlank()) return
        val file = File(path)
        if (!file.exists()) return
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1080 || bounds.outHeight / sample > 720) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val raw = BitmapFactory.decodeFile(path, opts) ?: return@runCatching
            if (blur >= 1f) {
                val factor = 1f + (blur.coerceIn(0f, 20f) * 0.65f)
                val smallW = (raw.width / factor).toInt().coerceAtLeast(24)
                val smallH = (raw.height / factor).toInt().coerceAtLeast(16)
                val down = Bitmap.createScaledBitmap(raw, smallW, smallH, true)
                val smoothed = Bitmap.createScaledBitmap(down, raw.width, raw.height, true)
                if (down !== raw && down !== smoothed) down.recycle()
                if (smoothed !== raw) raw.recycle()
                photoBitmap = smoothed
            } else {
                photoBitmap = raw
            }
        }
    }

    private fun loadThumbnail(path: String): Bitmap? {
        thumbCache.get(path)?.let { if (!it.isRecycled) return it }
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 128 || bounds.outHeight / sample > 128) {
                sample *= 2
            }
            val bmp = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
            if (bmp != null) {
                thumbCache.put(path, bmp)
            }
            bmp
        }.getOrNull()
    }

    private fun buildPhotoColorMatrix(brightness: Float, contrast: Float, saturation: Float): ColorMatrix {
        val b = brightness.coerceIn(0.3f, 1.5f)
        val c = contrast.coerceIn(0.5f, 1.8f)
        val s = saturation.coerceIn(0f, 1.8f)

        val satMatrix = ColorMatrix().apply { setSaturation(s) }
        val translate = (-0.5f * c + 0.5f) * 255f
        val bcMatrix = ColorMatrix(
            floatArrayOf(
                c * b, 0f, 0f, 0f, translate,
                0f, c * b, 0f, 0f, translate,
                0f, 0f, c * b, 0f, translate,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        bcMatrix.preConcat(satMatrix)
        return bcMatrix
    }

    private fun withAlpha(color: Int, opacity: Float): Int {
        val alpha = (Color.alpha(color) * opacity.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val heightScale = when (mode) {
            KeyboardMode.COMPACT -> 0.86f
            KeyboardMode.FLOATING -> 0.90f
            else -> 1f
        }
        val extraRowPx = if (showNumberRow && layer == KeyboardLayer.ALPHA && mode != KeyboardMode.NUMPAD) {
            if (isLandscape) 26f else 36f
        } else {
            0f
        }
        val baseDp = if (isLandscape) {
            theme.boardHeightDp.coerceAtMost(192f)
        } else if (isPreviewMode) {
            theme.boardHeightDp.coerceAtMost(268f)
        } else {
            theme.boardHeightDp
        }
        val totalDp = (baseDp + extraRowPx) * heightScale
        val minDp = if (isLandscape) 168f else 210f
        val height = (totalDp * density).toInt().coerceAtLeast((minDp * density).toInt())
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        if (mode == KeyboardMode.FLOATING) {
            val insetX = w * 0.07f
            val insetY = 6f * density
            boardFrameRect.set(insetX, insetY, w - insetX, h - insetY)
        } else {
            boardFrameRect.set(0f, 0f, w, h)
        }

        val frameLeft = boardFrameRect.left
        val frameTop = boardFrameRect.top
        val frameRight = boardFrameRect.right
        val frameBottom = boardFrameRect.bottom
        val frameW = boardFrameRect.width()
        val frameH = boardFrameRect.height()

        if (mode == KeyboardMode.FLOATING) {
            bgPaint.color = Color.TRANSPARENT
            canvas.drawRect(0f, 0f, w, h, bgPaint)
            clipPath.reset()
            clipPath.addRoundRect(boardFrameRect, 14f * density, 14f * density, Path.Direction.CW)
            canvas.save()
            canvas.clipPath(clipPath)
        }

        // 1. Background & optional custom photo
        bgPaint.color = theme.boardBg
        canvas.drawRect(boardFrameRect, bgPaint)

        val photoCfg = theme.photo
        val bmp = photoBitmap
        if (photoCfg != null && bmp != null && !bmp.isRecycled) {
            val zoom = photoCfg.zoom.coerceIn(1f, 3f)
            val srcRatio = bmp.width.toFloat() / bmp.height.toFloat()
            val dstRatio = (frameW / frameH.coerceAtLeast(1f)).coerceAtLeast(0.1f)
            val cropW: Int
            val cropH: Int
            if (srcRatio > dstRatio) {
                cropH = (bmp.height / zoom).toInt().coerceAtLeast(1)
                cropW = (cropH * dstRatio).toInt().coerceAtMost(bmp.width)
            } else {
                cropW = (bmp.width / zoom).toInt().coerceAtLeast(1)
                cropH = (cropW / dstRatio).toInt().coerceAtMost(bmp.height)
            }
            val maxLeft = (bmp.width - cropW).coerceAtLeast(0)
            val maxTop = (bmp.height - cropH).coerceAtLeast(0)
            val left = (maxLeft * (0.5f + photoCfg.offsetX.coerceIn(-0.5f, 0.5f))).toInt().coerceIn(0, maxLeft)
            val top = (maxTop * (0.5f + photoCfg.offsetY.coerceIn(-0.5f, 0.5f))).toInt().coerceIn(0, maxTop)
            photoSrcRect.set(left, top, left + cropW, top + cropH)
            photoRect.set(boardFrameRect)

            photoPaint.colorFilter = ColorMatrixColorFilter(
                buildPhotoColorMatrix(photoCfg.brightness, photoCfg.contrast, photoCfg.saturation)
            )
            photoPaint.alpha = (photoCfg.imageOpacity.coerceIn(0.1f, 1f) * 255).toInt().coerceIn(0, 255)
            canvas.drawBitmap(bmp, photoSrcRect, photoRect, photoPaint)
            photoPaint.alpha = 255

            scrimPaint.color = withAlpha(photoCfg.scrimColor, photoCfg.scrimOpacity)
            canvas.drawRect(boardFrameRect, scrimPaint)
        }

        val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val toolbarH = (if (isLandscape) 32f else 38f) * density
        val suggestH = (if (isLandscape) 30f else 36f) * density
        dividerPaint.color = withAlpha(theme.keyBorderColor, 0.7f)
        dividerPaint.strokeWidth = 1f * density

        // 2. Quick Toolbar Strip
        barPaint.color = if (photoCfg != null) withAlpha(theme.toolbarBg, 0.76f) else theme.toolbarBg
        canvas.drawRect(frameLeft, frameTop, frameRight, frameTop + toolbarH, barPaint)
        canvas.drawLine(frameLeft, frameTop + toolbarH, frameRight, frameTop + toolbarH, dividerPaint)

        toolbarHits.clear()
        val toolbarItems = buildToolbarItems()
        val tbW = frameW / toolbarItems.size
        barTextPaint.clearShadowLayer()
        barTextPaint.textSize = (if (isLandscape) 11f else 12f) * spScale
        toolbarItems.forEachIndexed { idx, (id, label) ->
            val rect = RectF(frameLeft + idx * tbW, frameTop, frameLeft + (idx + 1) * tbW, frameTop + toolbarH)
            toolbarHits.add(ToolbarHit(rect, id, label))
            val isHighlighted = (id == "clip" && drawerMode == DrawerMode.CLIPBOARD) ||
                (id == "emoji" && drawerMode == DrawerMode.EMOJI) ||
                (id == "num" && showNumberRow) ||
                (id == "inc" && incognito) ||
                (id == "mode" && mode != KeyboardMode.STANDARD && mode != KeyboardMode.NUMPAD)
            if (isHighlighted) {
                drawerCardPaint.color = withAlpha(theme.accentBg, 0.92f)
                tempRect.set(rect.left + 6f * density, rect.top + 5f * density, rect.right - 6f * density, rect.bottom - 5f * density)
                canvas.drawRoundRect(tempRect, 6f * density, 6f * density, drawerCardPaint)
                barTextPaint.color = theme.accentText
            } else {
                barTextPaint.color = theme.specialKeyText
            }
            val baseline = rect.centerY() - (barTextPaint.descent() + barTextPaint.ascent()) / 2f
            canvas.drawText(label, rect.centerX(), baseline, barTextPaint)
        }

        // 3. Suggestion / Undo / Add-Word / Privacy Strip
        val sugTop = frameTop + toolbarH
        val sugBottom = sugTop + suggestH
        barPaint.color = if (photoCfg != null) withAlpha(theme.suggestionBg, 0.72f) else theme.suggestionBg
        canvas.drawRect(frameLeft, sugTop, frameRight, sugBottom, barPaint)
        canvas.drawLine(frameLeft, sugBottom, frameRight, sugBottom, dividerPaint)

        suggestionHits.clear()
        undoChipRect = null
        addWordChipRect = null
        val currentPolicy = policy
        val barBaseline = (sugTop + sugBottom) / 2f - (barTextPaint.descent() + barTextPaint.ascent()) / 2f
        if (currentPolicy?.isPasswordOrSensitive == true) {
            barTextPaint.color = withAlpha(theme.keyText, 0.75f)
            canvas.drawText("Password field · Learning and clipboard off", frameLeft + frameW / 2f, barBaseline, barTextPaint)
        } else if (incognito) {
            barTextPaint.color = withAlpha(theme.keyText, 0.8f)
            canvas.drawText("Incognito · History and learning paused", frameLeft + frameW / 2f, barBaseline, barTextPaint)
        } else if (lastAutocorrectOriginal != null) {
            val undoRect = RectF(frameLeft + 8f * density, sugTop + 4f * density, frameRight - 8f * density, sugBottom - 4f * density)
            undoChipRect = undoRect
            drawerCardPaint.color = withAlpha(theme.keyBg, 0.88f)
            canvas.drawRoundRect(undoRect, 6f * density, 6f * density, drawerCardPaint)
            barTextPaint.color = theme.keyText
            canvas.drawText("↺ Undo autocorrect · Restore \"${lastAutocorrectOriginal}\"", undoRect.centerX(), barBaseline, barTextPaint)
        } else if (addableWord != null && suggestions.size == 1 && suggestions.first() == addableWord) {
            val addRect = RectF(frameLeft + 8f * density, sugTop + 4f * density, frameRight - 8f * density, sugBottom - 4f * density)
            addWordChipRect = addRect
            barTextPaint.color = theme.keyText
            canvas.drawText("+ Add \"$addableWord\" to local dictionary", addRect.centerX(), barBaseline, barTextPaint)
        } else if (suggestions.isNotEmpty()) {
            val sW = frameW / suggestions.size
            suggestions.forEachIndexed { idx, word ->
                val rect = RectF(frameLeft + idx * sW, sugTop, frameLeft + (idx + 1) * sW, sugBottom)
                suggestionHits.add(SimpleHit(rect, idx))
                barTextPaint.color = theme.keyText
                canvas.drawText(word, rect.centerX(), barBaseline, barTextPaint)
                if (idx > 0) {
                    canvas.drawLine(rect.left, sugTop + 8f * density, rect.left, sugBottom - 8f * density, dividerPaint)
                }
            }
        }

        // 4. Inline Drawer (Clipboard or Emoji) OR Keys
        val bodyTop = sugBottom
        keyHits.clear()
        drawerHits.clear()
        altPopupHits.clear()
        emojiTabHits.clear()
        skinToneHits.clear()
        clipFilterHits.clear()
        emojiClearRect = null
        emojiBackRect = null

        when (drawerMode) {
            DrawerMode.CLIPBOARD -> drawClipboardDrawer(canvas, frameLeft, frameRight, bodyTop, frameBottom)
            DrawerMode.EMOJI -> drawEmojiDrawer(canvas, frameLeft, frameRight, bodyTop, frameBottom)
            DrawerMode.NONE -> {
                drawKeys(canvas, frameLeft, frameRight, bodyTop, frameBottom, currentPolicy)
                drawAltPopup(canvas)
            }
        }

        if (mode == KeyboardMode.FLOATING) {
            canvas.restore()
            borderPaint.color = theme.keyBorderColor
            borderPaint.strokeWidth = 1.25f * density
            canvas.drawRoundRect(boardFrameRect, 14f * density, 14f * density, borderPaint)
        }
    }

    private fun drawClipboardDrawer(canvas: Canvas, frameLeft: Float, frameRight: Float, top: Float, bottom: Float) {
        barPaint.color = theme.boardBg
        canvas.drawRect(frameLeft, top, frameRight, bottom, barPaint)
        val w = frameRight - frameLeft
        val pad = 8f * density
        val filterH = 30f * density

        // Filter chip bar
        val chipW = (w - pad * 2) / ClipFilter.entries.size
        barTextPaint.textSize = 11f * spScale
        ClipFilter.entries.forEachIndexed { idx, filter ->
            val r = RectF(
                frameLeft + pad + idx * chipW + 2f * density,
                top + 4f * density,
                frameLeft + pad + (idx + 1) * chipW - 2f * density,
                top + filterH - 4f * density,
            )
            clipFilterHits.add(r to filter)
            val active = clipFilter == filter
            drawerCardPaint.color = if (active) theme.accentBg else theme.specialKeyBg
            canvas.drawRoundRect(r, 6f * density, 6f * density, drawerCardPaint)
            barTextPaint.color = if (active) theme.accentText else theme.specialKeyText
            val base = r.centerY() - (barTextPaint.descent() + barTextPaint.ascent()) / 2f
            canvas.drawText(filter.label, r.centerX(), base, barTextPaint)
        }

        val listTop = top + filterH + 2f * density
        drawerContentRect.set(frameLeft, listTop, frameRight, bottom)
        canvas.drawLine(frameLeft, listTop, frameRight, listTop, dividerPaint)

        filteredClipItems = when (clipFilter) {
            ClipFilter.ALL -> clipboardItems
            ClipFilter.PINNED -> clipboardItems.filter { it.pinned }
            ClipFilter.STAR -> clipboardItems.filter { it.favorite }
            ClipFilter.IMAGES -> clipboardItems.filter { it.kind == "image" }
        }

        if (filteredClipItems.isEmpty()) {
            barTextPaint.color = withAlpha(theme.keyText, 0.65f)
            barTextPaint.textSize = 12f * spScale
            val msg = when (clipFilter) {
                ClipFilter.ALL -> "Clipboard is empty. Copy text or share an image."
                ClipFilter.PINNED -> "No pinned clips yet."
                ClipFilter.STAR -> "No favorite clips yet."
                ClipFilter.IMAGES -> "No saved screenshots or images."
            }
            canvas.drawText(msg, frameLeft + w / 2f, (listTop + bottom) / 2f, barTextPaint)
            return
        }

        val cols = 2
        val gap = 7f * density
        val cardW = (w - pad * 2 - gap) / cols
        val cardH = 56f * density
        val totalRows = (filteredClipItems.size + cols - 1) / cols
        val contentH = pad + totalRows * (cardH + gap)
        val maxScroll = (contentH - (bottom - listTop)).coerceAtLeast(0f)
        clipScrollY = clipScrollY.coerceIn(0f, maxScroll)

        canvas.save()
        canvas.clipRect(drawerContentRect)
        filteredClipItems.forEachIndexed { idx, entry ->
            val col = idx % cols
            val row = idx / cols
            val left = frameLeft + pad + col * (cardW + gap)
            val cardTop = listTop + pad + row * (cardH + gap) - clipScrollY
            if (cardTop + cardH < listTop || cardTop > bottom) return@forEachIndexed
            val rect = RectF(left, cardTop, left + cardW, cardTop + cardH)
            drawerHits.add(SimpleHit(rect, idx))

            drawerCardPaint.color = theme.keyBg
            canvas.drawRoundRect(rect, 8f * density, 8f * density, drawerCardPaint)
            borderPaint.color = theme.keyBorderColor
            borderPaint.strokeWidth = 1f * density
            canvas.drawRoundRect(rect, 8f * density, 8f * density, borderPaint)

            var textLeft = rect.left + 9f * density
            val imagePath = entry.localImagePath
            if (entry.kind == "image" && !imagePath.isNullOrBlank()) {
                val thumb = loadThumbnail(imagePath)
                if (thumb != null) {
                    val thumbSize = cardH - 12f * density
                    thumbDestRect.set(rect.left + 6f * density, rect.top + 6f * density, rect.left + 6f * density + thumbSize, rect.top + 6f * density + thumbSize)
                    canvas.drawBitmap(thumb, null, thumbDestRect, photoPaint)
                    textLeft = thumbDestRect.right + 7f * density
                }
            }

            val badges = buildString {
                if (entry.pinned) append("📌 ")
                if (entry.favorite) append("★ ")
            }
            drawerTextPaint.color = theme.keyText
            drawerTextPaint.textSize = 11.5f * spScale
            val maxChars = if (entry.kind == "image") 14 else 20
            val title = (badges + entry.title).take(maxChars)
            canvas.drawText(title, textLeft, rect.top + 22f * density, drawerTextPaint)

            drawerTextPaint.color = withAlpha(theme.keyText, 0.65f)
            drawerTextPaint.textSize = 10f * spScale
            val sub = if (entry.kind == "image") {
                entry.imageMime?.substringAfter('/')?.uppercase() ?: "IMAGE"
            } else if (entry.ciphertextB64 != null) {
                "Encrypted · Tap to paste"
            } else {
                entry.plainPreview.orEmpty().take(24)
            }
            canvas.drawText(sub, textLeft, rect.top + 41f * density, drawerTextPaint)
        }
        canvas.restore()
    }

    private fun resolveEmojiItems(): List<Pair<String, EmojiEntry?>> = when (activeEmojiCategory) {
        EmojiCategory.RECENT -> emojiStore?.getRecent()?.map { glyph ->
            glyph to EmojiCatalog.all.firstOrNull { it.char == EmojiCatalog.stripSkinTone(glyph) }
        }.orEmpty()
        EmojiCategory.FREQUENT -> emojiStore?.getFrequent()?.map { glyph ->
            glyph to EmojiCatalog.all.firstOrNull { it.char == EmojiCatalog.stripSkinTone(glyph) }
        }.orEmpty()
        EmojiCategory.FAVORITES -> emojiStore?.getFavorites()?.map { glyph ->
            glyph to EmojiCatalog.all.firstOrNull { it.char == EmojiCatalog.stripSkinTone(glyph) }
        }.orEmpty()
        else -> EmojiCatalog.forCategory(activeEmojiCategory).map { entry ->
            EmojiCatalog.applySkinTone(entry, activeSkinTone) to entry
        }
    }

    private fun drawEmojiDrawer(canvas: Canvas, frameLeft: Float, frameRight: Float, top: Float, bottom: Float) {
        barPaint.color = theme.boardBg
        canvas.drawRect(frameLeft, top, frameRight, bottom, barPaint)
        val tabH = 32f * density
        val ctrlH = 26f * density

        // Scrollable category tab strip
        emojiTabStripRect.set(frameLeft, top, frameRight, top + tabH)
        canvas.save()
        canvas.clipRect(emojiTabStripRect)
        val tabW = 58f * density
        val totalTabW = EmojiCatalog.browseCategories.size * tabW
        val maxTabScroll = (totalTabW - (frameRight - frameLeft)).coerceAtLeast(0f)
        emojiTabScrollX = emojiTabScrollX.coerceIn(0f, maxTabScroll)

        barTextPaint.textSize = 10.5f * spScale
        EmojiCatalog.browseCategories.forEachIndexed { idx, cat ->
            val left = frameLeft + idx * tabW - emojiTabScrollX
            val r = RectF(left + 2f * density, top + 3f * density, left + tabW - 2f * density, top + tabH - 3f * density)
            if (r.right >= frameLeft && r.left <= frameRight) {
                emojiTabHits.add(r to cat)
                if (cat == activeEmojiCategory) {
                    drawerCardPaint.color = theme.accentBg
                    canvas.drawRoundRect(r, 6f * density, 6f * density, drawerCardPaint)
                    barTextPaint.color = theme.accentText
                } else {
                    barTextPaint.color = theme.specialKeyText
                }
                val base = r.centerY() - (barTextPaint.descent() + barTextPaint.ascent()) / 2f
                canvas.drawText(cat.label, r.centerX(), base, barTextPaint)
            }
        }
        canvas.restore()
        canvas.drawLine(frameLeft, top + tabH, frameRight, top + tabH, dividerPaint)

        // Control bar: Skin tones + Clear history + ABC back
        val ctrlTop = top + tabH
        val ctrlBottom = ctrlTop + ctrlH
        var sx = frameLeft + 6f * density
        barTextPaint.textSize = 12f * spScale
        EmojiCatalog.SKIN_TONES.forEach { tone ->
            val r = RectF(sx, ctrlTop + 2f * density, sx + 26f * density, ctrlBottom - 2f * density)
            skinToneHits.add(StringHit(r, tone.modifier))
            if (tone.modifier == activeSkinTone) {
                drawerCardPaint.color = theme.keyBg
                canvas.drawRoundRect(r, 5f * density, 5f * density, drawerCardPaint)
                borderPaint.color = theme.accentBg
                borderPaint.strokeWidth = 1f * density
                canvas.drawRoundRect(r, 5f * density, 5f * density, borderPaint)
            }
            val base = r.centerY() - (barTextPaint.descent() + barTextPaint.ascent()) / 2f
            canvas.drawText(tone.swatch, r.centerX(), base, barTextPaint)
            sx += 28f * density
        }

        emojiToast?.let { toast ->
            barTextPaint.textSize = 10f * spScale
            barTextPaint.color = theme.keyText
            val base = (ctrlTop + ctrlBottom) / 2f - (barTextPaint.descent() + barTextPaint.ascent()) / 2f
            canvas.drawText(toast, (sx + frameRight - 96f * density) / 2f, base, barTextPaint)
        }

        val backRect = RectF(frameRight - 46f * density, ctrlTop + 2f * density, frameRight - 6f * density, ctrlBottom - 2f * density)
        emojiBackRect = backRect
        drawerCardPaint.color = theme.specialKeyBg
        canvas.drawRoundRect(backRect, 5f * density, 5f * density, drawerCardPaint)
        barTextPaint.textSize = 10.5f * spScale
        barTextPaint.color = theme.specialKeyText
        canvas.drawText("ABC", backRect.centerX(), backRect.centerY() - (barTextPaint.descent() + barTextPaint.ascent()) / 2f, barTextPaint)

        if (activeEmojiCategory == EmojiCategory.RECENT || activeEmojiCategory == EmojiCategory.FREQUENT) {
            val clearRect = RectF(backRect.left - 48f * density, ctrlTop + 2f * density, backRect.left - 4f * density, ctrlBottom - 2f * density)
            emojiClearRect = clearRect
            drawerCardPaint.color = theme.specialKeyBg
            canvas.drawRoundRect(clearRect, 5f * density, 5f * density, drawerCardPaint)
            barTextPaint.color = theme.specialKeyText
            canvas.drawText("Clear", clearRect.centerX(), clearRect.centerY() - (barTextPaint.descent() + barTextPaint.ascent()) / 2f, barTextPaint)
        }

        canvas.drawLine(frameLeft, ctrlBottom, frameRight, ctrlBottom, dividerPaint)

        // Vertically scrollable emoji grid
        drawerContentRect.set(frameLeft, ctrlBottom, frameRight, bottom)
        activeEmojiItems = resolveEmojiItems()

        if (activeEmojiItems.isEmpty()) {
            barTextPaint.color = withAlpha(theme.keyText, 0.6f)
            barTextPaint.textSize = 12f * spScale
            val msg = when (activeEmojiCategory) {
                EmojiCategory.RECENT -> "No recent emoji yet. Tap any emoji to use it."
                EmojiCategory.FREQUENT -> "Frequently used emoji will appear here."
                EmojiCategory.FAVORITES -> "Long-press any emoji to pin it to Favorites."
                else -> "No items in this category."
            }
            canvas.drawText(msg, (frameLeft + frameRight) / 2f, (ctrlBottom + bottom) / 2f, barTextPaint)
            return
        }

        val isWideText = activeEmojiCategory == EmojiCategory.KAOMOJI || activeEmojiCategory == EmojiCategory.EMOTICONS
        val cols = if (isWideText) 3 else 8
        val cellW = (frameRight - frameLeft) / cols
        val cellH = if (isWideText) 38f * density else 36f * density
        val totalRows = (activeEmojiItems.size + cols - 1) / cols
        val contentH = totalRows * cellH + 8f * density
        val maxScroll = (contentH - (bottom - ctrlBottom)).coerceAtLeast(0f)
        emojiGridScrollY = emojiGridScrollY.coerceIn(0f, maxScroll)

        canvas.save()
        canvas.clipRect(drawerContentRect)
        textPaint.clearShadowLayer()
        textPaint.textSize = if (isWideText) 12.5f * spScale else 21f * spScale
        activeEmojiItems.forEachIndexed { idx, (glyph, _) ->
            val col = idx % cols
            val row = idx / cols
            val rect = RectF(
                frameLeft + col * cellW,
                ctrlBottom + 2f * density + row * cellH - emojiGridScrollY,
                frameLeft + (col + 1) * cellW,
                ctrlBottom + 2f * density + (row + 1) * cellH - emojiGridScrollY,
            )
            if (rect.bottom < ctrlBottom || rect.top > bottom) return@forEachIndexed
            drawerHits.add(SimpleHit(rect, idx))
            if (emojiStore?.isFavorite(glyph) == true) {
                drawerCardPaint.color = withAlpha(theme.keyBg, 0.55f)
                canvas.drawRoundRect(rect.left + 2f, rect.top + 2f, rect.right - 2f, rect.bottom - 2f, 5f * density, 5f * density, drawerCardPaint)
            }
            textPaint.color = theme.keyText
            val baseline = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(glyph, rect.centerX(), baseline, textPaint)
        }
        canvas.restore()
    }

    private fun drawKeys(
        canvas: Canvas,
        frameLeft: Float,
        frameRight: Float,
        top: Float,
        bottom: Float,
        currentPolicy: FieldPolicy?,
    ) {
        val rows = KeyboardLayouts.buildRows(
            language = language,
            layer = layer,
            showNumberRow = showNumberRow,
            isEmailField = currentPolicy?.isEmailField == true,
            isUriField = currentPolicy?.isUriField == true,
            useNumericKeypad = currentPolicy?.useNumericKeypad == true || mode == KeyboardMode.NUMPAD,
            enterLabel = currentPolicy?.enterLabel ?: "↵",
        )

        val frameW = frameRight - frameLeft
        val gapX = theme.keyGapXDp * density
        val gapY = theme.keyGapYDp * density
        val boardLeft = when (mode) {
            KeyboardMode.ONE_HAND_RIGHT -> frameLeft + frameW * 0.16f
            else -> frameLeft
        }
        val boardRight = when (mode) {
            KeyboardMode.ONE_HAND_LEFT -> frameRight - frameW * 0.16f
            else -> frameRight
        }

        if (mode == KeyboardMode.ONE_HAND_LEFT || mode == KeyboardMode.ONE_HAND_RIGHT) {
            val gutterCenter = if (mode == KeyboardMode.ONE_HAND_LEFT) {
                (boardRight + frameRight) / 2f
            } else {
                (frameLeft + boardLeft) / 2f
            }
            barTextPaint.color = withAlpha(theme.specialKeyText, 0.7f)
            barTextPaint.textSize = 11f * spScale
            val label = if (mode == KeyboardMode.ONE_HAND_LEFT) "⟩ Full" else "Full ⟨"
            canvas.drawText(label, gutterCenter, (top + bottom) / 2f, barTextPaint)
        }

        val availW = boardRight - boardLeft - gapX * 2f
        val availH = bottom - top - gapY * (rows.size + 1)
        val rowH = availH / rows.size
        val corner = theme.keyRadiusDp * density
        val useShadow = theme.photo?.readabilityShadow == true

        borderPaint.strokeWidth = theme.keyBorderWidthDp * density

        rows.forEachIndexed { rIdx, row ->
            val rowTop = top + gapY + rIdx * (rowH + gapY)
            val isStaggered = row.size == 9 && layer == KeyboardLayer.ALPHA && mode != KeyboardMode.NUMPAD
            val sideInset = if (isStaggered) availW * 0.04f else 0f
            val splitGap = if (mode == KeyboardMode.SPLIT && mode != KeyboardMode.NUMPAD) 22f * density else 0f
            val usableW = availW - sideInset * 2f - splitGap
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
            val midIndex = row.size / 2
            var cursorX = boardLeft + gapX + sideInset

            row.forEachIndexed { cIdx, key ->
                if (splitGap > 0f && cIdx == midIndex) {
                    cursorX += splitGap
                }
                val kw = ((usableW - gapX * (row.size - 1)) * (key.weight / totalWeight)).coerceAtLeast(16f)
                val rect = RectF(cursorX, rowTop, cursorX + kw, rowTop + rowH)
                cursorX += kw + gapX
                keyHits.add(HitBox(rect, key))

                val isPressed = activeKey?.key === key
                val isShiftActive = key.kind == KeyKind.SHIFT && shiftState != ShiftState.OFF
                val isAccent = key.kind == KeyKind.ENTER || isShiftActive
                val isSpecial = key.kind != KeyKind.CHAR && key.kind != KeyKind.SPACE && !isAccent

                val rawFill = when {
                    isPressed -> theme.pressedBg
                    isAccent -> theme.accentBg
                    isSpecial -> theme.specialKeyBg
                    else -> theme.keyBg
                }

                val keyAlpha = when {
                    isPressed -> 0.92f
                    isAccent -> if (theme.keyBgEnabled) 1f else 0.78f
                    !theme.keyBgEnabled -> 0f
                    isSpecial -> theme.specialKeyOpacity
                    else -> theme.keyOpacity
                }

                if (keyAlpha > 0.01f) {
                    keyPaint.color = withAlpha(rawFill, keyAlpha)
                    canvas.drawRoundRect(rect, corner, corner, keyPaint)
                }

                if (theme.keyBorderWidthDp > 0f && (theme.keyBgEnabled || isPressed || isAccent)) {
                    borderPaint.color = if (isAccent) theme.accentBg else withAlpha(theme.keyBorderColor, if (keyAlpha < 0.35f) 0.35f else 1f)
                    canvas.drawRoundRect(rect, corner, corner, borderPaint)
                }

                val label = when {
                    key.kind == KeyKind.CHAR && shiftState != ShiftState.OFF && key.shiftLabel != null -> key.shiftLabel
                    key.kind == KeyKind.SHIFT && shiftState == ShiftState.CAPS -> "⇪"
                    else -> key.label
                }

                val isTextAction = key.kind == KeyKind.ENTER || key.kind == KeyKind.LAYER_NUM ||
                    key.kind == KeyKind.LAYER_SYM || key.kind == KeyKind.LAYER_ALPHA || key.kind == KeyKind.SPACE
                textPaint.textSize = if (isTextAction) 13f * spScale else theme.fontSizeSp * spScale
                textPaint.color = when {
                    isAccent -> theme.accentText
                    isSpecial -> theme.specialKeyText
                    else -> theme.keyText
                }
                if (useShadow && !isAccent) {
                    textPaint.setShadowLayer(2.5f, 0f, 1f, if (theme.isDark) 0xCC000000.toInt() else 0xCCFFFFFF.toInt())
                } else {
                    textPaint.clearShadowLayer()
                }
                val baseline = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
                canvas.drawText(label, rect.centerX(), baseline, textPaint)

                if (key.alternates.isNotEmpty() && key.kind == KeyKind.CHAR) {
                    subTextPaint.textSize = 9f * spScale
                    subTextPaint.color = withAlpha(theme.keyText, 0.45f)
                    canvas.drawText(key.alternates.first(), rect.right - 4f * density, rect.top + 11f * density, subTextPaint)
                }
            }
        }
    }

    private fun drawAltPopup(canvas: Canvas) {
        val popupKey = altPopupKey ?: return
        val anchor = keyHits.firstOrNull { it.key === popupKey }?.rect ?: return
        val chars = popupKey.alternates
        if (chars.isEmpty()) return

        val itemW = 36f * density
        val popupW = itemW * chars.size
        val popupH = 44f * density
        val left = (anchor.centerX() - popupW / 2f).coerceIn(4f * density, width - popupW - 4f * density)
        val top = (anchor.top - popupH - 6f * density).coerceAtLeast(4f * density)

        val bgRect = RectF(left, top, left + popupW, top + popupH)
        drawerCardPaint.color = theme.popupBg
        canvas.drawRoundRect(bgRect, 8f * density, 8f * density, drawerCardPaint)
        borderPaint.color = theme.keyBorderColor
        borderPaint.strokeWidth = 1f * density
        canvas.drawRoundRect(bgRect, 8f * density, 8f * density, borderPaint)

        textPaint.clearShadowLayer()
        textPaint.textSize = 18f * spScale
        textPaint.color = theme.popupText
        chars.forEachIndexed { idx, ch ->
            val r = RectF(left + idx * itemW, top, left + (idx + 1) * itemW, top + popupH)
            altPopupHits.add(r to ch)
            val base = r.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(ch, r.centerX(), base, textPaint)
        }
    }

    private fun dispatchKeyCommit(hit: HitBox) {
        when (hit.key.kind) {
            KeyKind.BACKSPACE -> Unit
            KeyKind.SPACE -> if (!spaceScrubbed) listener.onKeyPress(hit.key)
            KeyKind.SHIFT -> {
                val now = System.currentTimeMillis()
                shiftState = if (now - lastShiftTapMs < 320L) {
                    if (shiftState == ShiftState.CAPS) ShiftState.OFF else ShiftState.CAPS
                } else {
                    if (shiftState == ShiftState.OFF) ShiftState.ONCE else ShiftState.OFF
                }
                lastShiftTapMs = now
                listener.onKeyPress(hit.key)
            }
            KeyKind.GLOBE -> listener.onLanguageSwitch()
            KeyKind.LAYER_NUM -> setLayer(KeyboardLayer.NUMBERS)
            KeyKind.LAYER_SYM -> setLayer(KeyboardLayer.SYMBOLS)
            KeyKind.LAYER_ALPHA -> setLayer(KeyboardLayer.ALPHA)
            else -> listener.onKeyPress(hit.key)
        }
    }

    private fun showEmojiToast(message: String) {
        emojiToast = message
        emojiToastClearRunnable?.let { handler.removeCallbacks(it) }
        emojiToastClearRunnable = Runnable {
            emojiToast = null
            invalidate()
        }.also { handler.postDelayed(it, 1300L) }
        invalidate()
    }

    private fun handlePointerDown(x: Float, y: Float, pointerId: Int): Boolean {
        if (altPopupKey != null) {
            val chosen = altPopupHits.firstOrNull { it.first.contains(x, y) }?.second
            if (chosen != null) {
                listener.onCommitText(chosen)
            }
            altPopupKey = null
            invalidate()
            return true
        }

        if (mode == KeyboardMode.FLOATING && !boardFrameRect.contains(x, y)) {
            listener.onResetModeStandard()
            return true
        }

        toolbarHits.firstOrNull { it.rect.contains(x, y) }?.let { hit ->
            when (hit.id) {
                "clip" -> listener.onToolbarClipboard()
                "emoji" -> listener.onToolbarEmoji()
                "num" -> listener.onToolbarNumberRow()
                "mode" -> listener.onToolbarModeCycle()
                "inc" -> listener.onToolbarIncognito()
                "set" -> listener.onToolbarOpenSettings()
            }
            return true
        }

        undoChipRect?.takeIf { it.contains(x, y) }?.let {
            listener.onUndoAutocorrect()
            return true
        }
        addWordChipRect?.takeIf { it.contains(x, y) }?.let {
            addableWord?.let { word -> listener.onAddPersonalWord(word) }
            return true
        }

        suggestionHits.firstOrNull { it.rect.contains(x, y) }?.let { hit ->
            suggestions.getOrNull(hit.index)?.let { listener.onSuggestionClick(it) }
            return true
        }

        if (drawerMode != DrawerMode.NONE) {
            drawerTouchDownX = x
            drawerTouchDownY = y
            drawerLastTouchX = x
            drawerLastTouchY = y
            drawerDragging = false
            drawerInTabStrip = drawerMode == DrawerMode.EMOJI && emojiTabStripRect.contains(x, y)
            if (drawerMode == DrawerMode.EMOJI && !drawerInTabStrip) {
                val hitIdx = drawerHits.firstOrNull { it.rect.contains(x, y) }?.index ?: -1
                if (hitIdx >= 0) {
                    longPressEmojiIndex = hitIdx
                    scheduleEmojiFavoriteLongPress(hitIdx)
                }
            }
            return true
        }

        val hit = keyHits.firstOrNull { it.rect.contains(x, y) }
        if (hit == null) {
            if (mode == KeyboardMode.ONE_HAND_LEFT || mode == KeyboardMode.ONE_HAND_RIGHT) {
                listener.onResetModeStandard()
            }
            return true
        }

        activeKey = hit
        activePointerId = pointerId
        spaceDownX = x
        spaceLastStep = 0
        spaceScrubbed = false

        when (hit.key.kind) {
            KeyKind.BACKSPACE -> {
                listener.onKeyPress(hit.key)
                scheduleBackspaceRepeat(hit.key)
            }
            KeyKind.CHAR -> {
                if (hit.key.alternates.isNotEmpty()) {
                    scheduleLongPressAlternates(hit.key)
                }
            }
            else -> Unit
        }
        invalidate()
        return true
    }

    private fun handleDrawerTap(x: Float, y: Float) {
        if (drawerMode == DrawerMode.CLIPBOARD) {
            clipFilterHits.firstOrNull { it.first.contains(x, y) }?.let { (_, filter) ->
                clipFilter = filter
                clipScrollY = 0f
                invalidate()
                return
            }
            drawerHits.firstOrNull { it.rect.contains(x, y) }?.let { hit ->
                filteredClipItems.getOrNull(hit.index)?.let { listener.onClipboardItemClick(it) }
            }
            return
        }

        if (drawerMode == DrawerMode.EMOJI) {
            emojiTabHits.firstOrNull { it.first.contains(x, y) }?.let { (_, cat) ->
                activeEmojiCategory = cat
                emojiGridScrollY = 0f
                invalidate()
                return
            }
            skinToneHits.firstOrNull { it.rect.contains(x, y) }?.let { hit ->
                activeSkinTone = hit.value
                emojiStore?.setSkinTone(hit.value)
                invalidate()
                return
            }
            emojiBackRect?.takeIf { it.contains(x, y) }?.let {
                closeDrawers()
                return
            }
            emojiClearRect?.takeIf { it.contains(x, y) }?.let {
                emojiStore?.clearHistory()
                showEmojiToast("History cleared")
                return
            }
            drawerHits.firstOrNull { it.rect.contains(x, y) }?.let { hit ->
                activeEmojiItems.getOrNull(hit.index)?.first?.let { glyph ->
                    emojiStore?.recordUse(glyph)
                    listener.onCommitText(glyph)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                return handlePointerDown(event.x, event.y, event.getPointerId(0))
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                val prev = activeKey
                if (prev != null && altPopupKey == null && prev.key.kind != KeyKind.BACKSPACE) {
                    cancelTimers()
                    dispatchKeyCommit(prev)
                    activeKey = null
                }
                val idx = event.actionIndex
                return handlePointerDown(event.getX(idx), event.getY(idx), event.getPointerId(idx))
            }

            MotionEvent.ACTION_MOVE -> {
                if (drawerMode != DrawerMode.NONE) {
                    val dx = event.x - drawerLastTouchX
                    val dy = event.y - drawerLastTouchY
                    val totalDist = abs(event.x - drawerTouchDownX) + abs(event.y - drawerTouchDownY)
                    if (totalDist > 8f * density) {
                        drawerDragging = true
                        cancelTimers()
                        longPressEmojiIndex = -1
                    }
                    if (drawerDragging) {
                        if (drawerInTabStrip) {
                            emojiTabScrollX = (emojiTabScrollX - dx).coerceAtLeast(0f)
                        } else if (drawerMode == DrawerMode.EMOJI) {
                            emojiGridScrollY = (emojiGridScrollY - dy).coerceAtLeast(0f)
                        } else if (drawerMode == DrawerMode.CLIPBOARD) {
                            clipScrollY = (clipScrollY - dy).coerceAtLeast(0f)
                        }
                        invalidate()
                    }
                    drawerLastTouchX = event.x
                    drawerLastTouchY = event.y
                    return true
                }

                val cur = activeKey ?: return true
                if (cur.key.kind == KeyKind.SPACE) {
                    val pIdx = event.findPointerIndex(activePointerId).takeIf { it >= 0 } ?: 0
                    val dx = event.getX(pIdx) - spaceDownX
                    val step = (dx / (14f * density)).toInt()
                    if (step != spaceLastStep) {
                        val delta = step - spaceLastStep
                        spaceLastStep = step
                        if (abs(delta) > 0) {
                            spaceScrubbed = true
                            listener.onCursorMove(delta)
                        }
                    }
                }
                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                val upId = event.getPointerId(event.actionIndex)
                if (upId == activePointerId) {
                    cancelTimers()
                    val cur = activeKey
                    activeKey = null
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    if (cur != null && altPopupKey == null) {
                        dispatchKeyCommit(cur)
                    }
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                cancelTimers()
                if (drawerMode != DrawerMode.NONE) {
                    if (!drawerDragging && longPressEmojiIndex != -2) {
                        handleDrawerTap(event.x, event.y)
                    }
                    drawerDragging = false
                    drawerInTabStrip = false
                    longPressEmojiIndex = -1
                    performClick()
                    return true
                }
                val cur = activeKey
                activeKey = null
                activePointerId = MotionEvent.INVALID_POINTER_ID
                if (cur != null && altPopupKey == null) {
                    dispatchKeyCommit(cur)
                }
                performClick()
                invalidate()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                cancelTimers()
                activeKey = null
                activePointerId = MotionEvent.INVALID_POINTER_ID
                drawerDragging = false
                longPressEmojiIndex = -1
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun scheduleEmojiFavoriteLongPress(index: Int) {
        cancelTimers()
        longPressRunnable = Runnable {
            if (drawerMode == DrawerMode.EMOJI && !drawerDragging && longPressEmojiIndex == index) {
                val glyph = activeEmojiItems.getOrNull(index)?.first
                if (glyph != null && emojiStore != null) {
                    val added = emojiStore.toggleFavorite(glyph)
                    longPressEmojiIndex = -2 // suppress tap commit after favorite toggle
                    showEmojiToast(if (added) "Saved to Favorites" else "Removed from Favorites")
                }
            }
        }.also { handler.postDelayed(it, 420L) }
    }

    private fun scheduleLongPressAlternates(key: KeySpec) {
        cancelTimers()
        longPressRunnable = Runnable {
            if (activeKey?.key === key) {
                altPopupKey = key
                invalidate()
            }
        }.also { handler.postDelayed(it, 330L) }
    }

    private fun scheduleBackspaceRepeat(key: KeySpec) {
        cancelTimers()
        repeatRunnable = object : Runnable {
            override fun run() {
                if (activeKey?.key === key) {
                    listener.onKeyPress(key)
                    handler.postDelayed(this, 60L)
                }
            }
        }.also { handler.postDelayed(it, 360L) }
    }

    private fun cancelTimers() {
        longPressRunnable?.let { handler.removeCallbacks(it) }
        repeatRunnable?.let { handler.removeCallbacks(it) }
        longPressRunnable = null
        repeatRunnable = null
    }

    override fun onDetachedFromWindow() {
        cancelTimers()
        emojiToastClearRunnable?.let { handler.removeCallbacks(it) }
        photoBitmap?.recycle()
        photoBitmap = null
        thumbCache.evictAll()
        super.onDetachedFromWindow()
    }
}
