import type { InputFieldType, LanguageId } from '../types';

export interface KeyDef {
  code: string;
  label: string;
  shiftLabel?: string;
  alt?: string[];
  width?: number; // flex weight (default 1)
  kind?: 'char' | 'shift' | 'backspace' | 'layer' | 'space' | 'enter' | 'emoji' | 'lang';
  ariaLabel?: string;
}

export const NUMBER_ROW: KeyDef[] = [
  { code: '1', label: '1', alt: ['¹', '½', '⅓'] },
  { code: '2', label: '2', alt: ['²', '⅔'] },
  { code: '3', label: '3', alt: ['³', '¾'] },
  { code: '4', label: '4', alt: ['⁴', '¼'] },
  { code: '5', label: '5', alt: ['⁵'] },
  { code: '6', label: '6', alt: ['⁶'] },
  { code: '7', label: '7', alt: ['⁷'] },
  { code: '8', label: '8', alt: ['⁸'] },
  { code: '9', label: '9', alt: ['⁹'] },
  { code: '0', label: '0', alt: ['⁰', '°'] },
];

export const EN_ALPHA_ROWS: KeyDef[][] = [
  [
    { code: 'q', label: 'q', shiftLabel: 'Q', alt: ['1'] },
    { code: 'w', label: 'w', shiftLabel: 'W', alt: ['2'] },
    { code: 'e', label: 'e', shiftLabel: 'E', alt: ['3', 'è', 'é', 'ê', 'ë'] },
    { code: 'r', label: 'r', shiftLabel: 'R', alt: ['4'] },
    { code: 't', label: 't', shiftLabel: 'T', alt: ['5', 'þ'] },
    { code: 'y', label: 'y', shiftLabel: 'Y', alt: ['6', 'ý', 'ÿ'] },
    { code: 'u', label: 'u', shiftLabel: 'U', alt: ['7', 'ù', 'ú', 'û', 'ü'] },
    { code: 'i', label: 'i', shiftLabel: 'I', alt: ['8', 'ì', 'í', 'î', 'ï'] },
    { code: 'o', label: 'o', shiftLabel: 'O', alt: ['9', 'ò', 'ó', 'ô', 'ö', 'õ'] },
    { code: 'p', label: 'p', shiftLabel: 'P', alt: ['0'] },
  ],
  [
    { code: 'a', label: 'a', shiftLabel: 'A', alt: ['à', 'á', 'â', 'ä', 'ã', '@'] },
    { code: 's', label: 's', shiftLabel: 'S', alt: ['ß', 'š', '$'] },
    { code: 'd', label: 'd', shiftLabel: 'D', alt: ['ð'] },
    { code: 'f', label: 'f', shiftLabel: 'F' },
    { code: 'g', label: 'g', shiftLabel: 'G' },
    { code: 'h', label: 'h', shiftLabel: 'H' },
    { code: 'j', label: 'j', shiftLabel: 'J' },
    { code: 'k', label: 'k', shiftLabel: 'K' },
    { code: 'l', label: 'l', shiftLabel: 'L' },
  ],
  [
    { code: 'SHIFT', label: 'Shift', kind: 'shift', width: 1.45, ariaLabel: 'Shift' },
    { code: 'z', label: 'z', shiftLabel: 'Z', alt: ['ž'] },
    { code: 'x', label: 'x', shiftLabel: 'X' },
    { code: 'c', label: 'c', shiftLabel: 'C', alt: ['ç', 'ć'] },
    { code: 'v', label: 'v', shiftLabel: 'V' },
    { code: 'b', label: 'b', shiftLabel: 'B' },
    { code: 'n', label: 'n', shiftLabel: 'N', alt: ['ñ', 'ń'] },
    { code: 'm', label: 'm', shiftLabel: 'M' },
    { code: 'BACKSPACE', label: 'Delete', kind: 'backspace', width: 1.45, ariaLabel: 'Backspace' },
  ],
];

