import {
  ArrowDown,
  ArrowUp,
  Eye,
  EyeOff,
  Plus,
  Trash2,
  Volume2,
} from 'lucide-react';
import { useState } from 'react';
import { LANGUAGE_META } from '../data/keyboardLayouts';
import { TOOLBAR_LABELS } from '../data/presets';
import { soundEngine } from '../lib/soundEngine';
import type {
  AppSettings,
  LanguageId,
  SoundProfile,
  TextShortcut,
  ToolbarActionId,
} from '../types';

interface SettingsViewProps {
  settings: AppSettings;
  shortcuts: TextShortcut[];
  personalDictionary: string[];
  onUpdateSettings: (patch: Partial<AppSettings>) => void;
  onUpdateSound: (patch: Partial<AppSettings['sound']>) => void;
  onAddShortcut: (sc: Omit<TextShortcut, 'id'>) => void;
  onDeleteShortcut: (id: string) => void;
  onImportShortcuts: (items: TextShortcut[]) => void;
  onAddPersonalWord: (word: string) => void;
  onRemovePersonalWord: (word: string) => void;
  onClearPersonalDictionary: () => void;
  onClearClipboardHistory: () => void;
  onWipeAllLocalData: () => void;
}

const SOUND_PROFILES: { id: SoundProfile; label: string }[] = [
  { id: 'soft', label: 'Soft click' },
  { id: 'mechanical', label: 'Mechanical' },
  { id: 'bubble', label: 'Bubble' },
  { id: 'digital', label: 'Digital' },
  { id: 'typewriter', label: 'Typewriter' },
  { id: 'silent', label: 'Silent' },
];

