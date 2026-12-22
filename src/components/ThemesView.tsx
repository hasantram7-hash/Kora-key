import { Plus, RotateCcw, Trash2, Undo2, Upload } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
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
  const [activeTab, setActiveTab] = useState<'photo' | 'appearance' | 'colors' | 'geometry'>('photo');
  const [draft, setDraft] = useState<KeyboardTheme>(activeTheme);
  const [previousPhoto, setPreviousPhoto] = useState<PhotoBackgroundConfig | null>(null);

  useEffect(() => {
    setDraft(activeTheme);
  }, [activeTheme]);

  const hasDraftChanges = JSON.stringify(draft) !== JSON.stringify(activeTheme);

  const patchDraft = (patch: Partial<KeyboardTheme>) => {
    setDraft((prev) => ({ ...prev, ...patch }));
  };

  const patchPhoto = (patch: Partial<PhotoBackgroundConfig>) => {
    setDraft((prev) => {
      if (!prev.photo) return prev;
      return { ...prev, photo: { ...prev.photo, ...patch } };
    });
  };

  const applyDraft = () => {
    onUpdateTheme(draft);
  };

  const cancelDraft = () => {
    setDraft(activeTheme);
  };

  const resetPhotoAdjustments = () => {
    if (!draft.photo) return;
    patchPhoto({
      zoom: 1.05,
      offsetX: 0,
      offsetY: 0,
      brightness: 0.78,
      contrast: 1,
      saturation: 1,
      imageOpacity: 1,
      blurPx: 2,
      scrimOpacity: 0.48,
      scrimColor: '#000000',
      readabilityOverlay: true,
    });
    patchDraft({
      keyOpacity: 0.65,
      specialKeyOpacity: 0.58,
      keyBgEnabled: true,
      autoTextContrast: true,
      textContrast: 1,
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
        // Fallback to in-memory data URL if IndexedDB unavailable
      }
      if (draft.photo) {
        setPreviousPhoto(draft.photo);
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
        contrast: 1,
        saturation: 1,
        imageOpacity: 1,
        blurPx: 2,
        scrimOpacity: 0.48,
        scrimColor: '#000000',
        readabilityOverlay: true,
      };
      patchDraft({
        photo: nextPhoto,
        keyOpacity: Math.min(draft.keyOpacity, 0.72),
        specialKeyOpacity: Math.min(draft.specialKeyOpacity ?? 0.62, 0.62),
        autoTextContrast: true,
      });
      setActiveTab('photo');
    };
    reader.readAsDataURL(file);
    e.target.value = '';
  };

  const restorePreviousPhoto = () => {
    if (!previousPhoto) return;
    const current = draft.photo;
    patchDraft({ photo: previousPhoto });
    setPreviousPhoto(current);
  };

  const removePhoto = () => {
    if (draft.photo) setPreviousPhoto(draft.photo);
    patchDraft({
      photo: null,
      keyOpacity: 1,
      specialKeyOpacity: 1,
      keyBgEnabled: true,
    });
  };

  return (
    <div className="mx-auto max-w-5xl px-3 py-4 sm:px-5 sm:py-6">
      {/* 12 Theme Presets Strip */}
      <div className="mb-4 flex gap-2 overflow-x-auto pb-1">
        {allThemes.map((t) => {
          const active = t.id === activeTheme.id;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => onSelectTheme(t.id)}
              className={`flex w-[106px] shrink-0 flex-col gap-1.5 rounded-2xl border p-2 text-left transition-colors ${
                active
                  ? 'border-[var(--ink)] bg-[var(--surface)]'
                  : 'border-[var(--hairline)] bg-[var(--surface)]/60 hover:border-[var(--ink-muted)]'
              }`}
            >
              <div
                className="relative flex h-10 w-full items-end gap-1 overflow-hidden rounded-lg p-1.5"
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
              <p className="truncate text-[11px] font-medium text-[var(--ink)]">{t.name}</p>
            </button>
          );
        })}
      </div>

      {/* Live Preview + Controls */}
      <div className="grid grid-cols-1 items-start gap-5 lg:grid-cols-12">
        <div className="lg:col-span-7">
          <div className="mb-2 flex items-center justify-between gap-2 px-1">
            <span className="truncate text-[13px] font-semibold text-[var(--ink)]">
              {draft.name}
              {hasDraftChanges && <span className="ml-2 text-[11px] font-normal text-[var(--ink-muted)]">Unsaved</span>}
            </span>
            <div className="flex items-center gap-1.5">
              {hasDraftChanges ? (
                <>
                  <button
                    type="button"
                    onClick={cancelDraft}
                    className="inline-flex min-h-[34px] items-center rounded-lg border border-[var(--hairline)] px-3 text-[12px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    Cancel
                  </button>
                  <button
                    type="button"
                    onClick={applyDraft}
                    className="inline-flex min-h-[34px] items-center rounded-lg bg-[var(--action-bg)] px-3.5 text-[12px] font-semibold text-[var(--action-fg)] hover:opacity-90"
                  >
                    Apply
                  </button>
                </>
              ) : draft.isPreset ? (
                <button
                  type="button"
                  onClick={() => onResetPresetTheme(draft.id)}
                  className="inline-flex min-h-[34px] items-center gap-1 rounded-lg px-2 text-[12px] text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                >
                  <RotateCcw className="h-3.5 w-3.5" />
                  Reset
                </button>
              ) : (
                <button
                  type="button"
                  onClick={() => onDeleteCustomTheme(draft.id)}
                  className="inline-flex min-h-[34px] items-center gap-1 rounded-lg px-2 text-[12px] text-red-400 hover:bg-red-500/10"
                >
                  <Trash2 className="h-3.5 w-3.5" />
                  Delete
                </button>
              )}
            </div>
          </div>

          <div className="overflow-hidden rounded-2xl border border-[var(--hairline)] bg-[var(--surface)]">
            <KoraKeyboard
              theme={draft}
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

          <form
            onSubmit={(e) => {
              e.preventDefault();
              const trimmed = newName.trim();
              if (!trimmed) return;
              onCreateCustomTheme(trimmed, draft);
              setNewName('');
            }}
            className="mt-3 flex items-center gap-2"
          >
            <input
              type="text"
              value={newName}
              onChange={(e) => setNewName(e.target.value)}
              placeholder="Save copy as custom theme..."
              className="h-10 min-w-0 flex-1 rounded-xl border border-[var(--hairline)] bg-[var(--surface)] px-3 text-[13px] text-[var(--ink)] placeholder:text-[var(--ink-muted)] outline-none focus:border-[var(--ink)]"
            />
            <button
              type="submit"
              className="inline-flex h-10 shrink-0 items-center gap-1 rounded-xl bg-[var(--action-bg)] px-3.5 text-[12px] font-semibold text-[var(--action-fg)] hover:opacity-90"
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
                ['photo', 'Photo'],
                ['appearance', 'Keys'],
                ['colors', 'Colors'],
                ['geometry', 'Size'],
              ] as const
            ).map(([tab, label]) => (
              <button
                key={tab}
                type="button"
                onClick={() => setActiveTab(tab)}
                className={`min-h-[36px] flex-1 rounded-lg text-[12px] transition-colors ${
                  activeTab === tab
                    ? 'bg-[var(--surface)] font-semibold text-[var(--ink)] shadow-sm'
                    : 'text-[var(--ink-muted)] hover:text-[var(--ink)]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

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
                  className="inline-flex h-10 flex-1 items-center justify-center gap-1.5 rounded-xl bg-[var(--action-bg)] px-3.5 text-[12px] font-semibold text-[var(--action-fg)] hover:opacity-90"
                >
                  <Upload className="h-3.5 w-3.5" />
                  {draft.photo ? 'Replace photo' : 'Choose photo'}
                </button>
                {previousPhoto && (
                  <button
                    type="button"
                    onClick={restorePreviousPhoto}
                    className="inline-flex h-10 items-center gap-1 rounded-xl border border-[var(--hairline)] px-3 text-[12px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    <Undo2 className="h-3.5 w-3.5" />
                    Restore
                  </button>
                )}
                {draft.photo && (
                  <button
                    type="button"
                    onClick={removePhoto}
                    className="inline-flex h-10 items-center rounded-xl border border-[var(--hairline)] px-3 text-[12px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                  >
                    Remove
                  </button>
                )}
              </div>

              <div className="grid grid-cols-3 gap-2">
                {SAMPLE_PHOTO_BACKGROUNDS.map((sample) => {
                  const selected = draft.photo?.id === sample.id;
                  return (
                    <button
                      key={sample.id}
                      type="button"
                      onClick={() => {
                        if (draft.photo) setPreviousPhoto(draft.photo);
                        patchDraft({
                          photo: { ...sample },
                          keyOpacity: Math.min(draft.keyOpacity, 0.72),
                          specialKeyOpacity: Math.min(draft.specialKeyOpacity ?? 0.62, 0.62),
                          autoTextContrast: true,
                        });
                      }}
                      className={`overflow-hidden rounded-xl border text-left ${
                        selected ? 'border-[var(--ink)]' : 'border-[var(--hairline)] hover:border-[var(--ink-muted)]'
                      }`}
                    >
                      <img
                        src={sample.sourceUrl}
                        alt={sample.label}
                        referrerPolicy="no-referrer"
                        className="h-12 w-full object-cover"
                      />
                      <p className="truncate px-1.5 py-1 text-[11px] text-[var(--ink)]">{sample.label}</p>
                    </button>
                  );
                })}
              </div>

              {draft.photo && (
                <div className="space-y-3.5 border-t border-[var(--hairline)] pt-3.5">
                  <div className="flex items-center justify-between">
                    <span className="text-[12px] font-medium text-[var(--ink-muted)]">Photo Adjustments</span>
                    <button
                      type="button"
                      onClick={resetPhotoAdjustments}
                      className="text-[11px] text-[var(--ink-muted)] underline underline-offset-2 hover:text-[var(--ink)]"
                    >
                      Reset
                    </button>
                  </div>
                  {(
                    [
                      ['zoom', 'Zoom', 1, 2.5, 0.05, 'x'],
                      ['offsetX', 'Horizontal position', -50, 50, 1, '%'],
                      ['offsetY', 'Vertical position', -50, 50, 1, '%'],
                      ['brightness', 'Brightness', 0.3, 1.5, 0.02, ''],
                      ['contrast', 'Contrast', 0.5, 1.8, 0.02, ''],
                      ['saturation', 'Saturation', 0, 1.8, 0.02, ''],
                      ['blurPx', 'Blur', 0, 20, 1, 'px'],
                      ['imageOpacity', 'Image opacity', 0.1, 1, 0.02, ''],
                      ['scrimOpacity', 'Background dim', 0, 0.85, 0.02, ''],
                    ] as [keyof PhotoBackgroundConfig, string, number, number, number, string][]
                  ).map(([prop, label, min, max, step, unit]) => {
                    const raw = draft.photo?.[prop];
                    const val = typeof raw === 'number' ? raw : prop === 'contrast' || prop === 'saturation' || prop === 'imageOpacity' ? 1 : 0;
                    const display =
                      prop === 'brightness' || prop === 'contrast' || prop === 'saturation' || prop === 'imageOpacity' || prop === 'scrimOpacity'
                        ? `${Math.round(val * 100)}%`
                        : `${val}${unit}`;
                    return (
                      <div key={prop}>
                        <div className="mb-1 flex items-center justify-between text-[12px]">
                          <span>{label}</span>
                          <span className="font-mono text-[11px] text-[var(--ink-muted)] tabular-nums">{display}</span>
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

                  <div className="flex gap-2 pt-1">
                    <button
                      type="button"
                      onClick={() => patchPhoto({ scrimColor: '#000000' })}
                      className={`h-9 flex-1 rounded-lg border text-[12px] font-medium ${
                        draft.photo.scrimColor === '#000000'
                          ? 'border-[var(--ink)] bg-[var(--action-bg)] text-[var(--action-fg)]'
                          : 'border-[var(--hairline)] text-[var(--ink-muted)]'
                      }`}
                    >
                      Dark overlay
                    </button>
                    <button
                      type="button"
                      onClick={() => patchPhoto({ scrimColor: '#ffffff' })}
                      className={`h-9 flex-1 rounded-lg border text-[12px] font-medium ${
                        draft.photo.scrimColor === '#ffffff'
                          ? 'border-[var(--ink)] bg-[var(--action-bg)] text-[var(--action-fg)]'
                          : 'border-[var(--hairline)] text-[var(--ink-muted)]'
                      }`}
                    >
                      Light overlay
                    </button>
                  </div>

                  <label className="flex min-h-[38px] cursor-pointer items-center justify-between text-[13px]">
                    <span>Readability shadow</span>
                    <input
                      type="checkbox"
                      checked={draft.photo.readabilityOverlay}
                      onChange={(e) => patchPhoto({ readabilityOverlay: e.target.checked })}
                      className="h-4 w-4 accent-[var(--ink)]"
                    />
                  </label>
                </div>
              )}
            </div>
          )}

          {activeTab === 'appearance' && (
            <div className="space-y-4">
              <label className="flex min-h-[40px] cursor-pointer items-center justify-between text-[13px]">
                <span>Key backgrounds</span>
                <input
                  type="checkbox"
                  checked={draft.keyBgEnabled ?? true}
                  onChange={(e) => patchDraft({ keyBgEnabled: e.target.checked })}
                  className="h-4 w-4 accent-[var(--ink)]"
                />
              </label>
              <label className="flex min-h-[40px] cursor-pointer items-center justify-between text-[13px]">
                <span>Auto dark/light text contrast</span>
                <input
                  type="checkbox"
                  checked={draft.autoTextContrast ?? false}
                  onChange={(e) => patchDraft({ autoTextContrast: e.target.checked })}
                  className="h-4 w-4 accent-[var(--ink)]"
                />
              </label>
              {(
                [
                  ['keyOpacity', 'Key transparency', 0, 1, 0.02],
                  ['specialKeyOpacity', 'Special key opacity', 0, 1, 0.02],
                  ['textContrast', 'Text contrast', 0.5, 1, 0.02],
                ] as const
              ).map(([prop, label, min, max, step]) => {
                const val = Number(draft[prop] ?? 1);
                return (
                  <div key={prop}>
                    <div className="mb-1 flex items-center justify-between text-[12px]">
                      <span>{label}</span>
                      <span className="font-mono text-[11px] text-[var(--ink-muted)] tabular-nums">
                        {Math.round(val * 100)}%
                      </span>
                    </div>
                    <input
                      type="range"
                      min={min}
                      max={max}
                      step={step}
                      value={val}
                      onChange={(e) => patchDraft({ [prop]: Number(e.target.value) })}
                      className="h-1.5 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                    />
                  </div>
                );
              })}
            </div>
          )}

          {activeTab === 'colors' && (
            <div className="divide-y divide-[var(--hairline)]">
              {(
                [
                  ['boardBg', 'Background'],
                  ['keyBg', 'Keys'],
                  ['keyText', 'Key text'],
                  ['specialKeyBg', 'Special keys'],
                  ['specialKeyText', 'Special text'],
                  ['accentBg', 'Accent / Enter'],
                  ['accentText', 'Accent text'],
                  ['keyBorderColor', 'Key border'],
                  ['toolbarBg', 'Toolbar'],
                ] as [keyof KeyboardTheme, string][]
              ).map(([prop, label]) => (
                <div key={prop} className="flex min-h-[44px] items-center justify-between py-1.5">
                  <label htmlFor={`color-${prop}`} className="text-[13px] text-[var(--ink)]">
                    {label}
                  </label>
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-[11px] uppercase text-[var(--ink-muted)]">
                      {String(draft[prop])}
                    </span>
                    <input
                      id={`color-${prop}`}
                      type="color"
                      value={String(draft[prop])}
                      onChange={(e) => patchDraft({ [prop]: e.target.value })}
                      className="h-7 w-9 cursor-pointer rounded-md border border-[var(--hairline)] bg-transparent p-0.5"
                    />
                  </div>
                </div>
              ))}
            </div>
          )}

          {activeTab === 'geometry' && (
            <div className="space-y-4 py-1">
              {(
                [
                  ['boardHeightPx', 'Height', 220, 340, 2, 'px'],
                  ['keyRadius', 'Corner radius', 0, 16, 1, 'px'],
                  ['keyGapX', 'Horizontal gap', 1, 10, 1, 'px'],
                  ['keyGapY', 'Row gap', 2, 12, 1, 'px'],
                  ['fontSizePx', 'Font size', 13, 22, 1, 'px'],
                  ['keyBorderWidth', 'Border width', 0, 2, 0.5, 'px'],
                ] as [keyof KeyboardTheme, string, number, number, number, string][]
              ).map(([prop, label, min, max, step, unit]) => {
                const val = Number(draft[prop]);
                return (
                  <div key={prop}>
                    <div className="mb-1 flex items-center justify-between text-[12px]">
                      <label htmlFor={`range-${prop}`} className="text-[var(--ink)]">
                        {label}
                      </label>
                      <span className="font-mono text-[11px] text-[var(--ink-muted)] tabular-nums">
                        {val}
                        {unit}
                      </span>
                    </div>
                    <input
                      id={`range-${prop}`}
                      type="range"
                      min={min}
                      max={max}
                      step={step}
                      value={val}
                      onChange={(e) => patchDraft({ [prop]: Number(e.target.value) })}
                      className="h-1.5 w-full cursor-pointer appearance-none rounded-full bg-[var(--hairline)] accent-[var(--ink)]"
                    />
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
