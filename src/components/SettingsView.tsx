import {
  ArrowDown,
  ArrowUp,
  Download,
  Eye,
  EyeOff,
  Plus,
  Trash2,
  Upload,
  Volume2,
} from 'lucide-react';
import { useRef, useState } from 'react';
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
  onOpenOnboarding: () => void;
}

const SOUND_PROFILES: { id: SoundProfile; label: string; desc: string }[] = [
  { id: 'soft', label: 'Soft click', desc: 'Muted short tap with low body resonance.' },
  { id: 'mechanical', label: 'Mechanical key', desc: 'Crisp tactile bandpass snap.' },
  { id: 'bubble', label: 'Gentle bubble', desc: 'Rounded rising sine pop.' },
  { id: 'digital', label: 'Subtle digital', desc: 'Short precision square chirp.' },
  { id: 'typewriter', label: 'Typewriter', desc: 'Sharp percussive strike.' },
  { id: 'silent', label: 'Silent', desc: 'No audible output.' },
];

export function SettingsView({
  settings,
  shortcuts,
  personalDictionary,
  onUpdateSettings,
  onUpdateSound,
  onAddShortcut,
  onDeleteShortcut,
  onImportShortcuts,
  onAddPersonalWord,
  onRemovePersonalWord,
  onClearPersonalDictionary,
  onClearClipboardHistory,
  onWipeAllLocalData,
  onOpenOnboarding,
}: SettingsViewProps) {
  const importRef = useRef<HTMLInputElement>(null);
  const [section, setSection] = useState<
    'typing' | 'sound' | 'toolbar' | 'shortcuts' | 'dictionary' | 'privacy'
  >('typing');
  const [scTrigger, setScTrigger] = useState('');
  const [scExpansion, setScExpansion] = useState('');
  const [scFolder, setScFolder] = useState('General');
  const [newWord, setNewWord] = useState('');
  const [confirmWipe, setConfirmWipe] = useState(false);
  const [statusMsg, setStatusMsg] = useState<string | null>(null);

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

  const handleExportShortcuts = () => {
    const blob = new Blob([JSON.stringify(shortcuts, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'kora-keys-shortcuts.json';
    a.click();
    URL.revokeObjectURL(url);
    setStatusMsg('Shortcuts exported locally as JSON.');
  };

  const handleImportShortcuts = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const parsed = JSON.parse(String(reader.result));
        if (Array.isArray(parsed)) {
          const valid: TextShortcut[] = parsed
            .filter((item) => item && typeof item.trigger === 'string' && typeof item.expansion === 'string')
            .map((item, idx) => ({
              id: `sc_imp_${Date.now()}_${idx}`,
              trigger: item.trigger,
              expansion: item.expansion,
              folder: typeof item.folder === 'string' ? item.folder : 'Imported',
            }));
          onImportShortcuts(valid);
          setStatusMsg(`Imported ${valid.length} shortcut(s) locally.`);
        }
      } catch {
        setStatusMsg('Could not parse shortcuts JSON file.');
      }
    };
    reader.readAsText(file);
    e.target.value = '';
  };

  return (
    <div className="mx-auto max-w-[1200px] px-4 py-6 sm:px-6 lg:py-8">
      <div className="mb-6 flex flex-col gap-4 border-b border-[var(--hairline)] pb-5 md:flex-row md:items-end md:justify-between">
        <div>
          <p className="text-[12px] text-[var(--ink-muted)]">
            Every toggle applies live to the keyboard simulator and saves locally
          </p>
          <h1 className="mt-1 text-[28px] font-semibold tracking-tight text-[var(--ink)] sm:text-[32px]">
            Settings & privacy
          </h1>
        </div>
        <button
          type="button"
          onClick={onOpenOnboarding}
          className="rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3.5 py-2 text-[13px] font-medium text-[var(--ink)] whitespace-nowrap hover:bg-[var(--surface-subtle)]"
        >
          Replay onboarding
        </button>
      </div>

      {statusMsg && (
        <div className="mb-5 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3.5 py-2 text-[13px] text-[var(--ink)]">
          {statusMsg}
        </div>
      )}

      <div className="grid grid-cols-1 gap-8 md:grid-cols-12">
        <nav className="md:col-span-3 flex flex-row md:flex-col gap-1 overflow-x-auto pb-2 md:pb-0">
          {(
            [
              ['typing', 'Typing & languages'],
              ['sound', 'Sounds & haptics'],
              ['toolbar', 'Quick toolbar'],
              ['shortcuts', 'Text shortcuts'],
              ['dictionary', 'Personal dictionary'],
              ['privacy', 'Privacy & storage'],
            ] as const
          ).map(([id, label]) => (
            <button
              key={id}
              type="button"
              onClick={() => setSection(id)}
              className={`rounded-md px-3 py-2 text-left text-[13px] whitespace-nowrap transition-colors ${
                section === id
                  ? 'bg-[var(--surface-subtle)] font-semibold text-[var(--ink)]'
                  : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)]/50 hover:text-[var(--ink)]'
              }`}
            >
              {label}
            </button>
          ))}
        </nav>

        <div className="md:col-span-9 space-y-6">
          {section === 'typing' && (
            <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
              <div className="flex items-center justify-between py-4">
                <div>
                  <h3 className="text-[14px] font-medium text-[var(--ink)]">Studio appearance</h3>
                  <p className="text-[12px] text-[var(--ink-muted)]">
                    Switch shell theme independently of the active keyboard theme.
                  </p>
                </div>
                <div className="flex gap-1.5">
                  {(['light', 'dark'] as const).map((mode) => (
                    <button
                      key={mode}
                      type="button"
                      onClick={() => onUpdateSettings({ shellAppearance: mode })}
                      className={`rounded-md border px-3 py-1.5 text-[12px] capitalize ${
                        settings.shellAppearance === mode
                          ? 'border-[var(--ink)] bg-[var(--action-bg)] text-[var(--action-fg)]'
                          : 'border-[var(--hairline)] text-[var(--ink-muted)]'
                      }`}
                    >
                      {mode}
                    </button>
                  ))}
                </div>
              </div>

              {(
                [
                  ['showNumberRow', 'Dedicated number row', 'Show digits 1–0 above the alpha keys.'],
                  ['autoCapitalize', 'Smart capitalization', 'Capitalize after sentence-ending punctuation.'],
                  ['autocorrect', 'Offline autocorrection', 'Correct unambiguous typos locally using active wordlists.'],
                  ['showSuggestions', 'Next-word suggestions', 'Display local suggestions outside password and incognito fields.'],
                  ['incognitoDefault', 'Start in incognito mode', 'Pause learned words and clipboard history capture by default.'],
                ] as [keyof AppSettings, string, string][]
              ).map(([prop, title, desc]) => (
                <label key={prop} className="flex cursor-pointer items-center justify-between gap-4 py-4">
                  <div>
                    <p className="text-[14px] font-medium text-[var(--ink)]">{title}</p>
                    <p className="text-[12px] text-[var(--ink-muted)]">{desc}</p>
                  </div>
                  <input
                    type="checkbox"
                    checked={Boolean(settings[prop])}
                    onChange={(e) => onUpdateSettings({ [prop]: e.target.checked })}
                    className="h-4 w-4 shrink-0 accent-[var(--ink)]"
                  />
                </label>
              ))}

              <div className="py-4">
                <h3 className="mb-2 text-[14px] font-medium text-[var(--ink)]">Enabled languages</h3>
                <p className="mb-3 text-[12px] text-[var(--ink-muted)]">
                  Keep at least one language active. Dictionary coverage uses compact permissive starter wordlists in this web build.
                </p>
                <div className="space-y-2">
                  {(['en_US', 'hi_IN', 'ne_NP'] as LanguageId[]).map((lang) => {
                    const enabled = settings.enabledLanguages.includes(lang);
                    return (
                      <label key={lang} className="flex cursor-pointer items-center justify-between rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3.5 py-2.5">
                        <div>
                          <p className="text-[13px] font-medium text-[var(--ink)]">
                            {LANGUAGE_META[lang].name} ({LANGUAGE_META[lang].nativeName})
                          </p>
                          <p className="text-[12px] text-[var(--ink-muted)]">
                            {LANGUAGE_META[lang].layoutNote}
                          </p>
                        </div>
                        <input
                          type="checkbox"
                          checked={enabled}
                          onChange={() => toggleLanguage(lang)}
                          className="h-4 w-4 accent-[var(--ink)]"
                        />
                      </label>
                    );
                  })}
                </div>
              </div>
            </div>
          )}

          {section === 'sound' && (
            <div className="space-y-6">
              <div>
                <h3 className="mb-3 text-[14px] font-semibold text-[var(--ink)]">Sound profile</h3>
                <div className="grid grid-cols-1 gap-2 sm:grid-cols-2 lg:grid-cols-3">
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
                        className={`flex flex-col items-start rounded-lg border p-3 text-left transition-colors ${
                          active
                            ? 'border-[var(--ink)] bg-[var(--surface)]'
                            : 'border-[var(--hairline)] bg-[var(--surface)]/60 hover:border-[var(--ink-muted)]'
                        }`}
                      >
                        <div className="flex w-full items-center justify-between">
                          <span className="text-[13px] font-semibold text-[var(--ink)]">{p.label}</span>
                          {p.id !== 'silent' && <Volume2 className="h-3.5 w-3.5 text-[var(--ink-muted)]" />}
                        </div>
                        <span className="mt-1 text-[12px] text-[var(--ink-muted)]">{p.desc}</span>
                      </button>
                    );
                  })}
                </div>
              </div>

              <div className="space-y-4 border-t border-[var(--hairline)] pt-5">
                <div>
                  <div className="mb-1 flex justify-between text-[13px]">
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
                    className="h-1.5 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                  />
                </div>

                <div>
                  <div className="mb-1 flex justify-between text-[13px]">
                    <span>Haptic intensity (Android VibrationEffect / supported browsers)</span>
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
                    className="h-1.5 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                  />
                </div>
              </div>

              <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
                {(
                  [
                    ['enabled', 'Keypress sound enabled'],
                    ['silentMode', 'Silent override mode'],
                    ['distinctSpaceSound', 'Distinct spacebar tone'],
                    ['distinctEnterSound', 'Distinct enter key tone'],
                    ['backspaceSound', 'Backspace sound'],
                    ['hapticEnabled', 'Haptic vibration enabled'],
                  ] as [keyof AppSettings['sound'], string][]
                ).map(([prop, label]) => (
                  <label key={prop} className="flex cursor-pointer items-center justify-between py-3">
                    <span className="text-[13px] text-[var(--ink)]">{label}</span>
                    <input
                      type="checkbox"
                      checked={Boolean(settings.sound[prop])}
                      onChange={(e) => onUpdateSound({ [prop]: e.target.checked })}
                      className="h-4 w-4 accent-[var(--ink)]"
                    />
                  </label>
                ))}
              </div>
            </div>
          )}

          {section === 'toolbar' && (
            <div>
              <p className="mb-4 text-[13px] text-[var(--ink-muted)]">
                Reorder or hide actions inside the keyboard’s quick toolbar. Changes apply immediately in the studio.
              </p>
              <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
                {settings.toolbarOrder.map((id, idx) => {
                  const hidden = settings.hiddenToolbarItems.includes(id);
                  return (
                    <div key={id} className="flex items-center justify-between py-2.5">
                      <span className={`text-[13px] font-medium ${hidden ? 'text-[var(--ink-muted)] line-through' : 'text-[var(--ink)]'}`}>
                        {TOOLBAR_LABELS[id]}
                      </span>
                      <div className="flex items-center gap-1">
                        <button
                          type="button"
                          disabled={idx === 0}
                          aria-label={`Move ${TOOLBAR_LABELS[id]} up`}
                          onClick={() => moveToolbarItem(id, -1)}
                          className="inline-flex h-8 w-8 items-center justify-center rounded text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)] disabled:opacity-30"
                        >
                          <ArrowUp className="h-4 w-4" />
                        </button>
                        <button
                          type="button"
                          disabled={idx === settings.toolbarOrder.length - 1}
                          aria-label={`Move ${TOOLBAR_LABELS[id]} down`}
                          onClick={() => moveToolbarItem(id, 1)}
                          className="inline-flex h-8 w-8 items-center justify-center rounded text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)] disabled:opacity-30"
                        >
                          <ArrowDown className="h-4 w-4" />
                        </button>
                        <button
                          type="button"
                          aria-label={hidden ? `Show ${TOOLBAR_LABELS[id]}` : `Hide ${TOOLBAR_LABELS[id]}`}
                          onClick={() => toggleToolbarHidden(id)}
                          className="inline-flex h-8 w-8 items-center justify-center rounded text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                        >
                          {hidden ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            </div>
          )}

          {section === 'shortcuts' && (
            <div className="space-y-5">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <p className="text-[13px] text-[var(--ink-muted)]">
                  Type a trigger in the studio followed by Space or punctuation to expand it locally.
                </p>
                <div className="flex gap-2">
                  <input
                    ref={importRef}
                    type="file"
                    accept="application/json"
                    onChange={handleImportShortcuts}
                    className="hidden"
                  />
                  <button
                    type="button"
                    onClick={() => importRef.current?.click()}
                    className="inline-flex items-center gap-1.5 rounded-md border border-[var(--hairline)] px-3 py-1.5 text-[12px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    <Upload className="h-3.5 w-3.5" />
                    Import JSON
                  </button>
                  <button
                    type="button"
                    onClick={handleExportShortcuts}
                    className="inline-flex items-center gap-1.5 rounded-md border border-[var(--hairline)] px-3 py-1.5 text-[12px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    <Download className="h-3.5 w-3.5" />
                    Export JSON
                  </button>
                </div>
              </div>

              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  if (!scTrigger.trim() || !scExpansion.trim()) return;
                  onAddShortcut({
                    trigger: scTrigger.trim(),
                    expansion: scExpansion,
                    folder: scFolder.trim() || 'General',
                  });
                  setScTrigger('');
                  setScExpansion('');
                }}
                className="grid grid-cols-1 gap-2 sm:grid-cols-12"
              >
                <input
                  type="text"
                  value={scTrigger}
                  onChange={(e) => setScTrigger(e.target.value)}
                  placeholder="Trigger (e.g. ;;mail)"
                  className="sm:col-span-3 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 font-mono text-[12px] outline-none focus:border-[var(--ink)]"
                />
                <input
                  type="text"
                  value={scExpansion}
                  onChange={(e) => setScExpansion(e.target.value)}
                  placeholder="Expanded text"
                  className="sm:col-span-5 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[13px] outline-none focus:border-[var(--ink)]"
                />
                <input
                  type="text"
                  value={scFolder}
                  onChange={(e) => setScFolder(e.target.value)}
                  placeholder="Folder"
                  className="sm:col-span-2 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[13px] outline-none focus:border-[var(--ink)]"
                />
                <button
                  type="submit"
                  className="sm:col-span-2 inline-flex items-center justify-center gap-1 rounded-md bg-[var(--action-bg)] px-3 py-2 text-[13px] font-semibold text-[var(--action-fg)]"
                >
                  <Plus className="h-4 w-4" />
                  Add
                </button>
              </form>

              <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
                {shortcuts.map((sc) => (
                  <div key={sc.id} className="flex items-start justify-between gap-4 py-3">
                    <div className="min-w-0">
                      <p className="text-[13px] font-semibold text-[var(--ink)]">
                        <span className="font-mono">{sc.trigger}</span>{' '}
                        <span className="font-normal text-[var(--ink-muted)]">· {sc.folder}</span>
                      </p>
                      <p className="mt-0.5 whitespace-pre-wrap text-[13px] text-[var(--ink-muted)]">
                        {sc.expansion}
                      </p>
                    </div>
                    <button
                      type="button"
                      aria-label={`Delete shortcut ${sc.trigger}`}
                      onClick={() => onDeleteShortcut(sc.id)}
                      className="p-1.5 text-[var(--ink-muted)] hover:text-red-700 dark:hover:text-red-400"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}

          {section === 'dictionary' && (
            <div className="space-y-4">
              <p className="text-[13px] text-[var(--ink-muted)]">
                Personal words are stored strictly on device and never synced or trained on password fields.
              </p>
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
                  placeholder="Add word (English or Devanagari)…"
                  className="flex-1 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[13px] outline-none focus:border-[var(--ink)]"
                />
                <button
                  type="submit"
                  className="rounded-md bg-[var(--action-bg)] px-4 py-2 text-[13px] font-semibold text-[var(--action-fg)]"
                >
                  Add word
                </button>
              </form>
              <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
                {personalDictionary.map((word) => (
                  <div key={word} className="flex items-center justify-between py-2.5">
                    <span className="text-[14px] text-[var(--ink)]">{word}</span>
                    <button
                      type="button"
                      aria-label={`Remove ${word}`}
                      onClick={() => onRemovePersonalWord(word)}
                      className="text-[12px] text-[var(--ink-muted)] hover:text-red-700 dark:hover:text-red-400"
                    >
                      Remove
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}

          {section === 'privacy' && (
            <div className="space-y-6">
              <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
                <div className="flex items-center justify-between py-4">
                  <div>
                    <p className="text-[14px] font-medium text-[var(--ink)]">Clipboard history limit</p>
                    <p className="text-[12px] text-[var(--ink-muted)]">Pinned items are always exempt from history cleanup.</p>
                  </div>
                  <select
                    value={settings.clipboardHistoryLimit}
                    onChange={(e) =>
                      onUpdateSettings({ clipboardHistoryLimit: Number(e.target.value) })
                    }
                    className="rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-1.5 text-[13px] tabular-nums"
                  >
                    {[20, 40, 60, 100, 200].map((n) => (
                      <option key={n} value={n}>
                        {n} items
                      </option>
                    ))}
                  </select>
                </div>

                <div className="flex items-center justify-between py-4">
                  <div>
                    <p className="text-[14px] font-medium text-[var(--ink)]">Automatic history cleanup</p>
                    <p className="text-[12px] text-[var(--ink-muted)]">Expire unpinned entries automatically after this window.</p>
                  </div>
                  <select
                    value={settings.clipboardExpiryHours}
                    onChange={(e) =>
                      onUpdateSettings({ clipboardExpiryHours: Number(e.target.value) })
                    }
                    className="rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-1.5 text-[13px]"
                  >
                    <option value={1}>1 hour</option>
                    <option value={24}>24 hours</option>
                    <option value={168}>7 days</option>
                    <option value={0}>Manual only</option>
                  </select>
                </div>

                <label className="flex cursor-pointer items-center justify-between py-4">
                  <div>
                    <p className="text-[14px] font-medium text-[var(--ink)]">Encrypt sensitive clipboard records</p>
                    <p className="text-[12px] text-[var(--ink-muted)]">
                      Store AES-256-GCM ciphertext payloads with a separate key handle.
                    </p>
                  </div>
                  <input
                    type="checkbox"
                    checked={settings.encryptSensitiveClips}
                    onChange={(e) =>
                      onUpdateSettings({ encryptSensitiveClips: e.target.checked })
                    }
                    className="h-4 w-4 accent-[var(--ink)]"
                  />
                </label>
              </div>

              <div className="space-y-3">
                <h3 className="text-[14px] font-semibold text-[var(--ink)]">Local data controls</h3>
                <div className="flex flex-wrap gap-2">
                  <button
                    type="button"
                    onClick={() => {
                      onClearClipboardHistory();
                      setStatusMsg('Temporary clipboard history cleared. Pinned entries preserved.');
                    }}
                    className="rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3.5 py-2 text-[13px] font-medium text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    Clear clipboard history
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      onClearPersonalDictionary();
                      setStatusMsg('Personal dictionary cleared.');
                    }}
                    className="rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3.5 py-2 text-[13px] font-medium text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    Clear personal dictionary
                  </button>
                  {!confirmWipe ? (
                    <button
                      type="button"
                      onClick={() => setConfirmWipe(true)}
                      className="rounded-md border border-red-300 bg-red-50 px-3.5 py-2 text-[13px] font-medium text-red-800 dark:border-red-900 dark:bg-red-950/40 dark:text-red-300"
                    >
                      Delete all local data
                    </button>
                  ) : (
                    <div className="flex items-center gap-2">
                      <button
                        type="button"
                        onClick={() => {
                          onWipeAllLocalData();
                          setConfirmWipe(false);
                          setStatusMsg('All local themes, clips, photos, shortcuts, and preferences reset.');
                        }}
                        className="rounded-md bg-red-700 px-3.5 py-2 text-[13px] font-semibold text-white hover:bg-red-800"
                      >
                        Confirm full wipe
                      </button>
                      <button
                        type="button"
                        onClick={() => setConfirmWipe(false)}
                        className="rounded-md border border-[var(--hairline)] px-3 py-2 text-[13px] text-[var(--ink-muted)]"
                      >
                        Cancel
                      </button>
                    </div>
                  )}
                </div>
                <p className="text-[12px] leading-relaxed text-[var(--ink-muted)]">
                  Backup notice: In the Android project, `android:allowBackup="false"` and explicit
                  `data_extraction_rules.xml` prevent encrypted clipboard data, keys, and local
                  photo backgrounds from being silently copied to cloud backups.
                </p>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
