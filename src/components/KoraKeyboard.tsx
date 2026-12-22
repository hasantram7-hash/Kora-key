import {
  ArrowDown,
  ArrowLeft,
  ArrowRight,
  ArrowUp,
  ArrowUpFromLine,
  BookOpen,
  Calculator,
  Clipboard,
  CornerDownLeft,
  Delete,
  EyeOff,
  Globe,
  Hash,
  LayoutGrid,
  MoveHorizontal,
  Palette,
  Pin,
  Search,
  Settings,
  Smile,
  X,
  Zap,
} from 'lucide-react';
import { useEffect, useMemo, useRef, useState } from 'react';
import {
  applyEmojiSkinTone,
  EMOJI_CATALOG,
  EMOJI_CATEGORIES,
  SKIN_TONE_MODIFIERS,
  type EmojiCategoryId,
} from '../data/emojiCatalog';
import {
  computeSuggestions,
  EN_ALPHA_ROWS,
  HI_ALPHA_ROWS,
  INPUT_TYPE_META,
  LANGUAGE_META,
  NE_ALPHA_ROWS,
  NUM_LAYER_ROWS,
  NUMBER_ROW,
  NUMPAD_ROWS,
  SYM_LAYER_ROWS,
  type KeyDef,
} from '../data/keyboardLayouts';
import { evaluateLocalMath } from '../lib/storage';
import { soundEngine, triggerHaptic } from '../lib/soundEngine';
import type {
  AppSettings,
  ClipboardEntry,
  InputFieldType,
  KeyboardLayer,
  KeyboardMode,
  KeyboardTheme,
  LanguageId,
  ShiftState,
  TextShortcut,
  ToolbarActionId,
} from '../types';

export type InlineDrawer =
  | null
  | 'clipboard'
  | 'emoji'
  | 'shortcuts'
  | 'cursor'
  | 'calculator'
  | 'dictionary'
  | 'modes';

interface KoraKeyboardProps {
  theme: KeyboardTheme;
  allThemes: KeyboardTheme[];
  settings: AppSettings;
  inputType: InputFieldType;
  textValue: string;
  selectionStart: number;
  selectionEnd: number;
  incognitoActive: boolean;
  clipboardEntries: ClipboardEntry[];
  imageBlobCache: Record<string, string>;
  shortcuts: TextShortcut[];
  personalDictionary: string[];
  lastAutocorrect?: { original: string; replacement: string } | null;
  onUndoAutocorrect?: () => void;
  onInsertText: (text: string) => void;
  onReplaceBeforeCursor: (charsToRemove: number, replacement: string) => void;
  onBackspace: () => void;
  onEnter: () => void;
  onMoveCursor: (delta: number) => void;
  onSelectAll: () => void;
  onCopySelection: () => void;
  onCutSelection: () => void;
  onPasteClipboard: (entry: ClipboardEntry) => void;
  onLanguageChange: (lang: LanguageId) => void;
  onModeChange: (mode: KeyboardMode) => void;
  onThemeChange: (themeId: string) => void;
  onToggleNumberRow: () => void;
  onToggleIncognito: () => void;
  onAddPersonalWord: (word: string) => void;
  onOpenSettings: () => void;
  onOpenFullClipboard: () => void;
  previewOnly?: boolean;
}

const TOOLBAR_ICONS: Record<ToolbarActionId, typeof Clipboard> = {
  clipboard: Clipboard,
  emoji: Smile,
  shortcuts: Zap,
  theme: Palette,
  numrow: Hash,
  cursor: MoveHorizontal,
  calculator: Calculator,
  dictionary: BookOpen,
  modes: LayoutGrid,
  incognito: EyeOff,
  settings: Settings,
};

const MODE_OPTIONS: { id: KeyboardMode; label: string }[] = [
  { id: 'standard', label: 'Standard' },
  { id: 'one_hand_left', label: 'One-hand left' },
  { id: 'one_hand_right', label: 'One-hand right' },
  { id: 'floating', label: 'Floating' },
  { id: 'split', label: 'Split' },
  { id: 'compact', label: 'Compact' },
  { id: 'numpad', label: 'Numpad' },
];

