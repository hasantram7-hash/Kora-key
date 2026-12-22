import {
  Check,
  Copy,
  Eye,
  EyeOff,
  Image as ImageIcon,
  Lock,
  Moon,
  RotateCcw,
  Shield,
  Smartphone,
  Sun,
  Trash2,
  Volume2,
  VolumeX,
} from 'lucide-react';
import { useRef, useState } from 'react';
import { INPUT_TYPE_META, LANGUAGE_META } from '../data/keyboardLayouts';
import type {
  AppSettings,
  ClipboardEntry,
  InputFieldType,
  KeyboardMode,
  KeyboardTheme,
  LanguageId,
  TextShortcut,
} from '../types';
import { KoraKeyboard } from './KoraKeyboard';

interface SimulatedMessage {
  id: string;
  kind: 'text' | 'image';
  text: string;
  imageUrl?: string;
  imageTitle?: string;
  fieldLabel: string;
  timestamp: string;
}

interface StudioViewProps {
  theme: KeyboardTheme;
  allThemes: KeyboardTheme[];
  settings: AppSettings;
  clipboardEntries: ClipboardEntry[];
  imageBlobCache: Record<string, string>;
  shortcuts: TextShortcut[];
  personalDictionary: string[];
  textValue: string;
  selectionStart: number;
  selectionEnd: number;
  incognitoActive: boolean;
  messages: SimulatedMessage[];
  lastAutocorrect: { original: string; replacement: string } | null;
  statusBanner: string | null;
  onTextChange: (next: string, cursorStart: number, cursorEnd: number) => void;
  onInsertText: (text: string) => void;
  onReplaceBeforeCursor: (charsToRemove: number, replacement: string) => void;
  onBackspace: () => void;
  onEnter: () => void;
  onMoveCursor: (delta: number) => void;
  onSelectAll: () => void;
  onCopyToClipboard: (text: string, fromSensitive: boolean) => void;
  onCutSelection: () => void;
  onPasteClipboard: (entry: ClipboardEntry) => void;
  onUndoAutocorrect: () => void;
  onUpdateSettings: (patch: Partial<AppSettings>) => void;
  onUpdateSoundEnabled: (enabled: boolean) => void;
  onToggleIncognito: () => void;
  onAddPersonalWord: (word: string) => void;
  onOpenSettings: () => void;
  onOpenFullClipboard: () => void;
  onOpenThemes: () => void;
  onClearMessages: () => void;
  onToggleShellAppearance: () => void;
  onOpenOnboarding: () => void;
}

const INPUT_TYPES: InputFieldType[] = [
  'rich_chat',
  'text',
  'email',
  'url',
  'search',
  'numeric',
  'password',
  'multiline',
];