// Hindi Devanagari compact InScript-inspired layout
export const HI_ALPHA_ROWS: KeyDef[][] = [
  [
    { code: 'ौ', label: 'ौ', shiftLabel: 'औ', alt: ['१'] },
    { code: 'ै', label: 'ै', shiftLabel: 'ऐ', alt: ['२'] },
    { code: 'ा', label: 'ा', shiftLabel: 'आ', alt: ['३'] },
    { code: 'ी', label: 'ी', shiftLabel: 'ई', alt: ['४'] },
    { code: 'ू', label: 'ू', shiftLabel: 'ऊ', alt: ['५'] },
    { code: 'ब', label: 'ब', shiftLabel: 'भ', alt: ['६'] },
    { code: 'ह', label: 'ह', shiftLabel: 'ङ', alt: ['७'] },
    { code: 'ग', label: 'ग', shiftLabel: 'घ', alt: ['८'] },
    { code: 'द', label: 'द', shiftLabel: 'ध', alt: ['९'] },
    { code: 'ज', label: 'ज', shiftLabel: 'झ', alt: ['०'] },
  ],
  [
    { code: 'ो', label: 'ो', shiftLabel: 'ओ' },
    { code: 'े', label: 'े', shiftLabel: 'ए' },
    { code: '्', label: '्', shiftLabel: 'अ' },
    { code: 'ि', label: 'ि', shiftLabel: 'इ' },
    { code: 'ु', label: 'ु', shiftLabel: 'उ' },
    { code: 'प', label: 'प', shiftLabel: 'फ' },
    { code: 'र', label: 'र', shiftLabel: 'ऋ' },
    { code: 'क', label: 'क', shiftLabel: 'ख' },
    { code: 'त', label: 'त', shiftLabel: 'थ' },
    { code: 'च', label: 'च', shiftLabel: 'छ' },
  ],
  [
    { code: 'SHIFT', label: 'Shift', kind: 'shift', width: 1.35, ariaLabel: 'Alternate vowels & aspirates' },
    { code: 'ं', label: 'ं', shiftLabel: 'ँ', alt: ['ः'] },
    { code: 'म', label: 'म', shiftLabel: 'ण' },
    { code: 'न', label: 'न', shiftLabel: 'ञ' },
    { code: 'व', label: 'व', shiftLabel: 'ळ' },
    { code: 'ल', label: 'ल', shiftLabel: 'श' },
    { code: 'स', label: 'स', shiftLabel: 'ष' },
    { code: 'य', label: 'य', shiftLabel: 'ट', alt: ['ड', 'ढ', 'ठ'] },
    { code: 'BACKSPACE', label: 'Delete', kind: 'backspace', width: 1.35, ariaLabel: 'Backspace' },
  ],
];

// Nepali Devanagari compact layout (adds direct पurna viram ।, ट/ड/ठ/ढ alternates, Nepali digits)
export const NE_ALPHA_ROWS: KeyDef[][] = [
  [
    { code: 'ट', label: 'ट', shiftLabel: 'ठ', alt: ['१'] },
    { code: 'ौ', label: 'ौ', shiftLabel: 'औ', alt: ['२'] },
    { code: 'े', label: 'े', shiftLabel: 'ए', alt: ['३'] },
    { code: 'र', label: 'र', shiftLabel: 'ऋ', alt: ['४'] },
    { code: 'त', label: 'त', shiftLabel: 'थ', alt: ['५'] },
    { code: 'य', label: 'य', shiftLabel: 'ऐ', alt: ['६'] },
    { code: 'ु', label: 'ु', shiftLabel: 'उ', alt: ['७'] },
    { code: 'ि', label: 'ि', shiftLabel: 'इ', alt: ['८'] },
    { code: 'ो', label: 'ो', shiftLabel: 'ओ', alt: ['९'] },
    { code: 'प', label: 'प', shiftLabel: 'फ', alt: ['०'] },
  ],
  [
    { code: 'ा', label: 'ा', shiftLabel: 'आ' },
    { code: 'स', label: 'स', shiftLabel: 'श', alt: ['ष'] },
    { code: 'द', label: 'द', shiftLabel: 'ध', alt: ['ड', 'ढ'] },
    { code: '्', label: '्', shiftLabel: 'अ' },
    { code: 'ग', label: 'ग', shiftLabel: 'घ' },
    { code: 'ह', label: 'ह', shiftLabel: 'ः' },
    { code: 'ज', label: 'ज', shiftLabel: 'झ' },
    { code: 'क', label: 'क', shiftLabel: 'ख' },
    { code: 'ल', label: 'ल', shiftLabel: 'ळ' },
    { code: 'ी', label: 'ी', shiftLabel: 'ई' },
  ],
  [
    { code: 'SHIFT', label: 'Shift', kind: 'shift', width: 1.35, ariaLabel: 'Alternate Nepali characters' },
    { code: 'ं', label: 'ं', shiftLabel: 'ँ' },
    { code: 'ू', label: 'ू', shiftLabel: 'ऊ' },
    { code: 'च', label: 'च', shiftLabel: 'छ' },
    { code: 'व', label: 'व', shiftLabel: 'भ' },
    { code: 'ब', label: 'ब', shiftLabel: 'भ' },
    { code: 'न', label: 'न', shiftLabel: 'ण', alt: ['ङ', 'ञ'] },
    { code: 'म', label: 'म', shiftLabel: 'ज्ञ', alt: ['क्ष', 'त्र'] },
    { code: 'BACKSPACE', label: 'Delete', kind: 'backspace', width: 1.35, ariaLabel: 'Backspace' },
  ],
];