export function KoraKeyboard({
  theme,
  allThemes,
  settings,
  inputType,
  textValue,
  selectionStart,
  selectionEnd,
  incognitoActive,
  clipboardEntries,
  imageBlobCache,
  shortcuts,
  personalDictionary,
  lastAutocorrect,
  onUndoAutocorrect,
  onInsertText,
  onReplaceBeforeCursor,
  onBackspace,
  onEnter,
  onMoveCursor,
  onSelectAll,
  onCopySelection,
  onCutSelection,
  onPasteClipboard,
  onLanguageChange,
  onModeChange,
  onThemeChange,
  onToggleNumberRow,
  onToggleIncognito,
  onAddPersonalWord,
  onOpenSettings,
  onOpenFullClipboard,
  previewOnly = false,
}: KoraKeyboardProps) {
  const [layer, setLayer] = useState<KeyboardLayer>('alpha');
  const [shiftState, setShiftState] = useState<ShiftState>('off');
  const [activeDrawer, setActiveDrawer] = useState<InlineDrawer>(null);
  const [altPopup, setAltPopup] = useState<{ keyCode: string; chars: string[] } | null>(null);
  const [emojiSearch, setEmojiSearch] = useState('');
  const [emojiCategory, setEmojiCategory] = useState<EmojiCategoryId>('smileys');
  const [skinTone, setSkinTone] = useState('');
  const [recentEmojis, setRecentEmojis] = useState<string[]>(() => {
    try { return JSON.parse(localStorage.getItem('kora_emoji_recent') || '[]'); } catch { return []; }
  });
  const [emojiCounts, setEmojiCounts] = useState<Record<string, number>>(() => {
    try { return JSON.parse(localStorage.getItem('kora_emoji_counts') || '{}'); } catch { return {}; }
  });
  const [favoriteEmojis, setFavoriteEmojis] = useState<string[]>(() => {
    try { return JSON.parse(localStorage.getItem('kora_emoji_favs') || '[]'); } catch { return []; }
  });
  const [calcExpr, setCalcExpr] = useState('');
  const [newWord, setNewWord] = useState('');
  const [scrubIndicator, setScrubIndicator] = useState<string | null>(null);

  const lastShiftTapRef = useRef(0);
  const longPressTimerRef = useRef<number | null>(null);
  const repeatTimerRef = useRef<number | null>(null);
  const repeatIntervalRef = useRef<number | null>(null);
  const spaceDragStartX = useRef<number | null>(null);
  const spaceLastStep = useRef(0);
  const longPressTriggeredRef = useRef(false);

  const fieldMeta = INPUT_TYPE_META[inputType];
  const isPasswordField = fieldMeta.isSensitive;
  const suppressLearning = isPasswordField || incognitoActive;

  // Auto-capitalize start of text when enabled and appropriate
  useEffect(() => {
    if (
      settings.autoCapitalize &&
      !isPasswordField &&
      inputType !== 'email' &&
      inputType !== 'url' &&
      layer === 'alpha' &&
      settings.activeLanguage === 'en_US'
    ) {
      const before = textValue.slice(0, selectionStart);
      if (before.length === 0 || /[.!?]\s+$/.test(before) || before.endsWith('\n')) {
        setShiftState((prev) => (prev === 'caps' ? 'caps' : 'once'));
      }
    }
  }, [textValue, selectionStart, settings.autoCapitalize, isPasswordField, inputType, layer, settings.activeLanguage]);

  // Clear timers on unmount
  useEffect(() => {
    return () => {
      if (longPressTimerRef.current) window.clearTimeout(longPressTimerRef.current);
      if (repeatTimerRef.current) window.clearTimeout(repeatTimerRef.current);
      if (repeatIntervalRef.current) window.clearInterval(repeatIntervalRef.current);
    };
  }, []);

  const textBeforeCursor = textValue.slice(0, selectionStart);

  const suggestionResult = useMemo(() => {
    if (suppressLearning || !settings.showSuggestions || inputType === 'url' || inputType === 'numeric') {
      return { words: [], currentPrefix: '', isCorrection: false };
    }
    return computeSuggestions(settings.activeLanguage, textBeforeCursor, personalDictionary);
  }, [suppressLearning, settings.showSuggestions, inputType, settings.activeLanguage, textBeforeCursor, personalDictionary]);

  const effectiveMode: KeyboardMode = inputType === 'numeric' ? 'numpad' : settings.mode;

  const playFeedback = (kind: 'char' | 'space' | 'enter' | 'backspace' | 'mod') => {
    if (settings.sound.enabled) {
      soundEngine.play(settings.sound.profile, settings.sound.volume, kind, {
        distinctSpace: settings.sound.distinctSpaceSound,
        distinctEnter: settings.sound.distinctEnterSound,
        backspaceSound: settings.sound.backspaceSound,
        silentMode: settings.sound.silentMode,
      });
    }
    triggerHaptic(settings.sound.hapticEnabled, settings.sound.hapticIntensity);
  };

  const alphaRows =
    settings.activeLanguage === 'hi_IN'
      ? HI_ALPHA_ROWS
      : settings.activeLanguage === 'ne_NP'
      ? NE_ALPHA_ROWS
      : EN_ALPHA_ROWS;

  const bodyRows =
    effectiveMode === 'numpad'
      ? NUMPAD_ROWS
      : layer === 'num'
      ? NUM_LAYER_ROWS
      : layer === 'sym'
      ? SYM_LAYER_ROWS
      : alphaRows;

  const activeToolbarActions = settings.toolbarOrder.filter(
    (id) => id !== 'theme' && !settings.hiddenToolbarItems.includes(id)
  );

  const emitChar = (raw: string, isDelimiter = false) => {
    if (previewOnly) {
      playFeedback(raw === ' ' ? 'space' : 'char');
      return;
    }

    // Expand text shortcut on space or punctuation delimiter
    if (isDelimiter && !isPasswordField) {
      const tokenMatch = textBeforeCursor.match(/(\S+)$/);
      if (tokenMatch) {
        const token = tokenMatch[1];
        const found = shortcuts.find((sc) => sc.trigger === token);
        if (found) {
          onReplaceBeforeCursor(token.length, found.expansion + raw);
          playFeedback('space');
          return;
        }
      }
    }

    onInsertText(raw);
    playFeedback(raw === ' ' ? 'space' : 'char');

    if (shiftState === 'once') {
      setShiftState('off');
    }
  };

  const handleKeyAction = (key: KeyDef) => {
    if (key.kind === 'shift') {
      const now = Date.now();
      playFeedback('mod');
      if (now - lastShiftTapRef.current < 320) {
        setShiftState((prev) => (prev === 'caps' ? 'off' : 'caps'));
      } else {
        setShiftState((prev) => (prev === 'off' ? 'once' : 'off'));
      }
      lastShiftTapRef.current = now;
      return;
    }
    if (key.kind === 'backspace') {
      playFeedback('backspace');
      if (!previewOnly) onBackspace();
      return;
    }
    if (key.kind === 'layer') {
      playFeedback('mod');
      if (key.code === 'LAYER_SYM') setLayer('sym');
      else if (key.code === 'LAYER_NUM') setLayer('num');
      else if (key.code === 'LAYER_ALPHA') setLayer('alpha');
      return;
    }
    if (key.kind === 'enter') {
      playFeedback('enter');
      if (!previewOnly) onEnter();
      return;
    }
    if (key.kind === 'space') {
      emitChar(' ', true);
      return;
    }

    const displayChar =
      shiftState !== 'off' && key.shiftLabel ? key.shiftLabel : key.label;
    emitChar(displayChar, ['.', ',', '!', '?'].includes(displayChar));
  };

  const handleCharPointerDown = (key: KeyDef) => {
    longPressTriggeredRef.current = false;
    if (key.kind === 'backspace') {
      handleKeyAction(key);
      repeatTimerRef.current = window.setTimeout(() => {
        repeatIntervalRef.current = window.setInterval(() => {
          if (!previewOnly) onBackspace();
          playFeedback('backspace');
        }, 62);
      }, 360);
      return;
    }

    if (key.alt && key.alt.length > 0) {
      longPressTimerRef.current = window.setTimeout(() => {
        longPressTriggeredRef.current = true;
        setAltPopup({ keyCode: key.code, chars: key.alt! });
        triggerHaptic(settings.sound.hapticEnabled, 0.7);
      }, 320);
    }
  };

  const handleCharPointerUp = (key: KeyDef) => {
    if (longPressTimerRef.current) {
      window.clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
    if (repeatTimerRef.current) {
      window.clearTimeout(repeatTimerRef.current);
      repeatTimerRef.current = null;
    }
    if (repeatIntervalRef.current) {
      window.clearInterval(repeatIntervalRef.current);
      repeatIntervalRef.current = null;
    }
    if (key.kind === 'backspace') return;
    if (!longPressTriggeredRef.current) {
      handleKeyAction(key);
    }
  };

  const handleSpacePointerDown = (e: React.PointerEvent) => {
    spaceDragStartX.current = e.clientX;
    spaceLastStep.current = 0;
    (e.currentTarget as HTMLElement).setPointerCapture(e.pointerId);
  };

  const handleSpacePointerMove = (e: React.PointerEvent) => {
    if (spaceDragStartX.current === null) return;
    const dx = e.clientX - spaceDragStartX.current;
    const step = Math.round(dx / 12);
    if (step !== spaceLastStep.current) {
      const delta = step - spaceLastStep.current;
      spaceLastStep.current = step;
      if (!previewOnly) onMoveCursor(delta);
      setScrubIndicator(delta > 0 ? 'Cursor →' : '← Cursor');
    }
  };

  const handleSpacePointerUp = () => {
    const moved = Math.abs(spaceLastStep.current) > 0;
    spaceDragStartX.current = null;
    spaceLastStep.current = 0;
    setScrubIndicator(null);
    if (!moved) {
      emitChar(' ', true);
    }
  };

  const cycleLanguage = () => {
    playFeedback('mod');
    const list = settings.enabledLanguages.length > 0 ? settings.enabledLanguages : (['en_US'] as LanguageId[]);
    const idx = list.indexOf(settings.activeLanguage);
    const next = list[(idx + 1) % list.length];
    onLanguageChange(next);
    setLayer('alpha');
  };

  const toggleToolbarAction = (id: ToolbarActionId) => {
    playFeedback('mod');
    switch (id) {
      case 'numrow':
        onToggleNumberRow();
        return;
      case 'incognito':
        onToggleIncognito();
        return;
      case 'settings':
        onOpenSettings();
        return;
      case 'clipboard':
      case 'emoji':
      case 'shortcuts':
      case 'cursor':
      case 'calculator':
      case 'dictionary':
      case 'modes':
        setActiveDrawer((prev) => (prev === id ? null : id));
        return;
      case 'theme':
        return;
    }
  };

  const applySuggestion = (word: string) => {
    playFeedback('space');
    if (previewOnly) return;
    if (suggestionResult.currentPrefix) {
      onReplaceBeforeCursor(suggestionResult.currentPrefix.length, word + ' ');
    } else {
      onInsertText(word + ' ');
    }
  };

  const filteredEmojis = useMemo(() => {
    const q = emojiSearch.trim().toLowerCase();
    if (q) {
      return EMOJI_CATALOG.filter(
        (e) => e.name.includes(q) || e.keywords.includes(q) || e.char.includes(q)
      );
    }
    if (emojiCategory === 'recent') {
      return recentEmojis.map((char) => ({ char, name: char, keywords: '', category: 'recent' as EmojiCategoryId }));
    }
    if (emojiCategory === 'frequent') {
      return Object.entries(emojiCounts)
        .sort((a, b) => b[1] - a[1])
        .slice(0, 36)
        .map(([char]) => ({ char, name: char, keywords: '', category: 'frequent' as EmojiCategoryId }));
    }
    if (emojiCategory === 'favorites') {
      return favoriteEmojis.map((char) => ({ char, name: char, keywords: '', category: 'favorites' as EmojiCategoryId }));
    }
    return EMOJI_CATALOG.filter((e) => e.category === emojiCategory);
  }, [emojiSearch, emojiCategory, recentEmojis, emojiCounts, favoriteEmojis]);

  const handleEmojiPick = (glyph: string) => {
    emitChar(glyph, false);
    setRecentEmojis((prev) => {
      const next = [glyph, ...prev.filter((c) => c !== glyph)].slice(0, 36);
      try { localStorage.setItem('kora_emoji_recent', JSON.stringify(next)); } catch { /* ignore */ }
      return next;
    });
    setEmojiCounts((prev) => {
      const next = { ...prev, [glyph]: (prev[glyph] || 0) + 1 };
      try { localStorage.setItem('kora_emoji_counts', JSON.stringify(next)); } catch { /* ignore */ }
      return next;
    });
  };

  const toggleFavoriteEmoji = (glyph: string) => {
    setFavoriteEmojis((prev) => {
      const next = prev.includes(glyph) ? prev.filter((c) => c !== glyph) : [glyph, ...prev].slice(0, 60);
      try { localStorage.setItem('kora_emoji_favs', JSON.stringify(next)); } catch { /* ignore */ }
      return next;
    });
  };

  const clearEmojiHistory = () => {
    setRecentEmojis([]);
    setEmojiCounts({});
    try {
      localStorage.removeItem('kora_emoji_recent');
      localStorage.removeItem('kora_emoji_counts');
    } catch { /* ignore */ }
  };

  const calcResult = useMemo(() => evaluateLocalMath(calcExpr), [calcExpr]);

  const keyBgAlpha = (hex: string, opacity: number) => {
    if (opacity <= 0.01) return 'transparent';
    if (opacity >= 0.99 || !hex.startsWith('#') || hex.length !== 7) return hex;
    const r = parseInt(hex.slice(1, 3), 16);
    const g = parseInt(hex.slice(3, 5), 16);
    const b = parseInt(hex.slice(5, 7), 16);
    return `rgba(${r}, ${g}, ${b}, ${opacity})`;
  };

  const hexLuminance = (hex: string): number => {
    if (!hex.startsWith('#') || hex.length !== 7) return 0.1;
    const ch = (s: string) => {
      const v = parseInt(s, 16) / 255;
      return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    };
    return 0.2126 * ch(hex.slice(1, 3)) + 0.7152 * ch(hex.slice(3, 5)) + 0.0722 * ch(hex.slice(5, 7));
  };

  const keyBgOn = theme.keyBgEnabled ?? true;
  const specOpacity = theme.specialKeyOpacity ?? Math.min(1, theme.keyOpacity + 0.06);
  const resolvedKeyBg = keyBgOn ? keyBgAlpha(theme.keyBg, theme.keyOpacity) : 'transparent';
  const resolvedSpecialBg = keyBgOn ? keyBgAlpha(theme.specialKeyBg, specOpacity) : 'transparent';
  const resolvedToolbarBg = theme.photo
    ? keyBgAlpha(theme.toolbarBg, 0.76)
    : theme.toolbarBg;
  const resolvedSuggestionBg = theme.photo
    ? keyBgAlpha(theme.suggestionBg, 0.72)
    : theme.suggestionBg;

  const autoTextIsDark = (() => {
    if (!theme.autoTextContrast) return null;
    const boardLum = hexLuminance(theme.boardBg);
    let backdropLum = boardLum;
    if (theme.photo) {
      const imgLum = 0.45 * theme.photo.brightness;
      const op = theme.photo.imageOpacity ?? 1;
      const withBoard = imgLum * op + boardLum * (1 - op);
      backdropLum = withBoard * (1 - theme.photo.scrimOpacity) + hexLuminance(theme.photo.scrimColor) * theme.photo.scrimOpacity;
    }
    const alpha = keyBgOn ? theme.keyOpacity : 0;
    const effLum = hexLuminance(theme.keyBg) * alpha + backdropLum * (1 - alpha);
    return effLum > 0.44;
  })();

  const effectiveKeyText =
    autoTextIsDark === null ? theme.keyText : autoTextIsDark ? '#111113' : '#FFFFFF';
  const effectiveSpecialText =
    autoTextIsDark === null ? theme.specialKeyText : autoTextIsDark ? '#27272A' : '#E4E4E7';
  const contrastOpacity = theme.textContrast ?? 1;

  const containerModeClass =
    effectiveMode === 'one_hand_left'
      ? 'w-[84%] mr-auto'
      : effectiveMode === 'one_hand_right'
      ? 'w-[84%] ml-auto'
      : effectiveMode === 'floating'
      ? 'w-[90%] max-w-[380px] mx-auto rounded-xl shadow-2xl border border-black/15 dark:border-white/15'
      : 'w-full';

  const rowHeightScale = effectiveMode === 'compact' ? 0.84 : 1;
  const totalKeyRows =
    (settings.showNumberRow && layer === 'alpha' && effectiveMode !== 'numpad' ? 1 : 0) +
    bodyRows.length +
    (effectiveMode === 'numpad' ? 0 : 1);
  const rowHeightPx = Math.max(
    36,
    Math.round(
      ((theme.boardHeightPx - 86) / Math.max(4, totalKeyRows)) * rowHeightScale
    )
  );

  const keyStyle = (isSpecial = false, isAccent = false): React.CSSProperties => ({
    backgroundColor: isAccent ? theme.accentBg : isSpecial ? resolvedSpecialBg : resolvedKeyBg,
    color: isAccent ? theme.accentText : isSpecial ? effectiveSpecialText : effectiveKeyText,
    opacity: isAccent ? 1 : Math.max(0.5, contrastOpacity),
    border:
      theme.keyBorderWidth > 0 && (keyBgOn || isAccent)
        ? `${theme.keyBorderWidth}px solid ${isAccent ? theme.accentBg : theme.keyBorderColor}`
        : 'none',
    borderRadius: `${theme.keyRadius}px`,
    fontSize: `${theme.fontSizePx}px`,
    height: `${rowHeightPx}px`,
    textShadow:
      theme.photo?.readabilityOverlay && !isAccent
        ? autoTextIsDark ?? !theme.isDark
          ? '0 1px 2px rgba(255,255,255,0.75)'
          : '0 1px 3px rgba(0,0,0,0.75)'
        : 'none',
  });

  const renderKey = (key: KeyDef, idx: number) => {
    const isShift = key.kind === 'shift';
    const isEnter = key.kind === 'enter';
    const isBackspace = key.kind === 'backspace';
    const isLayer = key.kind === 'layer';
    const isSpace = key.kind === 'space';
    const isSpecial = isShift || isBackspace || isLayer;
    const isShiftActive = isShift && shiftState !== 'off';
    const displayLabel =
      isEnter
        ? fieldMeta.enterLabel
        : shiftState !== 'off' && key.shiftLabel
        ? key.shiftLabel
        : key.label;

    return (
      <div
        key={`${key.code}-${idx}`}
        className="relative flex"
        style={{ flex: key.width ?? 1 }}
      >
        {altPopup && altPopup.keyCode === key.code && (
          <div
            className="absolute -top-12 left-1/2 z-30 flex -translate-x-1/2 items-center gap-0.5 rounded-lg border px-1 py-1 shadow-xl"
            style={{
              backgroundColor: theme.isDark ? '#1F1F24' : '#FFFFFF',
              borderColor: theme.keyBorderColor,
              color: theme.keyText,
            }}
          >
            {altPopup.chars.map((altChar) => (
              <button
                key={altChar}
                type="button"
                onClick={() => {
                  emitChar(altChar, false);
                  setAltPopup(null);
                }}
                className="flex h-9 min-w-[32px] items-center justify-center rounded-md px-1.5 text-[16px] font-medium hover:bg-black/10 dark:hover:bg-white/10"
              >
                {altChar}
              </button>
            ))}
            <button
              type="button"
              aria-label="Close alternates"
              onClick={() => setAltPopup(null)}
              className="flex h-9 w-7 items-center justify-center rounded-md opacity-60 hover:opacity-100"
            >
              <X className="h-3.5 w-3.5" />
            </button>
          </div>
        )}

        <button
          type="button"
          aria-label={key.ariaLabel || displayLabel}
          onPointerDown={() => handleCharPointerDown(key)}
          onPointerUp={() => handleCharPointerUp(key)}
          onPointerCancel={() => {
            if (longPressTimerRef.current) window.clearTimeout(longPressTimerRef.current);
            if (repeatTimerRef.current) window.clearTimeout(repeatTimerRef.current);
            if (repeatIntervalRef.current) window.clearInterval(repeatIntervalRef.current);
          }}
          style={keyStyle(isSpecial, isEnter || isShiftActive)}
          className="kora-key flex w-full items-center justify-center font-medium leading-none focus-visible:outline-2 focus-visible:outline-offset-1 focus-visible:outline-blue-500"
        >
          {isShift ? (
            <span className="relative flex flex-col items-center justify-center">
              <ArrowUpFromLine className="h-4 w-4" />
              {shiftState === 'caps' && (
                <span className="mt-0.5 h-[2px] w-3 rounded-full bg-current" />
              )}
            </span>
          ) : isBackspace ? (
            <Delete className="h-[18px] w-[18px]" />
          ) : isEnter ? (
            <span className="inline-flex items-center gap-1 text-[12px] font-semibold whitespace-nowrap">
              {inputType === 'search' ? (
                <Search className="h-4 w-4" />
              ) : inputType === 'multiline' ? (
                <CornerDownLeft className="h-4 w-4" />
              ) : (
                fieldMeta.enterLabel
              )}
            </span>
          ) : isLayer ? (
            <span className="text-[12px] font-semibold whitespace-nowrap">{displayLabel}</span>
          ) : isSpace ? (
            <span className="text-[12px] opacity-75">Space</span>
          ) : (
            <span className="relative flex h-full w-full items-center justify-center">
              <span>{displayLabel}</span>
              {key.alt && key.alt.length > 0 && (
                <span
                  aria-hidden="true"
                  className="pointer-events-none absolute right-1 top-0.5 text-[9px] font-normal opacity-45"
                >
                  {key.alt[0]}
                </span>
              )}
            </span>
          )}
        </button>
      </div>
    );
  };

  const renderDrawer = () => {
    if (!activeDrawer) return null;

    const panelBg = theme.isDark ? '#141418' : '#F6F6F4';
    const panelBorder = theme.isDark ? '#2A2A30' : '#DEDED8';
    const panelText = theme.isDark ? '#F4F4F5' : '#111113';
    const panelMuted = theme.isDark ? '#A1A1AA' : '#5A5A60';

    return (
      <div
        className="kora-panel-enter border-b px-3 py-2.5"
        style={{
          backgroundColor: panelBg,
          borderColor: panelBorder,
          color: panelText,
          minHeight: '196px',
          maxHeight: '232px',
          overflowY: 'auto',
        }}
      >
        <div className="mb-2 flex items-center justify-between gap-2">
          <span className="text-[13px] font-semibold capitalize">
            {activeDrawer === 'modes' ? 'Keyboard mode' : activeDrawer}
          </span>
          <div className="flex items-center gap-2">
            {activeDrawer === 'clipboard' && (
              <button
                type="button"
                onClick={() => {
                  setActiveDrawer(null);
                  onOpenFullClipboard();
                }}
                className="text-[12px] underline underline-offset-2 opacity-80 hover:opacity-100 whitespace-nowrap"
              >
                Open vault
              </button>
            )}
            <button
              type="button"
              aria-label="Close panel"
              onClick={() => setActiveDrawer(null)}
              className="flex h-7 w-7 items-center justify-center rounded-md hover:bg-black/10 dark:hover:bg-white/10"
            >
              <X className="h-4 w-4" />
            </button>
          </div>
        </div>

        {activeDrawer === 'clipboard' && (
          <div className="space-y-1.5">
            {clipboardEntries.length === 0 ? (
              <p className="py-6 text-center text-[13px]" style={{ color: panelMuted }}>
                No saved clips yet.
              </p>
            ) : (
              clipboardEntries.slice(0, 8).map((entry) => (
                <button
                  key={entry.id}
                  type="button"
                  onClick={() => {
                    onPasteClipboard(entry);
                    playFeedback('space');
                  }}
                  className="flex w-full items-center gap-2.5 rounded-md border px-2.5 py-2 text-left transition-colors hover:opacity-90"
                  style={{ borderColor: panelBorder, backgroundColor: theme.isDark ? '#1B1B20' : '#FFFFFF' }}
                >
                  {entry.kind === 'image' && entry.imageBlobKey && imageBlobCache[entry.imageBlobKey] ? (
                    <img
                      src={imageBlobCache[entry.imageBlobKey]}
                      alt={entry.title}
                      referrerPolicy="no-referrer"
                      className="h-9 w-9 shrink-0 rounded object-cover"
                    />
                  ) : (
                    <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded bg-black/5 text-[11px] font-mono dark:bg-white/10">
                      {entry.pinned ? <Pin className="h-3.5 w-3.5" /> : entry.category.slice(0, 3).toUpperCase()}
                    </span>
                  )}
                  <div className="min-w-0 flex-1">
                    <div className="truncate text-[12px] font-medium">{entry.title}</div>
                    <div className="truncate text-[12px]" style={{ color: panelMuted }}>
                      {entry.kind === 'image' ? `${entry.imageMime ?? 'image'} · ${entry.imageDimensions ?? 'local'}` : entry.content}
                    </div>
                  </div>
                </button>
              ))
            )}
          </div>
        )}

        {activeDrawer === 'emoji' && (
          <div className="space-y-2">
            <div className="flex flex-wrap items-center gap-1.5">
              <input
                type="search"
                value={emojiSearch}
                onChange={(e) => setEmojiSearch(e.target.value)}
                placeholder="Search 400+ emoji (e.g. nepal, love)…"
                className="min-w-[130px] flex-1 rounded-md border px-2.5 py-1.5 text-[12px] outline-none"
                style={{
                  borderColor: panelBorder,
                  backgroundColor: theme.isDark ? '#1E1E24' : '#FFFFFF',
                  color: panelText,
                }}
              />
              <div className="flex items-center gap-0.5">
                {SKIN_TONE_MODIFIERS.map((tone, i) => (
                  <button
                    key={tone || 'default'}
                    type="button"
                    aria-label={`Skin tone ${i}`}
                    onClick={() => setSkinTone(tone)}
                    className={`flex h-7 w-7 items-center justify-center rounded text-[13px] ${
                      skinTone === tone ? 'ring-1 ring-current' : 'opacity-70 hover:opacity-100'
                    }`}
                  >
                    {tone ? `✋${tone}` : '✋'}
                  </button>
                ))}
              </div>
              {(emojiCategory === 'recent' || emojiCategory === 'frequent') && (
                <button
                  type="button"
                  onClick={clearEmojiHistory}
                  className="rounded border px-2 py-1 text-[11px] opacity-80 hover:opacity-100"
                  style={{ borderColor: panelBorder }}
                >
                  Clear
                </button>
              )}
            </div>
            <div className="flex items-center gap-1 overflow-x-auto pb-0.5">
              {EMOJI_CATEGORIES.map((cat) => (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => {
                    setEmojiSearch('');
                    setEmojiCategory(cat.id);
                  }}
                  className={`rounded px-2 py-1 text-[11px] font-medium whitespace-nowrap ${
                    emojiCategory === cat.id && !emojiSearch ? 'bg-black/10 dark:bg-white/15' : 'opacity-65 hover:opacity-100'
                  }`}
                >
                  {cat.label}
                </button>
              ))}
            </div>
            {filteredEmojis.length === 0 ? (
              <p className="py-5 text-center text-[12px]" style={{ color: panelMuted }}>
                {emojiCategory === 'favorites'
                  ? 'Right-click any emoji to pin it to Favorites.'
                  : emojiCategory === 'recent'
                  ? 'Recently used emoji appear here.'
                  : 'No emoji match.'}
              </p>
            ) : (
              <div
                className={`grid gap-1 ${
                  emojiCategory === 'kaomoji' || emojiCategory === 'emoticons'
                    ? 'grid-cols-2 sm:grid-cols-3'
                    : 'grid-cols-8'
                }`}
              >
                {filteredEmojis.map((item) => {
                  const glyph = applyEmojiSkinTone(item, skinTone);
                  const isFav = favoriteEmojis.includes(glyph);
                  const wide = item.category === 'kaomoji' || item.category === 'emoticons';
                  return (
                    <button
                      key={`${item.category}-${item.char}-${item.name}`}
                      type="button"
                      title={`${item.name} (Right-click to favorite)`}
                      onClick={() => handleEmojiPick(glyph)}
                      onContextMenu={(e) => {
                        e.preventDefault();
                        toggleFavoriteEmoji(glyph);
                      }}
                      className={`flex h-9 items-center justify-center rounded hover:bg-black/10 dark:hover:bg-white/10 ${
                        wide ? 'px-2 text-[12px]' : 'text-[20px]'
                      } ${isFav ? 'ring-1 ring-current/40' : ''}`}
                    >
                      {glyph}
                    </button>
                  );
                })}
              </div>
            )}
          </div>
        )}

        {activeDrawer === 'shortcuts' && (
          <div className="grid grid-cols-1 gap-1.5 sm:grid-cols-2">
            {shortcuts.map((sc) => (
              <button
                key={sc.id}
                type="button"
                onClick={() => {
                  emitChar(sc.expansion, false);
                  setActiveDrawer(null);
                }}
                className="flex flex-col items-start rounded-md border px-2.5 py-2 text-left hover:opacity-90"
                style={{ borderColor: panelBorder, backgroundColor: theme.isDark ? '#1B1B20' : '#FFFFFF' }}
              >
                <span className="font-mono text-[12px] font-medium">{sc.trigger}</span>
                <span className="line-clamp-1 text-[12px]" style={{ color: panelMuted }}>
                  {sc.expansion}
                </span>
              </button>
            ))}
          </div>
        )}

        {activeDrawer === 'cursor' && (
          <div className="grid grid-cols-3 gap-2">
            <button
              type="button"
              onClick={onSelectAll}
              className="rounded-md border px-3 py-2.5 text-[12px] font-medium"
              style={{ borderColor: panelBorder }}
            >
              Select all
            </button>
            <button
              type="button"
              onClick={() => onMoveCursor(-1)}
              className="flex items-center justify-center rounded-md border py-2.5"
              style={{ borderColor: panelBorder }}
              aria-label="Move cursor up or left"
            >
              <ArrowUp className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={onCopySelection}
              className="rounded-md border px-3 py-2.5 text-[12px] font-medium"
              style={{ borderColor: panelBorder }}
            >
              Copy
            </button>
            <button
              type="button"
              onClick={() => onMoveCursor(-1)}
              className="flex items-center justify-center rounded-md border py-2.5"
              style={{ borderColor: panelBorder }}
              aria-label="Move cursor left"
            >
              <ArrowLeft className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => onMoveCursor(1)}
              className="flex items-center justify-center rounded-md border py-2.5"
              style={{ borderColor: panelBorder }}
              aria-label="Move cursor down or right"
            >
              <ArrowDown className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={() => onMoveCursor(1)}
              className="flex items-center justify-center rounded-md border py-2.5"
              style={{ borderColor: panelBorder }}
              aria-label="Move cursor right"
            >
              <ArrowRight className="h-4 w-4" />
            </button>
            <button
              type="button"
              onClick={onCutSelection}
              className="rounded-md border px-3 py-2.5 text-[12px] font-medium"
              style={{ borderColor: panelBorder }}
            >
              Cut
            </button>
            <button
              type="button"
              onClick={() => {
                if (clipboardEntries[0]) onPasteClipboard(clipboardEntries[0]);
              }}
              className="rounded-md border px-3 py-2.5 text-[12px] font-medium"
              style={{ borderColor: panelBorder }}
            >
              Paste latest
            </button>
            <button
              type="button"
              disabled={selectionEnd === selectionStart}
              onClick={onBackspace}
              className="rounded-md border px-3 py-2.5 text-[12px] font-medium disabled:opacity-40"
              style={{ borderColor: panelBorder }}
            >
              Delete sel.
            </button>
          </div>
        )}

        {activeDrawer === 'calculator' && (
          <div className="space-y-2">
            <div className="flex items-center gap-2">
              <input
                type="text"
                value={calcExpr}
                onChange={(e) => setCalcExpr(e.target.value)}
                placeholder="e.g. (1280 * 0.15) + 42"
                className="flex-1 rounded-md border px-2.5 py-2 font-mono text-[13px] outline-none"
                style={{
                  borderColor: panelBorder,
                  backgroundColor: theme.isDark ? '#1E1E24' : '#FFFFFF',
                  color: panelText,
                }}
              />
              <button
                type="button"
                disabled={!calcResult}
                onClick={() => {
                  if (calcResult) emitChar(calcResult, false);
                }}
                className="rounded-md px-3 py-2 text-[12px] font-semibold disabled:opacity-40"
                style={{ backgroundColor: theme.accentBg, color: theme.accentText }}
              >
                Insert {calcResult ?? ''}
              </button>
            </div>
            <div className="grid grid-cols-4 gap-1.5">
              {['7', '8', '9', '/', '4', '5', '6', '*', '1', '2', '3', '-', '0', '.', '(', ')'].map((tok) => (
                <button
                  key={tok}
                  type="button"
                  onClick={() => setCalcExpr((p) => p + tok)}
                  className="rounded border py-1.5 font-mono text-[13px] hover:bg-black/5 dark:hover:bg-white/10"
                  style={{ borderColor: panelBorder }}
                >
                  {tok}
                </button>
              ))}
              <button
                type="button"
                onClick={() => setCalcExpr((p) => p + '+')}
                className="rounded border py-1.5 font-mono text-[13px]"
                style={{ borderColor: panelBorder }}
              >
                +
              </button>
              <button
                type="button"
                onClick={() => setCalcExpr((p) => p.slice(0, -1))}
                className="rounded border py-1.5 text-[12px]"
                style={{ borderColor: panelBorder }}
              >
                Del
              </button>
              <button
                type="button"
                onClick={() => setCalcExpr('')}
                className="col-span-2 rounded border py-1.5 text-[12px]"
                style={{ borderColor: panelBorder }}
              >
                Clear
              </button>
            </div>
          </div>
        )}

        {activeDrawer === 'dictionary' && (
          <div className="space-y-2">
            <form
              onSubmit={(e) => {
                e.preventDefault();
                if (newWord.trim()) {
                  onAddPersonalWord(newWord.trim());
                  setNewWord('');
                }
              }}
              className="flex gap-2"
            >
              <input
                type="text"
                value={newWord}
                onChange={(e) => setNewWord(e.target.value)}
                placeholder="Add personal word (stored locally)"
                className="flex-1 rounded-md border px-2.5 py-1.5 text-[12px] outline-none"
                style={{
                  borderColor: panelBorder,
                  backgroundColor: theme.isDark ? '#1E1E24' : '#FFFFFF',
                  color: panelText,
                }}
              />
              <button
                type="submit"
                className="rounded-md px-3 py-1.5 text-[12px] font-semibold"
                style={{ backgroundColor: theme.accentBg, color: theme.accentText }}
              >
                Add
              </button>
            </form>
            <p className="text-[12px]" style={{ color: panelMuted }}>
              {personalDictionary.join(' · ')}
            </p>
          </div>
        )}

        {activeDrawer === 'modes' && (
          <div className="grid grid-cols-2 gap-1.5 sm:grid-cols-4">
            {MODE_OPTIONS.map((opt) => (
              <button
                key={opt.id}
                type="button"
                onClick={() => {
                  onModeChange(opt.id);
                  setActiveDrawer(null);
                }}
                className={`rounded-md border px-2.5 py-2 text-[12px] font-medium ${
                  settings.mode === opt.id ? 'ring-1 ring-current' : 'opacity-80 hover:opacity-100'
                }`}
                style={{ borderColor: panelBorder }}
              >
                {opt.label}
              </button>
            ))}
          </div>
        )}
      </div>
    );
  };

  return (
    <div
      className={`relative overflow-hidden transition-transform duration-150 ${containerModeClass}`}
      style={{ backgroundColor: theme.boardBg }}
    >
      {/* Photo background layer (kept 100% local) */}
      {theme.photo && (
        <>
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-0 bg-cover bg-center"
            style={{
              backgroundImage: `url("${theme.photo.sourceUrl}")`,
              backgroundPosition: `${50 + theme.photo.offsetX}% ${50 + theme.photo.offsetY}%`,
              transform: `scale(${theme.photo.zoom})`,
              opacity: theme.photo.imageOpacity ?? 1,
              filter: `brightness(${theme.photo.brightness}) contrast(${theme.photo.contrast ?? 1}) saturate(${theme.photo.saturation ?? 1}) blur(${theme.photo.blurPx}px)`,
            }}
          />
          <div
            aria-hidden="true"
            className="pointer-events-none absolute inset-0"
            style={{
              backgroundColor: theme.photo.scrimColor,
              opacity: theme.photo.scrimOpacity,
            }}
          />
        </>
      )}

      <div className="relative z-10 flex flex-col">
        {/* Return-to-standard bar for non-standard modes */}
        {effectiveMode !== 'standard' && inputType !== 'numeric' && (
          <div
            className="flex items-center justify-between border-b px-3 py-1 text-[11px]"
            style={{
              backgroundColor: resolvedToolbarBg,
              borderColor: theme.keyBorderColor,
              color: theme.specialKeyText,
            }}
          >
            <span>Mode: {MODE_OPTIONS.find((m) => m.id === effectiveMode)?.label}</span>
            <button
              type="button"
              onClick={() => onModeChange('standard')}
              className="font-medium underline underline-offset-2"
            >
              Standard width
            </button>
          </div>
        )}

        {/* Quick Toolbar */}
        <div
          className="flex items-center gap-0.5 overflow-x-auto border-b px-1.5 py-1"
          style={{
            backgroundColor: resolvedToolbarBg,
            borderColor: theme.keyBorderColor,
            color: theme.specialKeyText,
          }}
        >
          {activeToolbarActions.map((id) => {
            const Icon = TOOLBAR_ICONS[id];
            const isActive =
              activeDrawer === id ||
              (id === 'numrow' && settings.showNumberRow) ||
              (id === 'incognito' && incognitoActive);
            return (
              <button
                key={id}
                type="button"
                aria-label={id}
                title={id}
                onClick={() => toggleToolbarAction(id)}
                className="flex h-9 min-w-[38px] flex-1 items-center justify-center rounded-md transition-colors hover:opacity-100"
                style={{
                  backgroundColor: isActive ? theme.accentBg : 'transparent',
                  color: isActive ? theme.accentText : theme.specialKeyText,
                  opacity: isActive ? 1 : 0.8,
                }}
              >
                <Icon className="h-4 w-4" />
              </button>
            );
          })}
        </div>

        {/* Suggestion / Privacy Status Strip */}
        <div
          className="flex h-9 items-center justify-center border-b px-2"
          style={{
            backgroundColor: resolvedSuggestionBg,
            borderColor: theme.keyBorderColor,
            color: theme.keyText,
          }}
        >
          {scrubIndicator ? (
            <span className="text-[12px] font-medium opacity-90">{scrubIndicator}</span>
          ) : isPasswordField ? (
            <span className="text-[12px] opacity-75">
              Password mode
            </span>
          ) : incognitoActive ? (
            <span className="text-[12px] opacity-75">
              Incognito mode
            </span>
          ) : lastAutocorrect && onUndoAutocorrect ? (
            <div className="flex w-full items-center justify-between px-1 text-[12px]">
              <span className="truncate opacity-80">
                “{lastAutocorrect.original}” → “{lastAutocorrect.replacement}”
              </span>
              <button
                type="button"
                onClick={onUndoAutocorrect}
                className="font-semibold underline underline-offset-2 whitespace-nowrap"
              >
                Undo
              </button>
            </div>
          ) : (
            <div className="flex w-full items-center justify-around divide-x divide-black/10 dark:divide-white/10">
              {suggestionResult.words.map((word) => (
                <button
                  key={word}
                  type="button"
                  onClick={() => applySuggestion(word)}
                  className="flex-1 truncate px-2 py-1 text-[13px] font-medium opacity-90 hover:opacity-100"
                >
                  {word}
                </button>
              ))}
              {suggestionResult.words.length === 0 && (
                <span className="text-[11px] opacity-40">
                  {LANGUAGE_META[settings.activeLanguage].nativeName}
                </span>
              )}
            </div>
          )}
        </div>

        {/* Inline Toolbar Drawer */}
        {renderDrawer()}

        {/* Key Surface */}
        <div
          className="flex flex-col px-1.5 py-2"
          style={{ gap: `${theme.keyGapY}px` }}
        >
          {settings.showNumberRow && layer === 'alpha' && effectiveMode !== 'numpad' && (
            <div className="flex" style={{ gap: `${theme.keyGapX}px` }}>
              {NUMBER_ROW.map((k, idx) => renderKey(k, idx))}
            </div>
          )}

          {bodyRows.map((row, rowIdx) => {
            const isSplit = effectiveMode === 'split';
            const mid = Math.ceil(row.length / 2);
            const left = isSplit ? row.slice(0, mid) : row;
            const right = isSplit ? row.slice(mid) : [];

            return (
              <div
                key={rowIdx}
                className={`flex items-center ${rowIdx === 1 && row.length === 9 ? 'px-[4.5%]' : ''}`}
                style={{ gap: `${theme.keyGapX}px` }}
              >
                <div className="flex flex-1" style={{ gap: `${theme.keyGapX}px` }}>
                  {left.map((k, idx) => renderKey(k, idx))}
                </div>
                {isSplit && (
                  <>
                    <div className="w-6 shrink-0" aria-hidden="true" />
                    <div className="flex flex-1" style={{ gap: `${theme.keyGapX}px` }}>
                      {right.map((k, idx) => renderKey(k, idx + mid))}
                    </div>
                  </>
                )}
              </div>
            );
          })}

          {/* Bottom Row */}
          {effectiveMode !== 'numpad' && (
            <div className="flex items-center" style={{ gap: `${theme.keyGapX}px` }}>
              <button
                type="button"
                onClick={() => {
                  playFeedback('mod');
                  setLayer((prev) => (prev === 'alpha' ? 'num' : 'alpha'));
                }}
                style={{ ...keyStyle(true), flex: 1.3 }}
                className="kora-key flex items-center justify-center text-[12px] font-semibold"
              >
                {layer === 'alpha' ? '?123' : 'ABC'}
              </button>

              {inputType === 'email' ? (
                <button
                  type="button"
                  onClick={() => emitChar('@', false)}
                  style={{ ...keyStyle(true), flex: 0.9 }}
                  className="kora-key flex items-center justify-center font-medium"
                >
                  @
                </button>
              ) : inputType === 'url' ? (
                <button
                  type="button"
                  onClick={() => emitChar('/', false)}
                  style={{ ...keyStyle(true), flex: 0.9 }}
                  className="kora-key flex items-center justify-center font-medium"
                >
                  /
                </button>
              ) : (
                <button
                  type="button"
                  aria-label="Switch language"
                  onClick={cycleLanguage}
                  style={{ ...keyStyle(true), flex: 0.9 }}
                  className="kora-key flex items-center justify-center"
                >
                  <Globe className="h-4 w-4" />
                </button>
              )}

              <button
                type="button"
                onClick={() => emitChar(settings.activeLanguage === 'en_US' ? ',' : '।', true)}
                style={{ ...keyStyle(false), flex: 0.8 }}
                className="kora-key flex items-center justify-center font-medium"
              >
                {settings.activeLanguage === 'en_US' ? ',' : '।'}
              </button>

              {/* Spacebar with pointer cursor scrubbing */}
              <button
                type="button"
                aria-label="Spacebar — drag left or right to move cursor"
                onPointerDown={handleSpacePointerDown}
                onPointerMove={handleSpacePointerMove}
                onPointerUp={handleSpacePointerUp}
                style={{ ...keyStyle(false), flex: 3.4 }}
                className="kora-key flex cursor-ew-resize items-center justify-center text-[12px] font-medium"
              >
                {LANGUAGE_META[settings.activeLanguage].nativeName}
              </button>

              {inputType === 'email' || inputType === 'url' ? (
                <button
                  type="button"
                  onClick={() => emitChar('.com', false)}
                  style={{ ...keyStyle(true), flex: 1.1 }}
                  className="kora-key flex items-center justify-center text-[12px] font-semibold"
                >
                  .com
                </button>
              ) : (
                <button
                  type="button"
                  onClick={() => emitChar('.', true)}
                  style={{ ...keyStyle(false), flex: 0.8 }}
                  className="kora-key flex items-center justify-center font-medium"
                >
                  .
                </button>
              )}

              {renderKey(
                { code: 'ENTER', label: fieldMeta.enterLabel, kind: 'enter', width: 1.45 },
                99
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
