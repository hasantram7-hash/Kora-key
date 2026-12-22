import { Plus, RotateCcw, Trash2, Upload } from 'lucide-react';
import { useRef, useState } from 'react';
import { SAMPLE_PHOTO_BACKGROUNDS } from '../data/presets';
import { putLocalBlob } from '../lib/storage';
import type {
  AppSettings,
  ClipboardEntry,
  KeyboardTheme,
  PhotoBackgroundConfig,
  TextShortcut,
} from '../types';
import { KoraKeyboard } from './KoraKeyboard';

interface ThemesViewProps {
  activeTheme: KeyboardTheme;
  allThemes: KeyboardTheme[];
  settings: AppSettings;
  clipboardEntries: ClipboardEntry[];
  imageBlobCache: Record<string, string>;
  shortcuts: TextShortcut[];
  personalDictionary: string[];
  onSelectTheme: (themeId: string) => void;
  onUpdateTheme: (theme: KeyboardTheme) => void;
  onCreateCustomTheme: (name: string, base: KeyboardTheme) => void;
  onDeleteCustomTheme: (themeId: string) => void;
  onResetPresetTheme: (themeId: string) => void;
  onUpdateSettings: (patch: Partial<AppSettings>) => void;
}

export function ThemesView({
  activeTheme,
  allThemes,
  settings,
  clipboardEntries,
  imageBlobCache,
  shortcuts,
  personalDictionary,
  onSelectTheme,
  onUpdateTheme,
  onCreateCustomTheme,
  onDeleteCustomTheme,
  onResetPresetTheme,
  onUpdateSettings,
}: ThemesViewProps) {
  const fileRef = useRef<HTMLInputElement>(null);
  const [newName, setNewName] = useState('');
  const [activeTab, setActiveTab] = useState<'colors' | 'geometry' | 'photo'>('colors');

  const patchTheme = (patch: Partial<KeyboardTheme>) => {
    onUpdateTheme({ ...activeTheme, ...patch });
  };

  const patchPhoto = (patch: Partial<PhotoBackgroundConfig>) => {
    if (!activeTheme.photo) return;
    onUpdateTheme({
      ...activeTheme,
      photo: { ...activeTheme.photo, ...patch },
    });
  };

  const handlePhotoUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file || !file.type.startsWith('image/')) return;
    const reader = new FileReader();
    reader.onload = async () => {
      const dataUrl = typeof reader.result === 'string' ? reader.result : '';
      if (!dataUrl) return;
      const photoId = `custom_photo_${Date.now()}`;
      try {
        await putLocalBlob(photoId, dataUrl);
      } catch {
        // Fallback to in-memory URL if IndexedDB unavailable
      }
      const nextPhoto: PhotoBackgroundConfig = {
        id: photoId,
        label: file.name.replace(/\.[^.]+$/, ''),
        sourceUrl: dataUrl,
        isCustomUpload: true,
        zoom: 1.05,
        offsetX: 0,
        offsetY: 0,
        brightness: 0.78,
        blurPx: 2,
        scrimOpacity: 0.48,
        scrimColor: activeTheme.isDark ? '#000000' : '#ffffff',
        readabilityOverlay: true,
      };
      patchTheme({ photo: nextPhoto, keyOpacity: Math.min(activeTheme.keyOpacity, 0.76) });
      setActiveTab('photo');
    };
    reader.readAsDataURL(file);
    e.target.value = '';
  };

  return (
    <div className="mx-auto max-w-5xl px-3 py-4 sm:px-5 sm:py-6">
      {/* Compact theme preset scroller */}
      <div className="mb-5 flex gap-2 overflow-x-auto pb-1">
        {allThemes.map((t) => {
          const active = t.id === activeTheme.id;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => onSelectTheme(t.id)}
              className={`flex w-[108px] shrink-0 flex-col gap-1.5 rounded-2xl border p-2 text-left transition-colors ${
                active
                  ? 'border-[var(--ink)] bg-[var(--surface)]'
                  : 'border-[var(--hairline)] bg-[var(--surface)]/60 hover:border-[var(--ink-muted)]'
              }`}
            >
              <div
                className="relative flex h-11 w-full items-end gap-1 overflow-hidden rounded-lg p-1.5"
                style={{ backgroundColor: t.boardBg }}
              >
                {t.photo && (
                  <img
                    src={t.photo.sourceUrl}
                    alt=""
                    referrerPolicy="no-referrer"
                    className="absolute inset-0 h-full w-full object-cover opacity-55"
                  />
                )}
                <span className="relative h-3 flex-1 rounded-sm" style={{ backgroundColor: t.keyBg, opacity: t.keyOpacity }} />
                <span className="relative h-3 flex-1 rounded-sm" style={{ backgroundColor: t.keyBg, opacity: t.keyOpacity }} />
                <span className="relative h-3 w-4 rounded-sm" style={{ backgroundColor: t.accentBg }} />
              </div>
              <p className="truncate text-[12px] font-medium text-[var(--ink)]">{t.name}</p>
            </button>
          );
        })}
      </div>

      {/* Preview + Controls */}
      <div className="grid grid-cols-1 items-start gap-6 lg:grid-cols-12">
        <div className="lg:col-span-7">
          <div className="mb-2 flex items-center justify-between px-1">
            <span className="text-[13px] font-semibold text-[var(--ink)]">{activeTheme.name}</span>
            {activeTheme.isPreset ? (
              <button
                type="button"
                onClick={() => onResetPresetTheme(activeTheme.id)}
                className="inline-flex min-h-[36px] items-center gap-1 rounded-lg px-2 text-[12px] text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
              >
                <RotateCcw className="h-3.5 w-3.5" />
                Reset
              </button>
            ) : (
              <button
                type="button"
                onClick={() => onDeleteCustomTheme(activeTheme.id)}
                className="inline-flex min-h-[36px] items-center gap-1 rounded-lg px-2 text-[12px] text-red-500 hover:bg-red-500/10"
              >
                <Trash2 className="h-3.5 w-3.5" />
                Delete
              </button>
            )}
          </div>

          <div className="overflow-hidden rounded-2xl border border-[var(--hairline)] bg-[var(--surface)]">
            <KoraKeyboard
              theme={activeTheme}
              allThemes={allThemes}
              settings={settings}
              inputType="text"
              textValue=""
              selectionStart={0}
              selectionEnd={0}
              incognitoActive={false}
              clipboardEntries={clipboardEntries}
              imageBlobCache={imageBlobCache}
              shortcuts={shortcuts}
              personalDictionary={personalDictionary}
              onInsertText={() => {}}
              onReplaceBeforeCursor={() => {}}
              onBackspace={() => {}}
              onEnter={() => {}}
              onMoveCursor={() => {}}
              onSelectAll={() => {}}
              onCopySelection={() => {}}
              onCutSelection={() => {}}
              onPasteClipboard={() => {}}
              onLanguageChange={(lang) => onUpdateSettings({ activeLanguage: lang })}
              onModeChange={(mode) => onUpdateSettings({ mode })}
              onThemeChange={onSelectTheme}
              onToggleNumberRow={() => onUpdateSettings({ showNumberRow: !settings.showNumberRow })}
              onToggleIncognito={() => {}}
              onAddPersonalWord={() => {}}
              onOpenSettings={() => {}}
              onOpenFullClipboard={() => {}}
              previewOnly
            />
          </div>

          {/* Save custom copy */}
          <form
            onSubmit={(e) => {
              e.preventDefault();
              const trimmed = newName.trim();
              if (!trimmed) return;
              onCreateCustomTheme(trimmed, activeTheme);
              setNewName('');
            }}
            className="mt-3 flex items-center gap-2"
          >
            <input
              type="text"
              value={newName}
              onChange={(e) => setNewName(e.target.value)}
              placeholder="Save copy as..."
              className="h-11 min-w-0 flex-1 rounded-xl border border-[var(--hairline)] bg-[var(--surface)] px-3.5 text-[14px] text-[var(--ink)] placeholder:text-[var(--ink-muted)] outline-none focus:border-[var(--ink)]"
            />
            <button
              type="submit"
              className="inline-flex h-11 shrink-0 items-center gap-1.5 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)] hover:opacity-90"
            >
              <Plus className="h-4 w-4" />
              Save
            </button>
          </form>
        </div>

        {/* Customization Controls */}
        <div className="rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] p-4 lg:col-span-5">
          <div className="mb-4 flex items-center gap-1 rounded-xl bg-[var(--surface-subtle)] p-1">
            {(
              [
                ['colors', 'Colors'],
                ['geometry', 'Size'],
                ['photo', 'Photo'],
              ] as const
            ).map(([tab, label]) => (
              <button
                key={tab}
                type="button"
                onClick={() => setActiveTab(tab)}
                className={`min-h-[38px] flex-1 rounded-lg text-[13px] transition-colors ${
                  activeTab === tab
                    ? 'bg-[var(--surface)] font-semibold text-[var(--ink)] shadow-sm'
                    : 'text-[var(--ink-muted)] hover:text-[var(--ink)]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          {activeTab === 'colors' && (
            <div className="divide-y divide-[var(--hairline)]">
              {(
                [
                  ['boardBg', 'Background'],
                  ['keyBg', 'Keys'],
                  ['keyText', 'Key text'],
                  ['specialKeyBg', 'Special keys'],
                  ['specialKeyText', 'Special text'],
                  ['accentBg', 'Enter key'],
                  ['accentText', 'Enter text'],
                  ['keyBorderColor', 'Key border'],
                  ['toolbarBg', 'Toolbar'],
                ] as [keyof KeyboardTheme, string][]
              ).map(([prop, label]) => (
                <div key={prop} className="flex min-h-[46px] items-center justify-between py-2">
                  <label htmlFor={`color-${prop}`} className="text-[14px] text-[var(--ink)]">
                    {label}
                  </label>
                  <div className="flex items-center gap-2.5">
                    <span className="font-mono text-[12px] text-[var(--ink-muted)] uppercase">
                      {String(activeTheme[prop])}
                    </span>
                    <input
                      id={`color-${prop}`}
                      type="color"
                      value={String(activeTheme[prop])}
                      onChange={(e) => patchTheme({ [prop]: e.target.value })}
                      className="h-8 w-10 cursor-pointer rounded-lg border border-[var(--hairline)] bg-transparent p-0.5"
                    />
                  </div>
                </div>
              ))}
            </div>
          )}

          {activeTab === 'geometry' && (
            <div className="space-y-5 py-1">
              {(
                [
                  ['boardHeightPx', 'Height', 210, 340, 2, 'px'],
                  ['keyRadius', 'Corner radius', 0, 18, 1, 'px'],
                  ['keyGapX', 'Horizontal gap', 2, 10, 1, 'px'],
                  ['keyGapY', 'Row gap', 3, 14, 1, 'px'],
                  ['fontSizePx', 'Font size', 14, 23, 1, 'px'],
                  ['keyBorderWidth', 'Border width', 0, 2, 0.5, 'px'],
                  ['keyOpacity', 'Key opacity', 0.35, 1, 0.05, ''],
                ] as [keyof KeyboardTheme, string, number, number, number, string][]
              ).map(([prop, label, min, max, step, unit]) => {
                const val = Number(activeTheme[prop]);
                return (
                  <div key={prop}>
                    <div className="mb-1.5 flex items-center justify-between text-[13px]">
                      <label htmlFor={`range-${prop}`} className="text-[var(--ink)]">
                        {label}
                      </label>
                      <span className="font-mono text-[12px] text-[var(--ink-muted)] tabular-nums">
                        {prop === 'keyOpacity' ? `${Math.round(val * 100)}%` : `${val}${unit}`}
                      </span>
                    </div>
                    <input
                      id={`range-${prop}`}
                      type="range"
                      min={min}
                      max={max}
                      step={step}
                      value={val}
                      onChange={(e) => patchTheme({ [prop]: Number(e.target.value) })}
                      className="h-2 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                    />
                  </div>
                );
              })}
            </div>
          )}

          {activeTab === 'photo' && (
            <div className="space-y-4">
              <div className="flex flex-wrap items-center gap-2">
                <input
                  ref={fileRef}
                  type="file"
                  accept="image/png,image/jpeg,image/webp"
                  onChange={handlePhotoUpload}
                  className="hidden"
                />
                <button
                  type="button"
                  onClick={() => fileRef.current?.click()}
                  className="inline-flex h-11 flex-1 items-center justify-center gap-1.5 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)] hover:opacity-90"
                >
                  <Upload className="h-4 w-4" />
                  {activeTheme.photo ? 'Replace photo' : 'Choose photo'}
                </button>
                {activeTheme.photo && (
                  <button
                    type="button"
                    onClick={() => patchTheme({ photo: null, keyOpacity: 1 })}
                    className="inline-flex h-11 items-center rounded-xl border border-[var(--hairline)] px-4 text-[13px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    Remove
                  </button>
                )}
              </div>

              <div className="grid grid-cols-3 gap-2">
                {SAMPLE_PHOTO_BACKGROUNDS.map((sample) => {
                  const selected = activeTheme.photo?.id === sample.id;
                  return (
                    <button
                      key={sample.id}
                      type="button"
                      onClick={() =>
                        patchTheme({
                          photo: { ...sample },
                          keyOpacity: Math.min(activeTheme.keyOpacity, 0.78),
                        })
                      }
                      className={`overflow-hidden rounded-xl border text-left ${
                        selected
                          ? 'border-[var(--ink)]'
                          : 'border-[var(--hairline)] hover:border-[var(--ink-muted)]'
                      }`}
                    >
                      <img
                        src={sample.sourceUrl}
                        alt={sample.label}
                        referrerPolicy="no-referrer"
                        className="h-14 w-full object-cover"
                      />
                      <p className="truncate px-1.5 py-1 text-[11px] text-[var(--ink)]">
                        {sample.label}
                      </p>
                    </button>
                  );
                })}
              </div>

              {activeTheme.photo && (
                <div className="space-y-4 border-t border-[var(--hairline)] pt-4">
                  {(
                    [
                      ['zoom', 'Zoom', 1, 2.2, 0.02, 'x'],
                      ['brightness', 'Brightness', 0.35, 1.45, 0.02, ''],
                      ['blurPx', 'Blur', 0, 16, 1, 'px'],
                      ['scrimOpacity', 'Dimming', 0, 0.85, 0.02, ''],
                    ] as [keyof PhotoBackgroundConfig, string, number, number, number, string][]
                  ).map(([prop, label, min, max, step, unit]) => {
                    const val = Number(activeTheme.photo?.[prop] ?? 0);
                    return (
                      <div key={prop}>
                        <div className="mb-1 flex items-center justify-between text-[13px]">
                          <span>{label}</span>
                          <span className="font-mono text-[12px] text-[var(--ink-muted)] tabular-nums">
                            {prop === 'brightness' || prop === 'scrimOpacity'
                              ? `${Math.round(val * 100)}%`
                              : `${val}${unit}`}
                          </span>
                        </div>
                        <input
                          type="range"
                          min={min}
                          max={max}
                          step={step}
                          value={val}
                          onChange={(e) => patchPhoto({ [prop]: Number(e.target.value) })}
                          className="h-2 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                        />
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