export const NUM_LAYER_ROWS: KeyDef[][] = [
  NUMBER_ROW,
  [
    { code: '@', label: '@' },
    { code: '#', label: '#' },
    { code: '$', label: '$', alt: ['€', '£', '¥', '₹', 'रू'] },
    { code: '_', label: '_' },
    { code: '&', label: '&' },
    { code: '-', label: '-', alt: ['–', '—'] },
    { code: '+', label: '+' },
    { code: '(', label: '(' },
    { code: ')', label: ')' },
    { code: '/', label: '/' },
  ],
  [
    { code: 'LAYER_SYM', label: '=\\<', kind: 'layer', width: 1.45, ariaLabel: 'More symbols' },
    { code: '*', label: '*' },
    { code: '"', label: '"', alt: ['“', '”'] },
    { code: "'", label: "'", alt: ['‘', '’'] },
    { code: ':', label: ':' },
    { code: ';', label: ';' },
    { code: '!', label: '!', alt: ['¡'] },
    { code: '?', label: '?', alt: ['¿'] },
    { code: 'BACKSPACE', label: 'Delete', kind: 'backspace', width: 1.45, ariaLabel: 'Backspace' },
  ],
];

export const SYM_LAYER_ROWS: KeyDef[][] = [
  [
    { code: '~', label: '~' },
    { code: '`', label: '`' },
    { code: '|', label: '|' },
    { code: '•', label: '•' },
    { code: '√', label: '√' },
    { code: 'π', label: 'π' },
    { code: '÷', label: '÷' },
    { code: '×', label: '×' },
    { code: '¶', label: '¶' },
    { code: 'Δ', label: 'Δ' },
  ],
  [
    { code: '£', label: '£' },
    { code: '¢', label: '¢' },
    { code: '€', label: '€' },
    { code: '¥', label: '¥' },
    { code: '₹', label: '₹' },
    { code: '^', label: '^' },
    { code: '°', label: '°' },
    { code: '=', label: '=' },
    { code: '{', label: '{' },
    { code: '}', label: '}' },
  ],
  [
    { code: 'LAYER_NUM', label: '?123', kind: 'layer', width: 1.45, ariaLabel: 'Numbers' },
    { code: '\\', label: '\\' },
    { code: '©', label: '©' },
    { code: '®', label: '®' },
    { code: '™', label: '™' },
    { code: '%', label: '%' },
    { code: '[', label: '[' },
    { code: ']', label: ']' },
    { code: 'BACKSPACE', label: 'Delete', kind: 'backspace', width: 1.45, ariaLabel: 'Backspace' },
  ],
];

export const NUMPAD_ROWS: KeyDef[][] = [
  [
    { code: '1', label: '1' },
    { code: '2', label: '2' },
    { code: '3', label: '3' },
    { code: '-', label: '-' },
  ],
  [
    { code: '4', label: '4' },
    { code: '5', label: '5' },
    { code: '6', label: '6' },
    { code: ' ', label: 'Space', kind: 'space' },
  ],
  [
    { code: '7', label: '7' },
    { code: '8', label: '8' },
    { code: '9', label: '9' },
    { code: 'BACKSPACE', label: 'Delete', kind: 'backspace' },
  ],
  [
    { code: '*', label: '*' },
    { code: '0', label: '0', alt: ['+'] },
    { code: '.', label: '.' },
    { code: 'ENTER', label: 'Done', kind: 'enter' },
  ],
];

export const LANGUAGE_META: Record<
  LanguageId,
  { name: string; nativeName: string; short: string; layoutNote: string }
