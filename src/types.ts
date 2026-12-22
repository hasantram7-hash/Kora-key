export type AppRoute = 'studio' | 'themes' | 'clipboard' | 'settings';

export type ShellAppearance = 'light' | 'dark';

export type LanguageId = 'en_US' | 'hi_IN' | 'ne_NP';

export type ShiftState = 'off' | 'once' | 'caps';

export type KeyboardLayer = 'alpha' | 'num' | 'sym';

export type KeyboardMode =
  | 'standard'
  | 'one_hand_left'
  | 'one_hand_right'
  | 'floating'
  | 'split'
  | 'compact'
  | 'numpad';

export type InputFieldType =
  | 'text'
  | 'email'
  | 'url'
  | 'numeric'
  | 'search'
  | 'password'
  | 'rich_chat'
  | 'multiline';

export type SoundProfile =
  | 'soft'
  | 'mechanical'
  | 'bubble'
  | 'digital'
  | 'typewriter'
  | 'silent';

export type ToolbarActionId =
  | 'clipboard'
  | 'emoji'
  | 'shortcuts'
  | 'theme'
  | 'numrow'
  | 'cursor'
  | 'calculator'
  | 'dictionary'
  | 'modes'
  | 'incognito'
  | 'settings';

export interface PhotoBackgroundConfig {
  id: string;
  label: string;
  sourceUrl: string; // Local bundled asset URL or IndexedDB blob data URL
  isCustomUpload?: boolean;
  zoom: number; // 1.0 - 2.2
  offsetX: number; // -50 to 50 (%)
  offsetY: number; // -50 to 50 (%)
  brightness: number; // 0.3 - 1.5
  contrast?: number; // 0.5 - 1.8
  saturation?: number; // 0 - 1.8
  imageOpacity?: number; // 0.1 - 1
  blurPx: number; // 0 - 20
  scrimOpacity: number; // 0 - 0.85
  scrimColor: '#000000' | '#ffffff';
  readabilityOverlay: boolean;
}

export interface KeyboardTheme {
  id: string;
  name: string;
  isPreset: boolean;
  isDark: boolean;
  boardBg: string;
  keyBg: string;
  keyText: string;
  specialKeyBg: string;
  specialKeyText: string;
  accentBg: string;
  accentText: string;
  keyBorderColor: string;
  keyBorderWidth: number; // 0 - 2
  keyRadius: number; // 0 - 18
  keyGapX: number; // 2 - 10
  keyGapY: number; // 4 - 14
  boardHeightPx: number; // 210 - 340
  fontSizePx: number; // 13 - 22
  keyOpacity: number; // 0 - 1
  keyBgEnabled?: boolean;
  specialKeyOpacity?: number; // 0 - 1
  autoTextContrast?: boolean;
  textContrast?: number; // 0.5 - 1
  toolbarBg: string;
  suggestionBg: string;
  pressedBg: string;
  popupBg?: string;
  popupText?: string;
  photo: PhotoBackgroundConfig | null;
}

export type ClipboardCategory = 'text' | 'link' | 'email' | 'address' | 'snippet' | 'image';

export interface ClipboardFolder {
  id: string;
  name: string;
}

export interface ClipboardEntry {
  id: string;
  kind: 'text' | 'image';
  content: string; // plain text or caption for images
  title: string;
  category: ClipboardCategory;
  pinned: boolean;
  pinOrder: number;
  favorite: boolean;
  folderId: string | null;
  createdAt: number;
  expiresAt: number | null; // null for pinned or never-expire
  encrypted?: boolean;
  encryptedPayload?: string; // base64 AES-GCM payload stored alongside metadata
  iv?: string;
  imageMime?: string;
  imageBlobKey?: string; // IndexedDB key for binary image data
  imageSizeBytes?: number;
  imageDimensions?: string;
}

export interface TextShortcut {
  id: string;
  trigger: string;
  expansion: string;
  folder: string;
}

export interface SoundSettings {
  enabled: boolean;
  profile: SoundProfile;
  volume: number; // 0 - 1
  distinctSpaceSound: boolean;
  distinctEnterSound: boolean;
  backspaceSound: boolean;
  hapticEnabled: boolean;
  hapticIntensity: number; // 0.2 - 1
  silentMode: boolean;
}

export interface AppSettings {
  shellAppearance: ShellAppearance;
  activeThemeId: string;
  activeLanguage: LanguageId;
  enabledLanguages: LanguageId[];
  mode: KeyboardMode;
  showNumberRow: boolean;
  autoCapitalize: boolean;
  autocorrect: boolean;
  showSuggestions: boolean;
  incognitoDefault: boolean;
  clipboardHistoryLimit: number;
  clipboardExpiryHours: number; // 0 = never
  encryptSensitiveClips: boolean;
  reducedMotion: boolean;
  toolbarOrder: ToolbarActionId[];
  hiddenToolbarItems: ToolbarActionId[];
  sound: SoundSettings;
  onboardingCompleted: boolean;
  activeInputType: InputFieldType;
  orientation: 'portrait' | 'landscape';
}

export interface AndroidFileEntry {
  path: string;
  module: string;
  category: 'kotlin' | 'gradle' | 'xml' | 'docs' | 'test';
  language: 'kotlin' | 'xml' | 'markdown' | 'toml';
  summary: string;
  content: string;
}