export function SettingsView({
  settings,
  shortcuts,
  personalDictionary,
  onUpdateSettings,
  onUpdateSound,
  onAddShortcut,
  onDeleteShortcut,
  onAddPersonalWord,
  onRemovePersonalWord,
  onClearPersonalDictionary,
  onClearClipboardHistory,
  onWipeAllLocalData,
}: SettingsViewProps) {
  const [section, setSection] = useState<
    'typing' | 'sound' | 'toolbar' | 'shortcuts' | 'dictionary' | 'privacy'
  >('typing');
  const [scTrigger, setScTrigger] = useState('');
  const [scExpansion, setScExpansion] = useState('');
  const [newWord, setNewWord] = useState('');
  const [confirmWipe, setConfirmWipe] = useState(false);

  const moveToolbarItem = (id: ToolbarActionId, dir: -1 | 1) => {
    const order = [...settings.toolbarOrder];
    const idx = order.indexOf(id);
    const target = idx + dir;
    if (idx < 0 || target < 0 || target >= order.length) return;
    [order[idx], order[target]] = [order[target], order[idx]];
    onUpdateSettings({ toolbarOrder: order });
  };

  const toggleToolbarHidden = (id: ToolbarActionId) => {
    const hidden = settings.hiddenToolbarItems.includes(id)
      ? settings.hiddenToolbarItems.filter((x) => x !== id)
      : [...settings.hiddenToolbarItems, id];
    onUpdateSettings({ hiddenToolbarItems: hidden });
  };

  const toggleLanguage = (lang: LanguageId) => {
    const has = settings.enabledLanguages.includes(lang);
    let next: LanguageId[];
    if (has && settings.enabledLanguages.length > 1) {
      next = settings.enabledLanguages.filter((l) => l !== lang);
    } else if (!has) {
      next = [...settings.enabledLanguages, lang];
    } else {
      return;
    }
    onUpdateSettings({
      enabledLanguages: next,
      activeLanguage: next.includes(settings.activeLanguage) ? settings.activeLanguage : next[0],
    });
  };

  return (
    <div className="mx-auto max-w-4xl px-3 py-4 sm:px-5 sm:py-6">
      <div className="grid grid-cols-1 gap-4 md:grid-cols-12 md:gap-6">
        {/* Section Selector */}
        <nav className="flex gap-1.5 overflow-x-auto pb-1 md:col-span-3 md:flex-col md:overflow-visible">
          {(
            [
              ['typing', 'Typing'],
              ['sound', 'Sound & Haptics'],
              ['toolbar', 'Toolbar'],
              ['shortcuts', 'Shortcuts'],
              ['dictionary', 'Dictionary'],
              ['privacy', 'Privacy'],
            ] as const
          ).map(([id, label]) => (
            <button
              key={id}
              type="button"
              onClick={() => setSection(id)}
              className={`min-h-[40px] shrink-0 rounded-xl px-3.5 text-left text-[13px] whitespace-nowrap transition-colors ${
                section === id
                  ? 'bg-[var(--action-bg)] font-semibold text-[var(--action-fg)] md:bg-[var(--surface-subtle)] md:text-[var(--ink)]'
                  : 'bg-[var(--surface)] text-[var(--ink-muted)] hover:text-[var(--ink)] md:bg-transparent md:hover:bg-[var(--surface-subtle)]/60'
              }`}
            >
              {label}
            </button>
          ))}
        </nav>

        {/* Settings Panel */}
        <div className="rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] p-4 md:col-span-9">
          {section === 'typing' && (
            <div className="divide-y divide-[var(--hairline)]">
              {(
                [
                  ['showNumberRow', 'Number row', 'Show 1–0 above letters'],
                  ['autoCapitalize', 'Auto-capitalize', 'Capitalize new sentences'],
                  ['autocorrect', 'Autocorrect', 'Fix typos on space'],
                  ['showSuggestions', 'Suggestions', 'Offline word bar'],
                  ['incognitoDefault', 'Default incognito', 'Pause history & learning'],
                ] as [keyof AppSettings, string, string][]
              ).map(([prop, title, desc]) => (
                <label
                  key={prop}
                  className="flex min-h-[58px] cursor-pointer items-center justify-between gap-4 py-3"
                >
                  <div>
                    <p className="text-[14px] font-medium text-[var(--ink)]">{title}</p>
                    <p className="text-[12px] text-[var(--ink-muted)]">{desc}</p>
                  </div>
                  <input
                    type="checkbox"
                    checked={Boolean(settings[prop])}
                    onChange={(e) => onUpdateSettings({ [prop]: e.target.checked })}
                    className="h-5 w-5 shrink-0 accent-[var(--ink)]"
                  />
                </label>
              ))}

              <div className="pt-4">
                <p className="mb-2.5 text-[13px] font-semibold text-[var(--ink)]">Languages</p>
                <div className="divide-y divide-[var(--hairline)] rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3">
                  {(['en_US', 'hi_IN', 'ne_NP'] as LanguageId[]).map((lang) => {
                    const enabled = settings.enabledLanguages.includes(lang);
                    return (
                      <label
                        key={lang}
                        className="flex min-h-[52px] cursor-pointer items-center justify-between py-2"
                      >
                        <div>
                          <p className="text-[14px] font-medium text-[var(--ink)]">
                            {LANGUAGE_META[lang].name}
                          </p>
                          <p className="text-[12px] text-[var(--ink-muted)]">
                            {LANGUAGE_META[lang].nativeName}
                          </p>
                        </div>
                        <input
                          type="checkbox"
                          checked={enabled}
                          onChange={() => toggleLanguage(lang)}
                          className="h-5 w-5 accent-[var(--ink)]"
                        />
                      </label>
                    );
                  })}
                </div>
              </div>
            </div>
          )}

          {section === 'sound' && (
            <div className="space-y-5">
              <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
                {SOUND_PROFILES.map((p) => {
                  const active = settings.sound.profile === p.id;
                  return (
                    <button
                      key={p.id}
                      type="button"
                      onClick={() => {
                        onUpdateSound({ profile: p.id });
                        if (p.id !== 'silent') {
                          soundEngine.play(p.id, settings.sound.volume, 'char', {
                            silentMode: false,
                          });
                        }
                      }}
                      className={`flex min-h-[46px] items-center justify-between rounded-xl border px-3 text-[13px] transition-colors ${
                        active
                          ? 'border-[var(--ink)] bg-[var(--action-bg)] font-semibold text-[var(--action-fg)]'
                          : 'border-[var(--hairline)] bg-[var(--canvas)] text-[var(--ink)]'
                      }`}
                    >
                      <span>{p.label}</span>
                      {p.id !== 'silent' && <Volume2 className="h-3.5 w-3.5 opacity-70" />}
                    </button>
                  );
                })}
              </div>

              <div className="space-y-4">
                <div>
                  <div className="mb-1.5 flex justify-between text-[13px]">
                    <span>Volume</span>
                    <span className="font-mono text-[12px] text-[var(--ink-muted)] tabular-nums">
                      {Math.round(settings.sound.volume * 100)}%
                    </span>
                  </div>
                  <input
                    type="range"
                    min={0}
                    max={1}
                    step={0.05}
                    value={settings.sound.volume}
                    onChange={(e) => onUpdateSound({ volume: Number(e.target.value) })}
                    className="h-2 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                  />
                </div>
                <div>
                  <div className="mb-1.5 flex justify-between text-[13px]">
                    <span>Haptic strength</span>
                    <span className="font-mono text-[12px] text-[var(--ink-muted)] tabular-nums">
                      {Math.round(settings.sound.hapticIntensity * 100)}%
                    </span>
                  </div>
                  <input
                    type="range"
                    min={0.2}
                    max={1}
                    step={0.05}
                    value={settings.sound.hapticIntensity}
                    onChange={(e) => onUpdateSound({ hapticIntensity: Number(e.target.value) })}
                    className="h-2 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                  />
                </div>
              </div>

              <div className="divide-y divide-[var(--hairline)] border-t border-[var(--hairline)]">
                {(
                  [
                    ['enabled', 'Keypress sound'],
                    ['silentMode', 'Silent mode'],
                    ['hapticEnabled', 'Vibration'],
                    ['distinctSpaceSound', 'Distinct spacebar tone'],
                    ['distinctEnterSound', 'Distinct enter tone'],
                    ['backspaceSound', 'Backspace sound'],
                  ] as [keyof AppSettings['sound'], string][]
                ).map(([prop, label]) => (
                  <label
                    key={prop}
                    className="flex min-h-[48px] cursor-pointer items-center justify-between py-2"
                  >
                    <span className="text-[14px] text-[var(--ink)]">{label}</span>
                    <input
                      type="checkbox"
                      checked={Boolean(settings.sound[prop])}
                      onChange={(e) => onUpdateSound({ [prop]: e.target.checked })}
                      className="h-5 w-5 accent-[var(--ink)]"
                    />
                  </label>
                ))}
              </div>
            </div>
          )}

          {section === 'toolbar' && (
            <div className="divide-y divide-[var(--hairline)]">
              {settings.toolbarOrder.map((id, idx) => {
                const hidden = settings.hiddenToolbarItems.includes(id);
                return (
                  <div key={id} className="flex min-h-[48px] items-center justify-between py-2">
                    <span
                      className={`text-[14px] font-medium ${
                        hidden ? 'text-[var(--ink-muted)] line-through' : 'text-[var(--ink)]'
                      }`}
                    >
                      {TOOLBAR_LABELS[id]}
                    </span>
                    <div className="flex items-center gap-1">
                      <button
                        type="button"
                        disabled={idx === 0}
                        aria-label={`Move ${TOOLBAR_LABELS[id]} up`}
                        onClick={() => moveToolbarItem(id, -1)}
                        className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] disabled:opacity-30"
                      >
                        <ArrowUp className="h-4 w-4" />
                      </button>
                      <button
                        type="button"
                        disabled={idx === settings.toolbarOrder.length - 1}
                        aria-label={`Move ${TOOLBAR_LABELS[id]} down`}
                        onClick={() => moveToolbarItem(id, 1)}
                        className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] disabled:opacity-30"
                      >
                        <ArrowDown className="h-4 w-4" />
                      </button>
                      <button
                        type="button"
                        aria-label={hidden ? 'Show' : 'Hide'}
                        onClick={() => toggleToolbarHidden(id)}
                        className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)]"
                      >
                        {hidden ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}

          {section === 'shortcuts' && (
            <div className="space-y-4">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  if (!scTrigger.trim() || !scExpansion.trim()) return;
                  onAddShortcut({
                    trigger: scTrigger.trim(),
                    expansion: scExpansion,
                    folder: 'General',
                  });
                  setScTrigger('');
                  setScExpansion('');
                }}
                className="flex flex-col gap-2 sm:flex-row"
              >
                <input
                  type="text"
                  value={scTrigger}
                  onChange={(e) => setScTrigger(e.target.value)}
                  placeholder="Trigger (e.g. ;;hi)"
                  className="h-11 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 font-mono text-[13px] outline-none focus:border-[var(--ink)] sm:w-36"
                />
                <input
                  type="text"
                  value={scExpansion}
                  onChange={(e) => setScExpansion(e.target.value)}
                  placeholder="Expansion text"
                  className="h-11 flex-1 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 text-[14px] outline-none focus:border-[var(--ink)]"
                />
                <button
                  type="submit"
                  className="inline-flex h-11 items-center justify-center gap-1 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)]"
                >
                  <Plus className="h-4 w-4" />
                  Add
                </button>
              </form>

              {shortcuts.length === 0 ? (
                <p className="py-8 text-center text-[13px] text-[var(--ink-muted)]">
                  No shortcuts yet.
                </p>
              ) : (
                <div className="divide-y divide-[var(--hairline)]">
                  {shortcuts.map((sc) => (
                    <div key={sc.id} className="flex items-start justify-between gap-3 py-3">
                      <div className="min-w-0">
                        <p className="font-mono text-[13px] font-semibold text-[var(--ink)]">
                          {sc.trigger}
                        </p>
                        <p className="mt-0.5 whitespace-pre-wrap text-[13px] text-[var(--ink-muted)]">
                          {sc.expansion}
                        </p>
                      </div>
                      <button
                        type="button"
                        aria-label="Delete shortcut"
                        onClick={() => onDeleteShortcut(sc.id)}
                        className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-red-500/10 hover:text-red-500"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {section === 'dictionary' && (
            <div className="space-y-4">
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  if (!newWord.trim()) return;
                  onAddPersonalWord(newWord.trim());
                  setNewWord('');
                }}
                className="flex gap-2"
              >
                <input
                  type="text"
                  value={newWord}
                  onChange={(e) => setNewWord(e.target.value)}
                  placeholder="Add word..."
                  className="h-11 flex-1 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 text-[14px] outline-none focus:border-[var(--ink)]"
                />
                <button
                  type="submit"
                  className="h-11 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)]"
                >
                  Add
                </button>
              </form>

              {personalDictionary.length === 0 ? (
                <p className="py-8 text-center text-[13px] text-[var(--ink-muted)]">
                  No saved words.
                </p>
              ) : (
                <div className="divide-y divide-[var(--hairline)]">
                  {personalDictionary.map((word) => (
                    <div key={word} className="flex min-h-[44px] items-center justify-between py-2">
                      <span className="text-[14px] text-[var(--ink)]">{word}</span>
                      <button
                        type="button"
                        onClick={() => onRemovePersonalWord(word)}
                        className="rounded-lg px-2.5 py-1 text-[12px] text-[var(--ink-muted)] hover:bg-red-500/10 hover:text-red-500"
                      >
                        Remove
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {section === 'privacy' && (
            <div className="space-y-5">
              <div className="divide-y divide-[var(--hairline)]">
                <div className="flex min-h-[56px] items-center justify-between gap-4 py-3">
                  <div>
                    <p className="text-[14px] font-medium text-[var(--ink)]">Clipboard limit</p>
                    <p className="text-[12px] text-[var(--ink-muted)]">Pinned items stay saved</p>
                  </div>
                  <select
                    value={settings.clipboardHistoryLimit}
                    onChange={(e) =>
                      onUpdateSettings({ clipboardHistoryLimit: Number(e.target.value) })
                    }
                    className="h-10 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 text-[13px] tabular-nums"
                  >
                    {[20, 40, 60, 100, 200].map((n) => (
                      <option key={n} value={n}>
                        {n}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="flex min-h-[56px] items-center justify-between gap-4 py-3">
                  <div>
                    <p className="text-[14px] font-medium text-[var(--ink)]">Auto-clear history</p>
                    <p className="text-[12px] text-[var(--ink-muted)]">Unpinned entries only</p>
                  </div>
                  <select
                    value={settings.clipboardExpiryHours}
                    onChange={(e) =>
                      onUpdateSettings({ clipboardExpiryHours: Number(e.target.value) })
                    }
                    className="h-10 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 text-[13px]"
                  >
                    <option value={1}>1 hour</option>
                    <option value={24}>24 hours</option>
                    <option value={168}>7 days</option>
                    <option value={0}>Never</option>
                  </select>
                </div>

                <label className="flex min-h-[56px] cursor-pointer items-center justify-between gap-4 py-3">
                  <div>
                    <p className="text-[14px] font-medium text-[var(--ink)]">Encrypt clips</p>
                    <p className="text-[12px] text-[var(--ink-muted)]">Local AES-GCM storage</p>
                  </div>
                  <input
                    type="checkbox"
                    checked={settings.encryptSensitiveClips}
                    onChange={(e) =>
                      onUpdateSettings({ encryptSensitiveClips: e.target.checked })
                    }
                    className="h-5 w-5 accent-[var(--ink)]"
                  />
                </label>
              </div>

              <div className="flex flex-wrap gap-2 border-t border-[var(--hairline)] pt-4">
                <button
                  type="button"
                  onClick={onClearClipboardHistory}
                  className="h-11 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-4 text-[13px] font-medium text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                >
                  Clear clipboard
                </button>
                <button
                  type="button"
                  onClick={onClearPersonalDictionary}
                  className="h-11 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-4 text-[13px] font-medium text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                >
                  Clear dictionary
                </button>
                {!confirmWipe ? (
                  <button
                    type="button"
                    onClick={() => setConfirmWipe(true)}
                    className="h-11 rounded-xl border border-red-500/30 bg-red-500/10 px-4 text-[13px] font-medium text-red-500"
                  >
                    Reset all data
                  </button>
                ) : (
                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      onClick={() => {
                        onWipeAllLocalData();
                        setConfirmWipe(false);
                      }}
                      className="h-11 rounded-xl bg-red-600 px-4 text-[13px] font-semibold text-white"
                    >
                      Confirm reset
                    </button>
                    <button
                      type="button"
                      onClick={() => setConfirmWipe(false)}
                      className="h-11 rounded-xl border border-[var(--hairline)] px-4 text-[13px] text-[var(--ink-muted)]"
                    >
                      Cancel
                    </button>
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
