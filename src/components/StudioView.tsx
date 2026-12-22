import {
  Check,
  Copy,
  Eye,
  EyeOff,
  Trash2,
  X,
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
  onToggleIncognito: () => void;
  onAddPersonalWord: (word: string) => void;
  onOpenSettings: () => void;
  onOpenFullClipboard: () => void;
  onOpenThemes: () => void;
  onClearMessages: () => void;
}

const INPUT_OPTIONS: { id: InputFieldType; label: string }[] = [
  { id: 'rich_chat', label: 'Chat' },
  { id: 'text', label: 'Text' },
  { id: 'email', label: 'Email' },
  { id: 'url', label: 'URL' },
  { id: 'search', label: 'Search' },
  { id: 'numeric', label: '123' },
  { id: 'password', label: 'Password' },
  { id: 'multiline', label: 'Note' },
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
  onToggleIncognito,
  onAddPersonalWord,
  onOpenSettings,
  onOpenFullClipboard,
  onOpenThemes,
  onClearMessages,
}: StudioViewProps) {
  const inputRef = useRef<HTMLTextAreaElement & HTMLInputElement>(null);
  const [revealPassword, setRevealPassword] = useState(false);

  const meta = INPUT_TYPE_META[settings.activeInputType];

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
    <div className="mx-auto flex min-h-0 w-full max-w-5xl flex-1 flex-col md:px-5 md:pt-6">
      <div className="flex min-h-0 flex-1 flex-col gap-0 lg:grid lg:grid-cols-12 lg:items-start lg:gap-8">
        {/* Primary Interactive Keyboard Screen */}
        <div className="flex min-h-0 flex-1 flex-col lg:col-span-8">
          {/* Compact Single-Row Input Mode Strip */}
          <div className="flex shrink-0 items-center gap-1 overflow-x-auto border-b border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2 md:mb-3 md:rounded-xl md:border md:bg-[var(--surface)] md:px-2 md:py-1.5">
            {INPUT_OPTIONS.map(({ id, label }) => {
              const active = settings.activeInputType === id;
              return (
                <button
                  key={id}
                  type="button"
                  onClick={() => onUpdateSettings({ activeInputType: id })}
                  className={`min-h-[34px] shrink-0 rounded-lg px-3 text-[12px] whitespace-nowrap transition-colors ${
                    active
                      ? 'bg-[var(--action-bg)] font-semibold text-[var(--action-fg)]'
                      : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]'
                  }`}
                >
                  {label}
                </button>
              );
            })}
          </div>

          {/* App Container (edge-to-edge on mobile, framed card on desktop) */}
          <div className="flex min-h-0 flex-1 flex-col bg-[var(--canvas)] md:overflow-hidden md:rounded-3xl md:border md:border-[var(--hairline)] md:bg-[var(--surface)] md:shadow-sm">
            {/* Message / Note Output Area */}
            <div className="flex min-h-0 flex-1 flex-col gap-2 overflow-y-auto px-4 py-3 md:min-h-[200px] md:max-h-[260px] md:bg-[var(--canvas)]">
              {statusBanner && (
                <div className="flex items-center gap-2 rounded-xl border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[12px] text-[var(--ink)]">
                  <Check className="h-3.5 w-3.5 shrink-0" />
                  <span>{statusBanner}</span>
                </div>
              )}

              {messages.length === 0 ? (
                <div className="my-auto flex flex-col items-center justify-center py-4 text-center">
                  <p className="text-[13px] text-[var(--ink-muted)]">
                    Type below to test Kora Keys
                  </p>
                </div>
              ) : (
                <>
                  <div className="flex justify-end">
                    <button
                      type="button"
                      onClick={onClearMessages}
                      className="inline-flex min-h-[32px] items-center gap-1 rounded-lg px-2 text-[11px] text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                    >
                      <Trash2 className="h-3 w-3" />
                      Clear
                    </button>
                  </div>
                  {messages.map((msg) => (
                    <div
                      key={msg.id}
                      className="ml-auto max-w-[85%] rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] px-3.5 py-2"
                    >
                      {msg.kind === 'image' && msg.imageUrl ? (
                        <img
                          src={msg.imageUrl}
                          alt={msg.imageTitle || 'Image'}
                          referrerPolicy="no-referrer"
                          className="max-h-36 w-full rounded-lg object-cover"
                        />
                      ) : (
                        <p className="whitespace-pre-wrap break-words text-[14px] text-[var(--ink)]">
                          {msg.text}
                        </p>
                      )}
                      <p className="mt-1 text-right text-[10px] text-[var(--ink-muted)] tabular-nums">
                        {msg.timestamp}
                      </p>
                    </div>
                  ))}
                </>
              )}
            </div>

            {/* Active Input Field */}
            <div className="shrink-0 px-3 pb-2 pt-1 md:border-t md:border-[var(--hairline)] md:bg-[var(--surface)] md:py-2.5">
              <div className="flex items-center gap-1 rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] pl-3.5 pr-1.5 focus-within:border-[var(--ink)] md:bg-[var(--canvas)]">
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
                    className="w-full resize-none bg-transparent py-2.5 text-[15px] text-[var(--ink)] placeholder:text-[var(--ink-muted)] outline-none"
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
                    className="min-h-[44px] w-full bg-transparent text-[15px] text-[var(--ink)] placeholder:text-[var(--ink-muted)] outline-none"
                  />
                )}

                {meta.isSensitive && (
                  <button
                    type="button"
                    aria-label={revealPassword ? 'Hide password' : 'Show password'}
                    onClick={() => setRevealPassword((p) => !p)}
                    className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                  >
                    {revealPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                  </button>
                )}

                {textValue && (
                  <button
                    type="button"
                    aria-label="Clear text"
                    onClick={() => onTextChange('', 0, 0)}
                    className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                  >
                    <X className="h-4 w-4" />
                  </button>
                )}

                <button
                  type="button"
                  aria-label="Copy to clipboard"
                  onClick={handleCopyCurrent}
                  className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                >
                  <Copy className="h-4 w-4" />
                </button>
              </div>
            </div>

            {/* Interactive Kora Keys Surface docked at bottom */}
            <div className="shrink-0">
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
        </div>

        {/* Desktop-only Quick Controls */}
        <aside className="hidden space-y-6 rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] p-5 lg:col-span-4 lg:block">
          <div>
            <p className="mb-2 text-[12px] font-medium text-[var(--ink-muted)]">Language</p>
            <div className="flex flex-wrap gap-1.5">
              {(['en_US', 'hi_IN', 'ne_NP'] as LanguageId[]).map((lang) => {
                const active = settings.activeLanguage === lang;
                return (
                  <button
                    key={lang}
                    type="button"
                    onClick={() => onUpdateSettings({ activeLanguage: lang })}
                    className={`rounded-xl border px-3 py-2 text-[13px] transition-colors ${
                      active
                        ? 'border-[var(--ink)] bg-[var(--action-bg)] font-medium text-[var(--action-fg)]'
                        : 'border-[var(--hairline)] bg-[var(--canvas)] text-[var(--ink)] hover:border-[var(--ink-muted)]'
                    }`}
                  >
                    {LANGUAGE_META[lang].name}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <p className="mb-2 text-[12px] font-medium text-[var(--ink-muted)]">Layout mode</p>
            <div className="grid grid-cols-2 gap-1.5">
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
                    className={`rounded-xl border px-2.5 py-2 text-[12px] whitespace-nowrap transition-colors ${
                      active
                        ? 'border-[var(--ink)] bg-[var(--surface-subtle)] font-semibold text-[var(--ink)]'
                        : 'border-[var(--hairline)] bg-[var(--canvas)] text-[var(--ink-muted)] hover:text-[var(--ink)]'
                    }`}
                  >
                    {label}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <div className="mb-2 flex items-center justify-between">
              <p className="text-[12px] font-medium text-[var(--ink-muted)]">Theme</p>
              <button
                type="button"
                onClick={onOpenThemes}
                className="text-[12px] text-[var(--ink-muted)] underline underline-offset-2 hover:text-[var(--ink)]"
              >
                Edit
              </button>
            </div>
            <div className="grid grid-cols-2 gap-2">
              {allThemes.slice(0, 6).map((t) => (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => onUpdateSettings({ activeThemeId: t.id })}
                  className={`flex flex-col gap-1.5 rounded-xl border p-2 text-left transition-colors ${
                    t.id === theme.id
                      ? 'border-[var(--ink)] bg-[var(--surface-subtle)]'
                      : 'border-[var(--hairline)] bg-[var(--canvas)] hover:border-[var(--ink-muted)]'
                  }`}
                >
                  <div
                    className="flex h-6 w-full items-end gap-0.5 rounded-md p-1"
                    style={{ backgroundColor: t.boardBg }}
                  >
                    <span className="h-2 flex-1 rounded-[2px]" style={{ backgroundColor: t.keyBg }} />
                    <span className="h-2 w-2.5 rounded-[2px]" style={{ backgroundColor: t.accentBg }} />
                  </div>
                  <span className="truncate text-[11px] font-medium text-[var(--ink)]">{t.name}</span>
                </button>
              ))}
            </div>
          </div>
        </aside>
      </div>
    </div>
  );
}