> = {
  en_US: {
    name: 'English',
    nativeName: 'English',
    short: 'EN',
    layoutNote: 'QWERTY · Permissive SCOWL target',
  },
  hi_IN: {
    name: 'Hindi',
    nativeName: 'हिन्दी',
    short: 'हिन्दी',
    layoutNote: 'Devanagari InScript · Compact starter wordlist',
  },
  ne_NP: {
    name: 'Nepali',
    nativeName: 'नेपाली',
    short: 'नेपाली',
    layoutNote: 'Devanagari Nepali · Compact starter wordlist',
  },
};

export const INPUT_TYPE_META: Record<
  InputFieldType,
  {
    label: string;
    placeholder: string;
    enterLabel: string;
    acceptsImages: boolean;
    isSensitive: boolean;
    htmlType: string;
    hint: string;
  }
> = {
  rich_chat: {
    label: 'Rich Chat',
    placeholder: 'Type a message or paste a screenshot…',
    enterLabel: 'Send',
    acceptsImages: true,
    isSensitive: false,
    htmlType: 'text',
    hint: 'Supports commitContent() image insertion (PNG, JPEG, WebP).',
  },
  text: {
    label: 'Standard Text',
    placeholder: 'Write a quick note…',
    enterLabel: 'Done',
    acceptsImages: false,
    isSensitive: false,
    htmlType: 'text',
    hint: 'Plain EditorInfo text field. Images use fallback share flow.',
  },
  email: {
    label: 'Email',
    placeholder: 'name@example.org',
    enterLabel: 'Next',
    acceptsImages: false,
    isSensitive: false,
    htmlType: 'email',
    hint: 'Quick @ and .com keys on bottom row; auto-capitalization off.',
  },
  url: {
    label: 'URL',
    placeholder: 'https://example.org/docs',
    enterLabel: 'Go',
    acceptsImages: false,
    isSensitive: false,
    htmlType: 'url',
    hint: 'Quick / and .com keys; autocorrect disabled.',
  },
  search: {
    label: 'Search',
    placeholder: 'Search local items…',
    enterLabel: 'Search',
    acceptsImages: false,
    isSensitive: false,
    htmlType: 'search',
    hint: 'Adapts action key to Search.',
  },
  numeric: {
    label: 'Numeric',
    placeholder: '000000',
    enterLabel: 'Done',
    acceptsImages: false,
    isSensitive: false,
    htmlType: 'tel',
    hint: 'Switches automatically to compact number keypad.',
  },
  password: {
    label: 'Password',
    placeholder: 'Enter password',
    enterLabel: 'Done',
    acceptsImages: false,
    isSensitive: true,
    htmlType: 'password',
    hint: 'Suggestions, autocorrect, word learning, and clipboard capture disabled.',
  },
  multiline: {
    label: 'Multi-line Note',
    placeholder: 'Start writing across multiple lines…',
    enterLabel: 'Return',
    acceptsImages: false,
    isSensitive: false,
    htmlType: 'text',
    hint: 'Enter inserts a newline instead of submitting.',
  },
};

// Compact offline starter dictionaries (permissive clean-room demo seed)
export const OFFLINE_WORDLISTS: Record<LanguageId, string[]> = {
  en_US: [
    'the', 'this', 'that', 'with', 'from', 'have', 'will', 'would', 'about', 'there',
    'their', 'which', 'when', 'where', 'please', 'thanks', 'thank', 'hello', 'morning',
    'afternoon', 'evening', 'tomorrow', 'today', 'meeting', 'message', 'notes', 'privacy',
    'private', 'offline', 'keyboard', 'android', 'clipboard', 'pinned', 'theme', 'photo',
    'custom', 'settings', 'security', 'encrypt', 'encrypted', 'local', 'storage', 'device',
    'screen', 'screenshot', 'image', 'paste', 'insert', 'share', 'folder', 'search', 'delete',
    'clear', 'history', 'shortcut', 'shortcuts', 'dictionary', 'language', 'sound', 'haptic',
    'subtle', 'minimal', 'black', 'white', 'charcoal', 'monochrome', 'compact', 'floating',
    'split', 'cursor', 'control', 'enter', 'space', 'email', 'address', 'project', 'design',
    'update', 'working', 'ready', 'quick', 'smooth', 'fast', 'clean', 'simple', 'strong',
    'before', 'after', 'Friday', 'Monday', 'week', 'time', 'minutes', 'hours', 'support',
  ],
  hi_IN: [
    'नमस्ते', 'धन्यवाद', 'कृपया', 'कैसे', 'ठीक', 'अच्छा', 'बहुत', 'समय', 'आज', 'कल',
    'सुबह', 'शाम', 'बात', 'काम', 'संदेश', 'भाषा', 'कीबोर्ड', 'गोपनीयता', 'सुरक्षा', 'स्थानीय',
    'फ़ोटो', 'क्लिपबोर्ड', 'सहेजें', 'खोजें', 'हटाएँ', 'पिन', 'नया', 'अपडेट', 'मित्र', 'परिवार',
  ],
  ne_NP: [
    'नमस्ते', 'धन्यवाद', 'कृपया', 'सन्चै', 'ठीक', 'राम्रो', 'धेरै', 'समय', 'आज', 'भोलि',
    'बिहान', 'बेलुका', 'भेटौँ', 'काम', 'सन्देश', 'भाषा', 'किबोर्ड', 'गोपनीयता', 'सुरक्षा', 'स्थानीय',
    'फोटो', 'क्लिपबोर्ड', 'खोज्नुहोस्', 'हटाउनुहोस्', 'पिन', 'नयाँ', 'साथी', 'परिवार', 'काठमाडौँ', 'नेपाल',
  ],
};