export function StudioView({
  theme,
  allThemes,
  settings,
  clipboardEntries,
  imageBlobCache,
  shortcuts,
  personalDictionary,
  textValue,
  selectionStart,
  selectionEnd,
  incognitoActive,
  messages,
  lastAutocorrect,
  statusBanner,
  onTextChange,
  onInsertText,
  onReplaceBeforeCursor,
  onBackspace,
  onEnter,
  onMoveCursor,
  onSelectAll,
  onCopyToClipboard,
  onCutSelection,
  onPasteClipboard,
  onUndoAutocorrect,
  onUpdateSettings,
  onUpdateSoundEnabled,
  onToggleIncognito,
  onAddPersonalWord,
  onOpenSettings,
  onOpenFullClipboard,
  onOpenThemes,
  onClearMessages,
  onToggleShellAppearance,
  onOpenOnboarding,
}: StudioViewProps) {
  const inputRef = useRef<HTMLTextAreaElement & HTMLInputElement>(null);
  const [revealPassword, setRevealPassword] = useState(false);

  const meta = INPUT_TYPE_META[settings.activeInputType];
  const isLandscape = settings.orientation === 'landscape';

  const syncSelection = () => {
    const el = inputRef.current;
    if (!el) return;
    onTextChange(el.value, el.selectionStart ?? el.value.length, el.selectionEnd ?? el.value.length);
  };

  const handleCopyCurrent = () => {
    const selected =
      selectionEnd > selectionStart ? textValue.slice(selectionStart, selectionEnd) : textValue;
    if (!selected.trim()) return;
    onCopyToClipboard(selected, meta.isSensitive);
  };

  return (
    <div className="mx-auto max-w-[1400px] px-4 py-6 sm:px-6 lg:py-8">
      {/* Studio Page Header */}
      <div className="mb-6 flex flex-col gap-4 border-b border-[var(--hairline)] pb-5 md:flex-row md:items-end md:justify-between">
        <div>
          <p className="text-[12px] text-[var(--ink-muted)]">
            Offline IME Simulator · Zero network transmission · Apache 2.0 / MIT blueprint
          </p>
          <h1 className="mt-1 text-[28px] font-semibold tracking-tight text-[var(--ink)] sm:text-[32px]">
            Interactive keyboard studio
          </h1>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <button
            type="button"
            onClick={onOpenOnboarding}
            className="rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[13px] font-medium text-[var(--ink)] whitespace-nowrap hover:bg-[var(--surface-subtle)]"
          >
            Setup guide
          </button>
          <button
            type="button"
            onClick={() =>
              onUpdateSettings({ orientation: isLandscape ? 'portrait' : 'landscape' })
            }
            className="inline-flex items-center gap-1.5 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[13px] font-medium text-[var(--ink)] whitespace-nowrap hover:bg-[var(--surface-subtle)]"
          >
            <Smartphone className={`h-4 w-4 ${isLandscape ? 'rotate-90' : ''}`} />
            {isLandscape ? 'Landscape' : 'Portrait'}
          </button>
          <button
            type="button"
            onClick={() => onUpdateSoundEnabled(!settings.sound.enabled)}
            className="inline-flex items-center gap-1.5 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[13px] font-medium text-[var(--ink)] whitespace-nowrap hover:bg-[var(--surface-subtle)]"
          >
            {settings.sound.enabled ? (
              <Volume2 className="h-4 w-4" />
            ) : (
              <VolumeX className="h-4 w-4" />
            )}
            {settings.sound.enabled ? 'Sound on' : 'Muted'}
          </button>
          <button
            type="button"
            aria-label="Toggle studio appearance"
            onClick={onToggleShellAppearance}
            className="inline-flex h-[38px] w-[38px] items-center justify-center rounded-md border border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
          >
            {settings.shellAppearance === 'dark' ? (
              <Sun className="h-4 w-4" />
            ) : (
              <Moon className="h-4 w-4" />
            )}
          </button>
        </div>
      </div>

      {/* Main 2-Column Studio Grid */}
      <div className="grid grid-cols-1 items-start gap-8 lg:grid-cols-12">
        {/* Left: Live Android Phone Simulator Frame */}
        <div className={isLandscape ? 'lg:col-span-9' : 'lg:col-span-7'}>
          {/* Input Type Segmented Bar */}
          <div className="mb-3 flex flex-wrap items-center gap-1 rounded-lg bg-[var(--surface-subtle)] p-1">
            {INPUT_TYPES.map((type) => {
              const active = settings.activeInputType === type;
              return (
                <button
                  key={type}
                  type="button"
                  onClick={() => onUpdateSettings({ activeInputType: type })}
                  className={`rounded-md px-2.5 py-1.5 text-[12px] whitespace-nowrap transition-colors ${
                    active
                      ? 'bg-[var(--surface)] font-semibold text-[var(--ink)] shadow-sm'
                      : 'text-[var(--ink-muted)] hover:text-[var(--ink)]'
                  }`}
                >
                  {INPUT_TYPE_META[type].label}
                </button>
              );
            })}
          </div>

          {/* Device Frame */}
          <div
            className={`mx-auto overflow-hidden rounded-[26px] border border-[var(--hairline)] bg-[var(--surface)] shadow-sm transition-all ${
              isLandscape ? 'max-w-[780px]' : 'max-w-[440px]'
            }`}
          >
            {/* Simulated Editor Top Bar */}
            <div className="flex items-center justify-between border-b border-[var(--hairline)] px-4 py-2.5">
              <div className="min-w-0">
                <div className="flex items-center gap-2 text-[13px] font-semibold text-[var(--ink)]">
                  {meta.isSensitive && <Lock className="h-3.5 w-3.5 text-amber-600 dark:text-amber-400" />}
                  {meta.acceptsImages && <ImageIcon className="h-3.5 w-3.5 text-[var(--ink-muted)]" />}
                  <span>{meta.label} field</span>
                </div>
                <p className="truncate text-[11px] text-[var(--ink-muted)]">{meta.hint}</p>
              </div>
              <div className="flex items-center gap-1 shrink-0">
                <button
                  type="button"
                  onClick={onToggleIncognito}
                  title="Toggle incognito mode"
                  className={`inline-flex h-8 items-center gap-1 rounded px-2 text-[11px] font-medium ${
                    incognitoActive
                      ? 'bg-[var(--action-bg)] text-[var(--action-fg)]'
                      : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]'
                  }`}
                >
                  <EyeOff className="h-3.5 w-3.5" />
                  Incognito
                </button>
              </div>
            </div>

            {/* Simulated Receiving Message / Output Surface */}
            <div className="flex min-h-[170px] max-h-[240px] flex-col gap-2 overflow-y-auto bg-[var(--canvas)] px-4 py-3">
              {statusBanner && (
                <div className="flex items-center gap-2 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[12px] text-[var(--ink)]">
                  <Check className="h-3.5 w-3.5 shrink-0" />
                  <span>{statusBanner}</span>
                </div>
              )}

              {messages.length === 0 ? (
                <div className="my-auto py-6 text-center">
                  <p className="text-[13px] text-[var(--ink-muted)]">
                    Tap the Kora Keys keyboard below or paste a saved clip to test real input handling.
                  </p>
                  <p className="mt-1 text-[12px] text-[var(--ink-muted)]">
                    Try typing <span className="font-mono text-[var(--ink)]">;;sig</span> then Space, or drag across the spacebar.
                  </p>
                </div>
              ) : (
                messages.map((msg) => (
                  <div
                    key={msg.id}
                    className="ml-auto max-w-[85%] rounded-lg border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2"
                  >
                    {msg.kind === 'image' && msg.imageUrl ? (
                      <div className="space-y-1.5">
                        <img
                          src={msg.imageUrl}
                          alt={msg.imageTitle || 'Inserted image'}
                          referrerPolicy="no-referrer"
                          className="max-h-36 w-full rounded object-cover"
                        />
                        <p className="text-[11px] text-[var(--ink-muted)]">
                          {msg.imageTitle} · Inserted via commitContent()
                        </p>
                      </div>
                    ) : (
                      <p className="whitespace-pre-wrap break-words text-[13px] text-[var(--ink)]">
                        {msg.text}
                      </p>
                    )}
                    <p className="mt-1 text-right text-[10px] text-[var(--ink-muted)] tabular-nums">
                      {msg.fieldLabel} · {msg.timestamp}
                    </p>
                  </div>
                ))
              )}
            </div>

            {/* Active Target Input Field */}
            <div className="border-t border-[var(--hairline)] bg-[var(--surface)] px-3 py-2.5">
              <div className="flex items-start gap-2 rounded-lg border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2 focus-within:border-[var(--ink)]">
                {settings.activeInputType === 'multiline' ? (
                  <textarea
                    ref={inputRef}
                    rows={2}
                    value={textValue}
                    placeholder={meta.placeholder}
                    onChange={(e) =>
                      onTextChange(
                        e.target.value,
                        e.target.selectionStart ?? e.target.value.length,
                        e.target.selectionEnd ?? e.target.value.length
                      )
                    }
                    onSelect={syncSelection}
                    onKeyUp={syncSelection}
                    onClick={syncSelection}
                    className="w-full resize-none bg-transparent text-[14px] text-[var(--ink)] placeholder:text-[var(--ink-muted)] outline-none"
                  />
                ) : (
                  <input
                    ref={inputRef}
                    type={meta.isSensitive && !revealPassword ? 'password' : 'text'}
                    value={textValue}
                    placeholder={meta.placeholder}
                    onChange={(e) =>
                      onTextChange(
                        e.target.value,
                        e.target.selectionStart ?? e.target.value.length,
                        e.target.selectionEnd ?? e.target.value.length
                      )
                    }
                    onSelect={syncSelection}
                    onKeyUp={syncSelection}
                    onClick={syncSelection}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter' && settings.activeInputType !== 'multiline') {
                        e.preventDefault();
                        onEnter();
                      }
                    }}
                    className="w-full bg-transparent text-[14px] text-[var(--ink)] placeholder:text-[var(--ink-muted)] outline-none"
                  />
                )}

                {meta.isSensitive && (
                  <button
                    type="button"
                    aria-label={revealPassword ? 'Hide password' : 'Show password'}
                    onClick={() => setRevealPassword((p) => !p)}
                    className="shrink-0 p-1 text-[var(--ink-muted)] hover:text-[var(--ink)]"
                  >
                    {revealPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                  </button>
                )}

                <button
                  type="button"
                  title="Copy text to local clipboard vault"
                  onClick={handleCopyCurrent}
                  className="shrink-0 p-1 text-[var(--ink-muted)] hover:text-[var(--ink)]"
                >
                  <Copy className="h-4 w-4" />
                </button>
              </div>
              <div className="mt-1.5 flex items-center justify-between text-[11px] text-[var(--ink-muted)] tabular-nums">
                <span>
                  Cursor {selectionStart}
                  {selectionEnd > selectionStart ? `–${selectionEnd} selected` : ''} ·{' '}
                  {textValue.length} chars
                </span>
                <div className="flex items-center gap-3">
                  {textValue && (
                    <button
                      type="button"
                      onClick={() => onTextChange('', 0, 0)}
                      className="hover:text-[var(--ink)]"
                    >
                      Clear field
                    </button>
                  )}
                  {messages.length > 0 && (
                    <button
                      type="button"
                      onClick={onClearMessages}
                      className="inline-flex items-center gap-1 hover:text-[var(--ink)]"
                    >
                      <Trash2 className="h-3 w-3" />
                      Clear thread
                    </button>
                  )}
                </div>
              </div>
            </div>

            {/* Real Interactive Kora Keys Surface */}
            <KoraKeyboard
              theme={theme}
              allThemes={allThemes}
              settings={settings}
              inputType={settings.activeInputType}
              textValue={textValue}
              selectionStart={selectionStart}
              selectionEnd={selectionEnd}
              incognitoActive={incognitoActive}
              clipboardEntries={clipboardEntries}
              imageBlobCache={imageBlobCache}
              shortcuts={shortcuts}
              personalDictionary={personalDictionary}
              lastAutocorrect={lastAutocorrect}
              onUndoAutocorrect={onUndoAutocorrect}
              onInsertText={onInsertText}
              onReplaceBeforeCursor={onReplaceBeforeCursor}
              onBackspace={onBackspace}
              onEnter={onEnter}
              onMoveCursor={onMoveCursor}
              onSelectAll={onSelectAll}
              onCopySelection={handleCopyCurrent}
              onCutSelection={onCutSelection}
              onPasteClipboard={onPasteClipboard}
              onLanguageChange={(lang: LanguageId) => onUpdateSettings({ activeLanguage: lang })}
              onModeChange={(mode: KeyboardMode) => onUpdateSettings({ mode })}
              onThemeChange={(themeId: string) => onUpdateSettings({ activeThemeId: themeId })}
              onToggleNumberRow={() =>
                onUpdateSettings({ showNumberRow: !settings.showNumberRow })
              }
              onToggleIncognito={onToggleIncognito}
              onAddPersonalWord={onAddPersonalWord}
              onOpenSettings={onOpenSettings}
              onOpenFullClipboard={onOpenFullClipboard}
            />
          </div>
        </div>

        {/* Right: Studio Controls & Privacy Readout */}
        <aside className={`${isLandscape ? 'lg:col-span-3' : 'lg:col-span-5'} space-y-6`}>
          {/* Quick Configuration */}
          <section className="border-b border-[var(--hairline)] pb-6">
            <div className="mb-3 flex items-center justify-between">
              <h2 className="text-[15px] font-semibold text-[var(--ink)]">Active configuration</h2>
              <button
                type="button"
                onClick={onOpenThemes}
                className="text-[12px] text-[var(--ink-muted)] underline underline-offset-2 hover:text-[var(--ink)]"
              >
                Customize theme
              </button>
            </div>
            <div className="space-y-4">
              <div>
                <label className="mb-1.5 block text-[12px] text-[var(--ink-muted)]">Language</label>
                <div className="flex flex-wrap gap-1.5">
                  {(['en_US', 'hi_IN', 'ne_NP'] as LanguageId[]).map((lang) => {
                    const active = settings.activeLanguage === lang;
                    return (
                      <button
                        key={lang}
                        type="button"
                        onClick={() => onUpdateSettings({ activeLanguage: lang })}
                        className={`rounded-md border px-3 py-1.5 text-[13px] transition-colors ${
                          active
                            ? 'border-[var(--ink)] bg-[var(--action-bg)] font-medium text-[var(--action-fg)]'
                            : 'border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink)] hover:bg-[var(--surface-subtle)]'
                        }`}
                      >
                        {LANGUAGE_META[lang].name}
                      </button>
                    );
                  })}
                </div>
                <p className="mt-1.5 text-[12px] text-[var(--ink-muted)]">
                  {LANGUAGE_META[settings.activeLanguage].layoutNote}
                </p>
              </div>

              <div>
                <label className="mb-1.5 block text-[12px] text-[var(--ink-muted)]">
                  Keyboard mode
                </label>
                <div className="grid grid-cols-2 gap-1.5 sm:grid-cols-3">
                  {(
                    [
                      ['standard', 'Standard'],
                      ['one_hand_left', 'One-hand L'],
                      ['one_hand_right', 'One-hand R'],
                      ['floating', 'Floating'],
                      ['split', 'Split'],
                      ['compact', 'Compact'],
                    ] as [KeyboardMode, string][]
                  ).map(([mode, label]) => {
                    const active = settings.mode === mode;
                    return (
                      <button
                        key={mode}
                        type="button"
                        onClick={() => onUpdateSettings({ mode })}
                        className={`rounded-md border px-2.5 py-1.5 text-[12px] whitespace-nowrap ${
                          active
                            ? 'border-[var(--ink)] bg-[var(--surface-subtle)] font-semibold text-[var(--ink)]'
                            : 'border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink-muted)] hover:text-[var(--ink)]'
                        }`}
                      >
                        {label}
                      </button>
                    );
                  })}
                </div>
              </div>

              <div>
                <label className="mb-1.5 block text-[12px] text-[var(--ink-muted)]">
                  Theme ({theme.name})
                </label>
                <div className="grid grid-cols-4 gap-2">
                  {allThemes.slice(0, 8).map((t) => (
                    <button
                      key={t.id}
                      type="button"
                      title={t.name}
                      onClick={() => onUpdateSettings({ activeThemeId: t.id })}
                      className={`group flex flex-col gap-1 rounded-md border p-1.5 text-left ${
                        t.id === theme.id
                          ? 'border-[var(--ink)]'
                          : 'border-[var(--hairline)] hover:border-[var(--ink-muted)]'
                      }`}
                    >
                      <div
                        className="flex h-7 w-full items-end gap-0.5 rounded-sm p-1"
                        style={{ backgroundColor: t.boardBg }}
                      >
                        <span className="h-2.5 flex-1 rounded-[2px]" style={{ backgroundColor: t.keyBg }} />
                        <span className="h-2.5 w-2.5 rounded-[2px]" style={{ backgroundColor: t.accentBg }} />
                      </div>
                      <span className="truncate text-[10px] text-[var(--ink-muted)] group-hover:text-[var(--ink)]">
                        {t.name}
                      </span>
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </section>

          {/* Local Privacy Enforcement Summary */}
          <section className="border-b border-[var(--hairline)] pb-6">
            <div className="mb-2 flex items-center gap-2">
              <Shield className="h-4 w-4 text-[var(--ink)]" />
              <h2 className="text-[15px] font-semibold text-[var(--ink)]">Privacy policy active</h2>
            </div>
            <p className="text-[13px] leading-relaxed text-[var(--ink-muted)]">
              On Android, an IME receives text events from the focused app. Kora Keys never requests{' '}
              <span className="font-mono text-[12px] text-[var(--ink)]">INTERNET</span> permission,
              never logs keystrokes, and suppresses learning and clipboard capture inside password
              fields and incognito mode.
            </p>
            <div className="mt-3 grid grid-cols-2 gap-x-4 gap-y-2 text-[12px]">
              <div className="flex justify-between border-b border-[var(--hairline)] pb-1">
                <span className="text-[var(--ink-muted)]">Suggestions</span>
                <span className="font-medium text-[var(--ink)]">
                  {meta.isSensitive || incognitoActive ? 'Blocked' : settings.showSuggestions ? 'Local only' : 'Off'}
                </span>
              </div>
              <div className="flex justify-between border-b border-[var(--hairline)] pb-1">
                <span className="text-[var(--ink-muted)]">Clipboard save</span>
                <span className="font-medium text-[var(--ink)]">
                  {meta.isSensitive || incognitoActive ? 'Blocked' : 'Enabled'}
                </span>
              </div>
              <div className="flex justify-between border-b border-[var(--hairline)] pb-1">
                <span className="text-[var(--ink-muted)]">Image insert</span>
                <span className="font-medium text-[var(--ink)]">
                  {meta.acceptsImages ? 'Supported' : 'Fallback'}
                </span>
              </div>
              <div className="flex justify-between border-b border-[var(--hairline)] pb-1">
                <span className="text-[var(--ink-muted)]">Encryption</span>
                <span className="font-medium text-[var(--ink)]">
                  {settings.encryptSensitiveClips ? 'AES-GCM' : 'Plain local'}
                </span>
              </div>
            </div>
          </section>

          {/* Pinned & Recent Clips Shortcut */}
          <section>
            <div className="mb-3 flex items-center justify-between">
              <h2 className="text-[15px] font-semibold text-[var(--ink)]">Quick clipboard</h2>
              <button
                type="button"
                onClick={onOpenFullClipboard}
                className="text-[12px] text-[var(--ink-muted)] underline underline-offset-2 hover:text-[var(--ink)]"
              >
                Manage vault ({clipboardEntries.length})
              </button>
            </div>
            <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
              {clipboardEntries.slice(0, 4).map((entry) => (
                <button
                  key={entry.id}
                  type="button"
                  onClick={() => onPasteClipboard(entry)}
                  className="flex w-full items-center justify-between gap-3 py-2.5 text-left transition-colors hover:bg-[var(--surface-subtle)]/60"
                >
                  <div className="min-w-0">
                    <div className="flex items-center gap-1.5 text-[13px] font-medium text-[var(--ink)]">
                      <span className="truncate">{entry.title}</span>
                      {entry.pinned && (
                        <span className="text-[11px] font-normal text-[var(--ink-muted)]">· Pinned</span>
                      )}
                    </div>
                    <p className="truncate text-[12px] text-[var(--ink-muted)]">
                      {entry.kind === 'image'
                        ? `${entry.imageMime ?? 'image'} · Click to test ${meta.acceptsImages ? 'commitContent' : 'fallback'}`
                        : entry.content}
                    </p>
                  </div>
                  <span className="shrink-0 text-[12px] text-[var(--ink-muted)]">Insert</span>
                </button>
              ))}
              {clipboardEntries.length === 0 && (
                <div className="py-5 text-center">
                  <p className="text-[13px] text-[var(--ink-muted)]">No saved clips yet.</p>
                </div>
              )}
            </div>
            <button
              type="button"
              onClick={() => {
                onUpdateSettings({
                  activeInputType: 'rich_chat',
                  activeLanguage: 'en_US',
                  mode: 'standard',
                });
                onTextChange('', 0, 0);
              }}
              className="mt-4 inline-flex items-center gap-1.5 text-[12px] text-[var(--ink-muted)] hover:text-[var(--ink)]"
            >
              <RotateCcw className="h-3.5 w-3.5" />
              Reset simulator field
            </button>
          </section>
        </aside>
      </div>
    </div>
  );
}
