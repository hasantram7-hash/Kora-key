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
import android.view.MotionEvent
import android.view.View
import app.korakeys.clipboard.ClipboardEntity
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

    private data class HitBox(val rect: RectF, val key: KeySpec)
    private data class ToolbarHit(val rect: RectF, val id: String, val label: String)
    private data class SimpleHit(val rect: RectF, val index: Int)

    private val density = resources.displayMetrics.density
    private val spScale = resources.displayMetrics.scaledDensity

    private var theme: KeyboardTheme = PresetThemes.DarkCharcoal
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

    private val keyHits = mutableListOf<HitBox>()
    private val toolbarHits = mutableListOf<ToolbarHit>()
    private val suggestionHits = mutableListOf<SimpleHit>()
    private var undoChipRect: RectF? = null
    private var addWordChipRect: RectF? = null
    private val drawerHits = mutableListOf<SimpleHit>()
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

    private val handler = Handler(Looper.getMainLooper())
    private var longPressRunnable: Runnable? = null
    private var repeatRunnable: Runnable? = null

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

    private val quickEmojis = listOf(
        "😀", "😊", "🙂", "😂", "😉", "🤔", "😎", "😌",
        "👍", "🙏", "👋", "👏", "🤝", "✌️", "👌", "✍️",
        "❤️", "🔥", "⭐", "✅", "⚠️", "📱", "⌨️", "🔒",
        "📋", "📌", "📷", "☕", "🌿", "⛰️", "☀️", "।",
    )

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
        invalidate()
    }

    fun toggleEmojiDrawer() {
        drawerMode = if (drawerMode == DrawerMode.EMOJI) DrawerMode.NONE else DrawerMode.EMOJI
        altPopupKey = null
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
            // API-independent bilinear downscale blur (safe across Android 8–15, zero extra dependencies)
            if (blur >= 1f) {
                val factor = (1f + (blur.coerceIn(0f, 20f) * 0.65f))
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
        val baseDp = if (isLandscape) theme.boardHeightDp.coerceAtMost(192f) else theme.boardHeightDp
        val totalDp = (baseDp + extraRowPx) * heightScale
        val minDp = if (isLandscape) 168f else 210f
        val height = (totalDp * density).toInt().coerceAtLeast((minDp * density).toInt())
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        // Compute outer frame (Floating mode uses a centered rounded window)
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

        // 1. Background & optional local photo
        bgPaint.color = theme.boardBg
        canvas.drawRect(boardFrameRect, bgPaint)

        val photoCfg = theme.photo
        val bmp = photoBitmap
        if (photoCfg != null && bmp != null && !bmp.isRecycled) {
            val zoom = photoCfg.zoom.coerceIn(1f, 2.2f)
            val srcRatio = bmp.width.toFloat() / bmp.height.toFloat()
            val dstRatio = frameW / frameH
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

            val bright = photoCfg.brightness.coerceIn(0.35f, 1.5f)
            val cm = ColorMatrix().apply { setScale(bright, bright, bright, 1f) }
            photoPaint.colorFilter = ColorMatrixColorFilter(cm)
            canvas.drawBitmap(bmp, photoSrcRect, photoRect, photoPaint)

            scrimPaint.color = withAlpha(photoCfg.scrimColor, photoCfg.scrimOpacity)
            canvas.drawRect(boardFrameRect, scrimPaint)
        }

        val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val toolbarH = (if (isLandscape) 32f else 38f) * density
        val suggestH = (if (isLandscape) 30f else 36f) * density
        dividerPaint.color = withAlpha(theme.keyBorderColor, 0.7f)
        dividerPaint.strokeWidth = 1f * density

        // 2. Quick Toolbar Strip
        barPaint.color = if (photoCfg != null) withAlpha(theme.toolbarBg, 0.78f) else theme.toolbarBg
        canvas.drawRect(frameLeft, frameTop, frameRight, frameTop + toolbarH, barPaint)
        canvas.drawLine(frameLeft, frameTop + toolbarH, frameRight, frameTop + toolbarH, dividerPaint)

        toolbarHits.clear()
        val toolbarItems = buildToolbarItems()
        val tbW = frameW / toolbarItems.size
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
                drawerCardPaint.color = withAlpha(theme.accentBg, 0.9f)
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
        barPaint.color = if (photoCfg != null) withAlpha(theme.suggestionBg, 0.74f) else theme.suggestionBg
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
            drawerCardPaint.color = withAlpha(theme.keyBg, 0.85f)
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
        val pad = 10f * density
        if (clipboardItems.isEmpty()) {
            barTextPaint.color = withAlpha(theme.keyText, 0.65f)
            barTextPaint.textSize = 13f * spScale
            canvas.drawText("Clipboard is empty. Copy text or share a screenshot.", frameLeft + w / 2f, (top + bottom) / 2f, barTextPaint)
            return
        }
        val cols = 2
        val gap = 8f * density
        val cardW = (w - pad * 2 - gap) / cols
        val cardH = 54f * density
        val maxItems = ((bottom - top) / (cardH + gap)).toInt().coerceAtLeast(1) * cols
        clipboardItems.take(maxItems).forEachIndexed { idx, entry ->
            val col = idx % cols
            val row = idx / cols
            val left = frameLeft + pad + col * (cardW + gap)
            val cardTop = top + pad + row * (cardH + gap)
            if (cardTop + cardH > bottom) return@forEachIndexed
            val rect = RectF(left, cardTop, left + cardW, cardTop + cardH)
            drawerHits.add(SimpleHit(rect, idx))

            drawerCardPaint.color = theme.keyBg
            canvas.drawRoundRect(rect, 8f * density, 8f * density, drawerCardPaint)
            borderPaint.color = theme.keyBorderColor
            borderPaint.strokeWidth = 1f * density
            canvas.drawRoundRect(rect, 8f * density, 8f * density, borderPaint)

            drawerTextPaint.color = theme.keyText
            drawerTextPaint.textSize = 12f * spScale
            val tag = if (entry.pinned) "📌 " else if (entry.kind == "image") "🖼 " else ""
            val title = (tag + entry.title).take(22)
            canvas.drawText(title, rect.left + 10f * density, rect.top + 22f * density, drawerTextPaint)

            drawerTextPaint.color = withAlpha(theme.keyText, 0.65f)
            drawerTextPaint.textSize = 11f * spScale
            val sub = if (entry.kind == "image") {
                entry.imageMime ?: "Image clip"
            } else {
                if (entry.ciphertextB64 != null) "Encrypted text · Tap to paste" else entry.plainPreview.orEmpty().take(28)
            }
            canvas.drawText(sub, rect.left + 10f * density, rect.top + 41f * density, drawerTextPaint)
        }
    }

    private fun drawEmojiDrawer(canvas: Canvas, frameLeft: Float, frameRight: Float, top: Float, bottom: Float) {
        barPaint.color = theme.boardBg
        canvas.drawRect(frameLeft, top, frameRight, bottom, barPaint)
        val cols = 8
        val cellW = (frameRight - frameLeft) / cols
        val cellH = ((bottom - top - 8f * density) / 4f).coerceAtLeast(34f * density)
        textPaint.textSize = 22f * spScale
        quickEmojis.forEachIndexed { idx, emoji ->
            val col = idx % cols
            val row = idx / cols
            val rect = RectF(
                frameLeft + col * cellW,
                top + 4f * density + row * cellH,
                frameLeft + (col + 1) * cellW,
                top + 4f * density + (row + 1) * cellH,
            )
            if (rect.bottom > bottom + 4f * density) return@forEachIndexed
            drawerHits.add(SimpleHit(rect, idx))
            val baseline = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(emoji, rect.centerX(), baseline, textPaint)
        }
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

        // Subtle side gutter indicator for returning to full-width mode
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
                keyPaint.color = if (isAccent) rawFill else withAlpha(rawFill, theme.keyOpacity)
                canvas.drawRoundRect(rect, corner, corner, keyPaint)

                if (theme.keyBorderWidthDp > 0f) {
                    borderPaint.color = if (isAccent) theme.accentBg else theme.keyBorderColor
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
                    textPaint.setShadowLayer(2f, 0f, 1f, if (theme.isDark) 0xAA000000.toInt() else 0xAAFFFFFF.toInt())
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
        drawerCardPaint.color = if (theme.isDark) 0xFF1F1F24.toInt() else Color.WHITE
        canvas.drawRoundRect(bgRect, 8f * density, 8f * density, drawerCardPaint)
        borderPaint.color = theme.keyBorderColor
        borderPaint.strokeWidth = 1f * density
        canvas.drawRoundRect(bgRect, 8f * density, 8f * density, borderPaint)

        textPaint.clearShadowLayer()
        textPaint.textSize = 18f * spScale
        textPaint.color = theme.keyText
        chars.forEachIndexed { idx, ch ->
            val r = RectF(left + idx * itemW, top, left + (idx + 1) * itemW, top + popupH)
            altPopupHits.add(r to ch)
            val base = r.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(ch, r.centerX(), base, textPaint)
        }
    }

    private fun dispatchKeyCommit(hit: HitBox) {
        when (hit.key.kind) {
            KeyKind.BACKSPACE -> Unit // Fired on press down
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

        // Tapping outside the floating frame or inside the one-hand gutter returns to Standard mode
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
            drawerHits.firstOrNull { it.rect.contains(x, y) }?.let { hit ->
                if (drawerMode == DrawerMode.CLIPBOARD) {
                    clipboardItems.getOrNull(hit.index)?.let { listener.onClipboardItemClick(it) }
                } else if (drawerMode == DrawerMode.EMOJI) {
                    quickEmojis.getOrNull(hit.index)?.let { listener.onCommitText(it) }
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

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                return handlePointerDown(event.x, event.y, event.getPointerId(0))
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                // Fast two-thumb rollover typing: flush previous pending key before activating next key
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
        photoBitmap?.recycle()
        photoBitmap = null
        super.onDetachedFromWindow()
    }
}