export const OFFLINE_BIGRAMS: Record<string, string[]> = {
  hello: ['there', 'everyone', 'team'],
  thank: ['you', 'so', 'for'],
  thanks: ['for', 'again', 'everyone'],
  good: ['morning', 'afternoon', 'evening'],
  please: ['share', 'send', 'confirm'],
  see: ['you', 'tomorrow', 'soon'],
  on: ['my', 'the', 'device'],
  my: ['way', 'notes', 'device'],
  local: ['storage', 'clipboard', 'only'],
  privacy: ['first', 'controls', 'settings'],
  नमस्ते: ['धन्यवाद', 'सन्चै', 'कैसे'],
  आज: ['बिहान', 'शाम', 'सुबह'],
};

export function computeSuggestions(
  language: LanguageId,
  textBeforeCursor: string,
  personalWords: string[]
): { words: string[]; currentPrefix: string; isCorrection: boolean } {
  const combined = Array.from(new Set([...personalWords, ...OFFLINE_WORDLISTS[language]]));
  const match = textBeforeCursor.match(/([\p{L}\p{M}]+)$/u);

  if (!match) {
    // Check previous word for next-word prediction
    const prevMatch = textBeforeCursor.trimEnd().match(/([\p{L}\p{M}]+)$/u);
    if (prevMatch) {
      const prev = prevMatch[1].toLowerCase();
      const next = OFFLINE_BIGRAMS[prev] || OFFLINE_BIGRAMS[prevMatch[1]];
      if (next) return { words: next.slice(0, 3), currentPrefix: '', isCorrection: false };
    }
    return {
      words:
        language === 'en_US'
          ? ['Hello', 'Thanks', 'Please']
          : language === 'hi_IN'
          ? ['नमस्ते', 'धन्यवाद', 'कृपया']
          : ['नमस्ते', 'धन्यवाद', 'सन्चै'],
      currentPrefix: '',
      isCorrection: false,
    };
  }

  const prefix = match[1];
  const lowerPrefix = prefix.toLowerCase();

  const starts = combined.filter(
    (w) => w.toLowerCase().startsWith(lowerPrefix) && w.toLowerCase() !== lowerPrefix
  );

  if (starts.length >= 2) {
    return { words: starts.slice(0, 3), currentPrefix: prefix, isCorrection: false };
  }

  // Simple Levenshtein-1 fallback for basic offline spelling suggestion
  const near = combined.filter((w) => {
    const lw = w.toLowerCase();
    if (Math.abs(lw.length - lowerPrefix.length) > 1 || lw === lowerPrefix) return false;
    return editDistance(lw, lowerPrefix) === 1;
  });

  const merged = Array.from(new Set([...starts, ...near]));
  if (merged.length > 0) {
    return {
      words: merged.slice(0, 3),
      currentPrefix: prefix,
      isCorrection: starts.length === 0 && near.length > 0,
    };
  }

  return { words: [prefix], currentPrefix: prefix, isCorrection: false };
}

