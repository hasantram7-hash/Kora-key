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
  const [uploadNotice, setUploadNotice] = useState<string | null>(null);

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
    if (!file) return;
    if (!file.type.startsWith('image/')) {
      setUploadNotice('Please select a PNG, JPEG, or WebP image file.');
      return;
    }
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
      setUploadNotice(`Applied “${nextPhoto.label}” locally. It never leaves this device.`);
    };
    reader.readAsDataURL(file);
    e.target.value = '';
  };

  return (
    <div className="mx-auto max-w-[1400px] px-4 py-6 sm:px-6 lg:py-8">
      <div className="mb-6 flex flex-col gap-4 border-b border-[var(--hairline)] pb-5 md:flex-row md:items-end md:justify-between">
        <div>
          <p className="text-[12px] text-[var(--ink-muted)]">
            Local theme engine · Selected photos stay on device
          </p>
          <h1 className="mt-1 text-[28px] font-semibold tracking-tight text-[var(--ink)] sm:text-[32px]">
            Themes & photo backgrounds
          </h1>
        </div>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            const trimmed = newName.trim();
            if (!trimmed) return;
            onCreateCustomTheme(trimmed, activeTheme);
            setNewName('');
          }}
          className="flex items-center gap-2"
        >
          <input
            type="text"
            value={newName}
            onChange={(e) => setNewName(e.target.value)}
            placeholder="New custom theme name…"
            className="h-[38px] w-48 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 text-[13px] text-[var(--ink)] placeholder:text-[var(--ink-muted)] outline-none focus:border-[var(--ink)] sm:w-56"
          />
          <button
            type="submit"
            className="inline-flex h-[38px] items-center gap-1.5 rounded-md bg-[var(--action-bg)] px-3.5 text-[13px] font-semibold text-[var(--action-fg)] whitespace-nowrap hover:opacity-90"
          >
            <Plus className="h-4 w-4" />
            Save copy
          </button>
        </form>
      </div>

      {/* Preset & Custom Gallery Strip */}
      <div className="mb-8 grid grid-cols-2 gap-3 sm:grid-cols-4 lg:grid-cols-8">
        {allThemes.map((t) => {
          const active = t.id === activeTheme.id;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => onSelectTheme(t.id)}
              className={`group flex flex-col gap-2 rounded-lg border p-2 text-left transition-colors ${
                active
                  ? 'border-[var(--ink)] bg-[var(--surface)]'
                  : 'border-[var(--hairline)] bg-[var(--surface)]/60 hover:border-[var(--ink-muted)]'
              }`}
            >
              <div
                className="relative flex h-12 w-full items-end gap-1 overflow-hidden rounded p-1.5"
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
                <span className="relative h-3.5 flex-1 rounded-sm" style={{ backgroundColor: t.keyBg, opacity: t.keyOpacity }} />
                <span className="relative h-3.5 flex-1 rounded-sm" style={{ backgroundColor: t.keyBg, opacity: t.keyOpacity }} />
                <span className="relative h-3.5 w-5 rounded-sm" style={{ backgroundColor: t.accentBg }} />
              </div>
              <div className="min-w-0">
                <p className="truncate text-[12px] font-medium text-[var(--ink)]">{t.name}</p>
                <p className="text-[11px] text-[var(--ink-muted)]">
                  {t.isPreset ? 'Preset' : 'Custom'}
                  {t.photo ? ' · Photo' : ''}
                </p>
              </div>
            </button>
          );
        })}
      </div>

      {/* Live Preview + Editor Split */}
      <div className="grid grid-cols-1 items-start gap-8 lg:grid-cols-12">
        {/* Live Keyboard Preview */}
        <div className="lg:col-span-7">
          <div className="mb-3 flex items-center justify-between">
            <div className="text-[13px] font-medium text-[var(--ink)]">
              Live preview · {activeTheme.name}
            </div>
            <div className="flex items-center gap-3">
              {activeTheme.isPreset ? (
                <button
                  type="button"
                  onClick={() => onResetPresetTheme(activeTheme.id)}
                  className="inline-flex items-center gap-1 text-[12px] text-[var(--ink-muted)] hover:text-[var(--ink)]"
                >
                  <RotateCcw className="h-3.5 w-3.5" />
                  Reset preset
                </button>
              ) : (
                <button
                  type="button"
                  onClick={() => onDeleteCustomTheme(activeTheme.id)}
                  className="inline-flex items-center gap-1 text-[12px] text-red-700 dark:text-red-400 hover:underline"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                  Delete custom
                </button>
              )}
            </div>
          </div>

          <div className="overflow-hidden rounded-[22px] border border-[var(--hairline)] bg-[var(--surface)] shadow-sm">
            <div className="border-b border-[var(--hairline)] bg-[var(--canvas)] px-4 py-3 text-[13px] text-[var(--ink-muted)]">
              Tap keys below to test contrast, spacing, and sound against this theme.
            </div>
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

          <div className="mt-4 flex flex-wrap items-center gap-x-5 gap-y-1 text-[12px] text-[var(--ink-muted)] tabular-nums">
            <span>Height {activeTheme.boardHeightPx}px</span>
            <span>Radius {activeTheme.keyRadius}px</span>
            <span>Gap {activeTheme.keyGapX}/{activeTheme.keyGapY}px</span>
            <span>Font {activeTheme.fontSizePx}px</span>
            <span>Opacity {Math.round(activeTheme.keyOpacity * 100)}%</span>
          </div>
        </div>

        {/* Controls Column */}
        <div className="lg:col-span-5">
          <div className="mb-5 flex items-center gap-1 rounded-lg bg-[var(--surface-subtle)] p-1">
            {(
              [
                ['colors', 'Colors'],
                ['geometry', 'Geometry'],
                ['photo', 'Photo background'],
              ] as const
            ).map(([tab, label]) => (
              <button
                key={tab}
                type="button"
                onClick={() => setActiveTab(tab)}
                className={`flex-1 rounded-md py-2 text-[13px] whitespace-nowrap transition-colors ${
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
            <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
              {(
                [
                  ['boardBg', 'Keyboard background'],
                  ['keyBg', 'Key surface'],
                  ['keyText', 'Key text'],
                  ['specialKeyBg', 'Special key surface'],
                  ['specialKeyText', 'Special key text'],
                  ['accentBg', 'Enter / active key'],
                  ['accentText', 'Enter / active text'],
                  ['keyBorderColor', 'Key border'],
                  ['toolbarBg', 'Toolbar surface'],
                  ['suggestionBg', 'Suggestion strip'],
                  ['pressedBg', 'Pressed state'],
                ] as [keyof KeyboardTheme, string][]
              ).map(([prop, label]) => (
                <div key={prop} className="flex items-center justify-between py-2.5">
                  <label htmlFor={`color-${prop}`} className="text-[13px] text-[var(--ink)]">
                    {label}
                  </label>
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-[12px] text-[var(--ink-muted)] uppercase">
                      {String(activeTheme[prop])}
                    </span>
                    <input
                      id={`color-${prop}`}
                      type="color"
                      value={String(activeTheme[prop])}
                      onChange={(e) => patchTheme({ [prop]: e.target.value })}
                      className="h-7 w-9 cursor-pointer rounded border border-[var(--hairline)] bg-transparent p-0.5"
                    />
                  </div>
                </div>
              ))}
              <div className="flex items-center justify-between py-3">
                <span className="text-[13px] text-[var(--ink)]">Tone polarity</span>
                <div className="flex gap-1.5">
                  <button
                    type="button"
                    onClick={() => patchTheme({ isDark: true })}
                    className={`rounded border px-3 py-1 text-[12px] ${
                      activeTheme.isDark
                        ? 'border-[var(--ink)] bg-[var(--action-bg)] text-[var(--action-fg)]'
                        : 'border-[var(--hairline)] text-[var(--ink-muted)]'
                    }`}
                  >
                    Dark keys
                  </button>
                  <button
                    type="button"
                    onClick={() => patchTheme({ isDark: false })}
                    className={`rounded border px-3 py-1 text-[12px] ${
                      !activeTheme.isDark
                        ? 'border-[var(--ink)] bg-[var(--action-bg)] text-[var(--action-fg)]'
                        : 'border-[var(--hairline)] text-[var(--ink-muted)]'
                    }`}
                  >
                    Light keys
                  </button>
                </div>
              </div>
            </div>
          )}

          {activeTab === 'geometry' && (
            <div className="space-y-5">
              {(
                [
                  ['keyRadius', 'Corner radius', 0, 18, 1, 'px'],
                  ['keyBorderWidth', 'Key border width', 0, 2, 0.5, 'px'],
                  ['keyGapX', 'Horizontal key spacing', 2, 10, 1, 'px'],
                  ['keyGapY', 'Vertical row spacing', 3, 14, 1, 'px'],
                  ['boardHeightPx', 'Keyboard height', 210, 340, 2, 'px'],
                  ['fontSizePx', 'Key font size', 14, 23, 1, 'px'],
                  ['keyOpacity', 'Key transparency', 0.35, 1, 0.05, ''],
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
                      className="h-1.5 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                    />
                  </div>
                );
              })}
            </div>
          )}

          {activeTab === 'photo' && (
            <div className="space-y-5">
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
                  className="inline-flex items-center gap-1.5 rounded-md bg-[var(--action-bg)] px-3.5 py-2 text-[13px] font-semibold text-[var(--action-fg)] hover:opacity-90"
                >
                  <Upload className="h-4 w-4" />
                  {activeTheme.photo ? 'Replace photo' : 'Choose local photo'}
                </button>
                {activeTheme.photo && (
                  <button
                    type="button"
                    onClick={() => patchTheme({ photo: null, keyOpacity: 1 })}
                    className="rounded-md border border-[var(--hairline)] px-3 py-2 text-[13px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    Remove photo
                  </button>
                )}
              </div>
              {uploadNotice && (
                <p className="text-[12px] text-[var(--ink-muted)]">{uploadNotice}</p>
              )}

              <div>
                <p className="mb-2 text-[12px] text-[var(--ink-muted)]">
                  Bundled monochrome textures
                </p>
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
                        className={`overflow-hidden rounded-md border text-left ${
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
              </div>

              {activeTheme.photo && (
                <div className="space-y-4 border-t border-[var(--hairline)] pt-4">
                  {(
                    [
                      ['zoom', 'Zoom', 1, 2.2, 0.02, 'x'],
                      ['offsetX', 'Horizontal position', -50, 50, 1, '%'],
                      ['offsetY', 'Vertical position', -50, 50, 1, '%'],
                      ['brightness', 'Brightness', 0.35, 1.45, 0.02, ''],
                      ['blurPx', 'Blur', 0, 16, 1, 'px'],
                      ['scrimOpacity', 'Background dimming', 0, 0.85, 0.02, ''],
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
                          className="h-1.5 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                        />
                      </div>
                    );
                  })}

                  <div className="flex items-center justify-between">
                    <span className="text-[13px]">Overlay tint</span>
                    <div className="flex gap-1.5">
                      {(['#000000', '#ffffff'] as const).map((color) => (
                        <button
                          key={color}
                          type="button"
                          onClick={() => patchPhoto({ scrimColor: color })}
                          className={`rounded border px-3 py-1 text-[12px] ${
                            activeTheme.photo?.scrimColor === color
                              ? 'border-[var(--ink)] bg-[var(--action-bg)] text-[var(--action-fg)]'
                              : 'border-[var(--hairline)] text-[var(--ink-muted)]'
                          }`}
                        >
                          {color === '#000000' ? 'Dark scrim' : 'Light scrim'}
                        </button>
                      ))}
                    </div>
                  </div>

                  <label className="flex cursor-pointer items-center justify-between">
                    <span className="text-[13px]">Readability key text shadow</span>
                    <input
                      type="checkbox"
                      checked={activeTheme.photo.readabilityOverlay}
                      onChange={(e) => patchPhoto({ readabilityOverlay: e.target.checked })}
                      className="h-4 w-4 accent-[var(--ink)]"
                    />
                  </label>
                </div>
              )}

              <p className="text-[12px] leading-relaxed text-[var(--ink-muted)]">
                On Android, Kora Keys uses the system Photo Picker (`PickVisualMedia`) so no
                full-gallery permission is requested. Selected photos remain inside app-private
                storage and are never uploaded.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