function editDistance(a: string, b: string): number {
  const m = a.length;
  const n = b.length;
  if (Math.abs(m - n) > 1) return 2;
  let diffs = 0;
  let i = 0;
  let j = 0;
  while (i < m && j < n) {
    if (a[i] !== b[j]) {
      diffs++;
      if (diffs > 1) return 2;
      if (m > n) i++;
      else if (n > m) j++;
      else {
        i++;
        j++;
      }
    } else {
      i++;
      j++;
    }
  }
  return diffs + (m - i) + (n - j);
}

export interface EmojiItem {
  char: string;
  name: string;
  category: 'Smileys' | 'Gestures' | 'Objects' | 'Nature' | 'Symbols';
  skinToneSupport?: boolean;
}

export const SKIN_TONES = ['', '🏻', '🏼', '🏽', '🏾', '🏿'];

export const EMOJI_DATA: EmojiItem[] = [
  { char: '😀', name: 'grin happy smile', category: 'Smileys' },
  { char: '😊', name: 'warm smile blush', category: 'Smileys' },
  { char: '🙂', name: 'slight smile', category: 'Smileys' },
  { char: '😉', name: 'wink', category: 'Smileys' },
  { char: '😌', name: 'calm relieved', category: 'Smileys' },
  { char: '😎', name: 'cool sunglasses', category: 'Smileys' },
  { char: '🤔', name: 'thinking', category: 'Smileys' },
  { char: '😅', name: 'sweat smile', category: 'Smileys' },
  { char: '😂', name: 'laugh joy', category: 'Smileys' },
  { char: '🥹', name: 'touched grateful', category: 'Smileys' },
  { char: '😐', name: 'neutral', category: 'Smileys' },
  { char: '😮', name: 'surprised', category: 'Smileys' },
  { char: '👍', name: 'thumbs up ok yes', category: 'Gestures', skinToneSupport: true },
  { char: '👎', name: 'thumbs down no', category: 'Gestures', skinToneSupport: true },
  { char: '👏', name: 'clap applause', category: 'Gestures', skinToneSupport: true },
  { char: '🙏', name: 'namaste please thanks pray', category: 'Gestures', skinToneSupport: true },
  { char: '👋', name: 'wave hello bye', category: 'Gestures', skinToneSupport: true },
  { char: '🤝', name: 'handshake agree', category: 'Gestures' },
  { char: '✌️', name: 'peace victory', category: 'Gestures', skinToneSupport: true },
  { char: '👌', name: 'ok perfect', category: 'Gestures', skinToneSupport: true },
  { char: '✍️', name: 'writing note', category: 'Gestures', skinToneSupport: true },
  { char: '⌨️', name: 'keyboard typing', category: 'Objects' },
  { char: '📱', name: 'phone mobile android', category: 'Objects' },
  { char: '📋', name: 'clipboard copy paste', category: 'Objects' },
  { char: '📌', name: 'pin save', category: 'Objects' },
  { char: '🔒', name: 'lock privacy secure', category: 'Objects' },
  { char: '🔑', name: 'key encrypt', category: 'Objects' },
  { char: '📷', name: 'camera photo screenshot', category: 'Objects' },
  { char: '📎', name: 'paperclip attach', category: 'Objects' },
  { char: '🗂️', name: 'folder organize', category: 'Objects' },
  { char: '☕', name: 'coffee', category: 'Objects' },
  { char: '⛰️', name: 'mountain nepal himalaya', category: 'Nature' },
  { char: '🌿', name: 'leaf plant nature', category: 'Nature' },
  { char: '☀️', name: 'sun morning', category: 'Nature' },
  { char: '🌙', name: 'moon night', category: 'Nature' },
  { char: '🌧️', name: 'rain cloud', category: 'Nature' },
  { char: '🔥', name: 'fire hot', category: 'Nature' },
  { char: '✅', name: 'check done complete', category: 'Symbols' },
  { char: '⚠️', name: 'warning alert', category: 'Symbols' },
  { char: '→', name: 'arrow right', category: 'Symbols' },
  { char: '·', name: 'middle dot separator', category: 'Symbols' },
  { char: '।', name: 'purna viram danda nepali hindi', category: 'Symbols' },
  { char: '—', name: 'em dash', category: 'Symbols' },
  { char: '₹', name: 'rupee currency', category: 'Symbols' },
];

export const KAOMOJI_LIST = [
  '(•_•)',
  '(^‿^)',
  '¯\\_(ツ)_/¯',
  '(¬_¬)',
  '(╯°□°)╯',
  '✓',
];
