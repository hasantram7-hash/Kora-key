/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import JSZip from 'jszip';
import { useEffect, useMemo, useRef, useState } from 'react';
import { AndroidDocsView } from './components/AndroidDocsView';
import { ClipboardView } from './components/ClipboardView';
import { OnboardingModal } from './components/OnboardingModal';
import { SettingsView } from './components/SettingsView';
import { StudioView } from './components/StudioView';
import { ThemesView } from './components/ThemesView';
import { TopNav } from './components/TopNav';
import { ANDROID_PROJECT_FILES } from './data/androidBundle';
import { INPUT_TYPE_META } from './data/keyboardLayouts';
import {
  DEFAULT_CLIPBOARD_ENTRIES,
  DEFAULT_FOLDERS,
  DEFAULT_PERSONAL_DICTIONARY,
  DEFAULT_SETTINGS,
  DEFAULT_SHORTCUTS,
  PRESET_THEMES,
} from './data/presets';
import {
  clearAllVaultBlobs,
  deleteLocalBlob,
  detectClipboardCategory,
  encryptLocalText,
  getLocalBlob,
  loadJson,
  putLocalBlob,
  saveJson,
} from './lib/storage';
import type {
  AppRoute,
  AppSettings,
  ClipboardEntry,
  ClipboardFolder,
  KeyboardTheme,
  TextShortcut,
} from './types';

const STORAGE_KEYS = {
  settings: 'kora_keys_settings_v1',
  themes: 'kora_keys_themes_v1',
  clipboard: 'kora_keys_clipboard_v1',
  folders: 'kora_keys_folders_v1',
  shortcuts: 'kora_keys_shortcuts_v1',
  dictionary: 'kora_keys_dictionary_v1',
};

interface SimulatedMessage {
  id: string;
  kind: 'text' | 'image';
  text: string;
  imageUrl?: string;
  imageTitle?: string;
  fieldLabel: string;
  timestamp: string;
}

export default function App() {
  const [route, setRoute] = useState<AppRoute>('studio');
  const [settings, setSettings] = useState<AppSettings>(() => ({
    ...DEFAULT_SETTINGS,
    ...loadJson<Partial<AppSettings>>(STORAGE_KEYS.settings, {}),
    sound: {
      ...DEFAULT_SETTINGS.sound,
      ...(loadJson<Partial<AppSettings>>(STORAGE_KEYS.settings, {}).sound ?? {}),
    },
  }));
  const [themes, setThemes] = useState<KeyboardTheme[]>(() => {
    const saved = loadJson<KeyboardTheme[]>(STORAGE_KEYS.themes, []);
    return saved.length > 0 ? saved : PRESET_THEMES;
  });
  const [clipboardEntries, setClipboardEntries] = useState<ClipboardEntry[]>(() => {
    const saved = loadJson<ClipboardEntry[]>(STORAGE_KEYS.clipboard, DEFAULT_CLIPBOARD_ENTRIES);
    const now = Date.now();
    return saved.filter((item) => item.pinned || !item.expiresAt || item.expiresAt > now);
  });
  const [folders, setFolders] = useState<ClipboardFolder[]>(() =>
    loadJson<ClipboardFolder[]>(STORAGE_KEYS.folders, DEFAULT_FOLDERS)
  );
  const [shortcuts, setShortcuts] = useState<TextShortcut[]>(() =>
    loadJson<TextShortcut[]>(STORAGE_KEYS.shortcuts, DEFAULT_SHORTCUTS)
  );
  const [personalDictionary, setPersonalDictionary] = useState<string[]>(() =>
    loadJson<string[]>(STORAGE_KEYS.dictionary, DEFAULT_PERSONAL_DICTIONARY)
  );

  const [imageBlobCache, setImageBlobCache] = useState<Record<string, string>>({});
  const [textValue, setTextValue] = useState('');
  const [selectionStart, setSelectionStart] = useState(0);
  const [selectionEnd, setSelectionEnd] = useState(0);
  const [incognitoActive, setIncognitoActive] = useState<boolean>(settings.incognitoDefault);
  const [messages, setMessages] = useState<SimulatedMessage[]>([]);
  const [lastAutocorrect, setLastAutocorrect] = useState<{
    original: string;
    replacement: string;
  } | null>(null);
  const [statusBanner, setStatusBanner] = useState<string | null>(null);
  const [onboardingOpen, setOnboardingOpen] = useState(false);
  const [exporting, setExporting] = useState(false);
  const bannerTimerRef = useRef<number | null>(null);

  const showBanner = (message: string) => {
    setStatusBanner(message);
    if (bannerTimerRef.current) window.clearTimeout(bannerTimerRef.current);
    bannerTimerRef.current = window.setTimeout(() => setStatusBanner(null), 4200);
  };

  // Sync dual-theme shell class on <html>
  useEffect(() => {
    const root = document.documentElement;
    if (settings.shellAppearance === 'dark') {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
  }, [settings.shellAppearance]);

  // Persist local state
  useEffect(() => saveJson(STORAGE_KEYS.settings, settings), [settings]);
  useEffect(() => saveJson(STORAGE_KEYS.themes, themes), [themes]);
  useEffect(() => saveJson(STORAGE_KEYS.clipboard, clipboardEntries), [clipboardEntries]);
  useEffect(() => saveJson(STORAGE_KEYS.folders, folders), [folders]);
  useEffect(() => saveJson(STORAGE_KEYS.shortcuts, shortcuts), [shortcuts]);
  useEffect(() => saveJson(STORAGE_KEYS.dictionary, personalDictionary), [personalDictionary]);

  // Hydrate image blobs from IndexedDB on load
  useEffect(() => {
    let cancelled = false;
    const keys = clipboardEntries
      .filter((e) => e.kind === 'image' && e.imageBlobKey)
      .map((e) => e.imageBlobKey!);

    keys.forEach((key) => {
      if (imageBlobCache[key]) return;
      getLocalBlob(key)
        .then((dataUrl) => {
          if (!cancelled && dataUrl) {
            setImageBlobCache((prev) => ({ ...prev, [key]: dataUrl }));
          }
        })
        .catch(() => {
          // IndexedDB unavailable
        });
    });

    return () => {
      cancelled = true;
    };
  }, [clipboardEntries, imageBlobCache]);

  const activeTheme = useMemo(
    () => themes.find((t) => t.id === settings.activeThemeId) ?? themes[0] ?? PRESET_THEMES[0],
    [themes, settings.activeThemeId]
  );

  const updateSettings = (patch: Partial<AppSettings>) => {
    setSettings((prev) => ({ ...prev, ...patch }));
  };

  const updateSound = (patch: Partial<AppSettings['sound']>) => {
    setSettings((prev) => ({ ...prev, sound: { ...prev.sound, ...patch } }));
  };

  // Text editing operations mirroring Android InputConnection
  const handleInsertText = (insertion: string) => {
    setLastAutocorrect(null);
    const before = textValue.slice(0, selectionStart);
    const after = textValue.slice(selectionEnd);
    const next = before + insertion + after;
    const nextCursor = before.length + insertion.length;
    setTextValue(next);
    setSelectionStart(nextCursor);
    setSelectionEnd(nextCursor);
  };

  const handleReplaceBeforeCursor = (charsToRemove: number, replacement: string) => {
    const start = Math.max(0, selectionStart - charsToRemove);
    const original = textValue.slice(start, selectionStart);
    const before = textValue.slice(0, start);
    const after = textValue.slice(selectionEnd);
    const next = before + replacement + after;
    const nextCursor = before.length + replacement.length;
    setTextValue(next);
    setSelectionStart(nextCursor);
    setSelectionEnd(nextCursor);

    if (
      original.trim().length > 1 &&
      replacement.trim().toLowerCase() !== original.trim().toLowerCase() &&
      !replacement.includes('\n') &&
      !original.startsWith(';;')
    ) {
      setLastAutocorrect({ original: original.trim(), replacement: replacement.trim() });
    } else {
      setLastAutocorrect(null);
    }
  };

  const handleUndoAutocorrect = () => {
    if (!lastAutocorrect) return;
    const target = lastAutocorrect.replacement + ' ';
    if (textValue.slice(0, selectionStart).endsWith(target)) {
      handleReplaceBeforeCursor(target.length, lastAutocorrect.original + ' ');
    }
    setLastAutocorrect(null);
  };

  const handleBackspace = () => {
    setLastAutocorrect(null);
    if (selectionEnd > selectionStart) {
      const next = textValue.slice(0, selectionStart) + textValue.slice(selectionEnd);
      setTextValue(next);
      setSelectionEnd(selectionStart);
      return;
    }
    if (selectionStart === 0) return;
    const prevSlice = Array.from(textValue.slice(0, selectionStart));
    prevSlice.pop();
    const nextBefore = prevSlice.join('');
    const next = nextBefore + textValue.slice(selectionStart);
    setTextValue(next);
    setSelectionStart(nextBefore.length);
    setSelectionEnd(nextBefore.length);
  };

  const handleEnter = () => {
    if (settings.activeInputType === 'multiline') {
      handleInsertText('\n');
      return;
    }
    if (!textValue.trim()) return;
    const meta = INPUT_TYPE_META[settings.activeInputType];
    const displayText = meta.isSensitive ? '•'.repeat(Math.min(12, textValue.length)) : textValue;
    setMessages((prev) => [
      ...prev,
      {
        id: `msg_${Date.now()}`,
        kind: 'text',
        text: displayText,
        fieldLabel: meta.label,
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      },
    ]);
    if (meta.isSensitive) {
      showBanner('Password submitted in simulator. Not learned or saved to clipboard.');
    }
    setTextValue('');
    setSelectionStart(0);
    setSelectionEnd(0);
  };

  const handleMoveCursor = (delta: number) => {
    const next = Math.max(0, Math.min(textValue.length, selectionStart + delta));
    setSelectionStart(next);
    setSelectionEnd(next);
  };

  const handleSelectAll = () => {
    setSelectionStart(0);
    setSelectionEnd(textValue.length);
  };

  const addTextClip = async (
    title: string,
    content: string,
    folderId: string | null,
    pinned: boolean
  ) => {
    const now = Date.now();
    const encrypted = settings.encryptSensitiveClips
      ? await encryptLocalText(content)
      : null;

    const entry: ClipboardEntry = {
      id: `clip_${now}_${Math.random().toString(36).slice(2, 6)}`,
      kind: 'text',
      title: title.trim() || content.trim().slice(0, 32),
      content,
      category: detectClipboardCategory(content),
      pinned,
      pinOrder: pinned ? clipboardEntries.filter((e) => e.pinned).length : 0,
      favorite: false,
      folderId,
      createdAt: now,
      expiresAt:
        pinned || settings.clipboardExpiryHours === 0
          ? null
          : now + settings.clipboardExpiryHours * 60 * 60 * 1000,
      encrypted: Boolean(encrypted),
      encryptedPayload: encrypted?.payload,
      iv: encrypted?.iv,
    };

    setClipboardEntries((prev) => {
      const pinnedItems = prev.filter((e) => e.pinned);
      const historyItems = prev.filter((e) => !e.pinned);
      const nextHistory = pinned
        ? historyItems
        : [entry, ...historyItems].slice(0, settings.clipboardHistoryLimit);
      return pinned ? [...pinnedItems, entry, ...historyItems] : [...pinnedItems, ...nextHistory];
    });
  };

  const handleCopyToClipboard = (text: string, fromSensitive: boolean) => {
    if (fromSensitive || incognitoActive) {
      showBanner(
        fromSensitive
          ? 'Blocked: password-field text is never saved to clipboard history.'
          : 'Incognito active: copied text was not saved to clipboard history.'
      );
      return;
    }
    try {
      navigator.clipboard?.writeText(text).catch(() => {});
    } catch {
      // Ignore iframe clipboard restriction
    }
    void addTextClip(text.slice(0, 32), text, null, false);
    showBanner('Saved to local clipboard vault.');
  };

  const handleCutSelection = () => {
    if (selectionEnd <= selectionStart) return;
    const selected = textValue.slice(selectionStart, selectionEnd);
    handleCopyToClipboard(selected, INPUT_TYPE_META[settings.activeInputType].isSensitive);
    const next = textValue.slice(0, selectionStart) + textValue.slice(selectionEnd);
    setTextValue(next);
    setSelectionEnd(selectionStart);
  };

  const handleImportImage = (file: File, customTitle?: string) => {
    const reader = new FileReader();
    reader.onload = async () => {
      const dataUrl = typeof reader.result === 'string' ? reader.result : '';
      if (!dataUrl) return;

      const dims = await new Promise<string>((resolve) => {
        const img = new Image();
        img.onload = () => resolve(`${img.naturalWidth}×${img.naturalHeight}`);
        img.onerror = () => resolve('unknown');
        img.src = dataUrl;
      });

      const blobKey = `clip_img_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`;
      try {
        await putLocalBlob(blobKey, dataUrl);
      } catch {
        // Fallback to in-memory cache
      }
      setImageBlobCache((prev) => ({ ...prev, [blobKey]: dataUrl }));

      const now = Date.now();
      const entry: ClipboardEntry = {
        id: `clip_${now}_${Math.random().toString(36).slice(2, 6)}`,
        kind: 'image',
        title: customTitle || file.name.replace(/\.[^.]+$/, '') || 'Imported screenshot',
        content: '',
        category: 'image',
        pinned: false,
        pinOrder: 0,
        favorite: false,
        folderId: null,
        createdAt: now,
        expiresAt:
          settings.clipboardExpiryHours === 0
            ? null
            : now + settings.clipboardExpiryHours * 60 * 60 * 1000,
        imageMime: file.type || 'image/png',
        imageBlobKey: blobKey,
        imageSizeBytes: file.size,
        imageDimensions: dims,
      };
      setClipboardEntries((prev) => [entry, ...prev]);
      showBanner(`Imported “${entry.title}” locally into the image clipboard.`);
    };
    reader.readAsDataURL(file);
  };

  const handlePasteClipboard = (entry: ClipboardEntry) => {
    const meta = INPUT_TYPE_META[settings.activeInputType];
    if (entry.kind === 'text') {
      handleInsertText(entry.content);
      setRoute('studio');
      showBanner(`Inserted “${entry.title}”.`);
      return;
    }

    const imageUrl = entry.imageBlobKey ? imageBlobCache[entry.imageBlobKey] : undefined;
    if (!meta.acceptsImages) {
      setRoute('studio');
      showBanner(
        `${meta.label} fields do not accept inline images. Android falls back to a share sheet (switch to Rich Chat to test commitContent()).`
      );
      return;
    }

    if (!imageUrl) {
      showBanner('Image data unavailable in local storage.');
      return;
    }

    setMessages((prev) => [
      ...prev,
      {
        id: `msg_img_${Date.now()}`,
        kind: 'image',
        text: '',
        imageUrl,
        imageTitle: entry.title,
        fieldLabel: meta.label,
        timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      },
    ]);
    setRoute('studio');
    showBanner(`Inserted “${entry.title}” via simulated InputConnection.commitContent().`);
  };

  const handleTogglePin = (id: string) => {
    setClipboardEntries((prev) => {
      const target = prev.find((e) => e.id === id);
      if (!target) return prev;
      const nextPinned = !target.pinned;
      const maxOrder = prev.filter((e) => e.pinned).length;
      return prev.map((e) =>
        e.id === id
          ? {
              ...e,
              pinned: nextPinned,
              pinOrder: nextPinned ? maxOrder : 0,
              expiresAt:
                nextPinned || settings.clipboardExpiryHours === 0
                  ? null
                  : Date.now() + settings.clipboardExpiryHours * 60 * 60 * 1000,
            }
          : e
      );
    });
  };

  const handleMovePin = (id: string, dir: -1 | 1) => {
    setClipboardEntries((prev) => {
      const pinned = prev
        .filter((e) => e.pinned)
        .sort((a, b) => a.pinOrder - b.pinOrder);
      const idx = pinned.findIndex((e) => e.id === id);
      const target = idx + dir;
      if (idx < 0 || target < 0 || target >= pinned.length) return prev;
      [pinned[idx], pinned[target]] = [pinned[target], pinned[idx]];
      const orderMap = new Map(pinned.map((e, i) => [e.id, i]));
      return prev.map((e) => (e.pinned ? { ...e, pinOrder: orderMap.get(e.id) ?? 0 } : e));
    });
  };

  const handleDeleteEntries = (ids: string[]) => {
    const idSet = new Set(ids);
    clipboardEntries.forEach((e) => {
      if (idSet.has(e.id) && e.imageBlobKey) {
        void deleteLocalBlob(e.imageBlobKey).catch(() => {});
      }
    });
    setClipboardEntries((prev) => prev.filter((e) => !idSet.has(e.id)));
  };

  const handleClearHistory = () => {
    clipboardEntries.forEach((e) => {
      if (!e.pinned && e.imageBlobKey) {
        void deleteLocalBlob(e.imageBlobKey).catch(() => {});
      }
    });
    setClipboardEntries((prev) => prev.filter((e) => e.pinned));
  };

  const handleUpdateTheme = (updated: KeyboardTheme) => {
    setThemes((prev) => prev.map((t) => (t.id === updated.id ? updated : t)));
  };

  const handleCreateCustomTheme = (name: string, base: KeyboardTheme) => {
    const id = `custom_${Date.now()}`;
    const copy: KeyboardTheme = { ...base, id, name, isPreset: false };
    setThemes((prev) => [...prev, copy]);
    updateSettings({ activeThemeId: id });
  };

  const handleDeleteCustomTheme = (themeId: string) => {
    setThemes((prev) => {
      const next = prev.filter((t) => t.id !== themeId);
      if (settings.activeThemeId === themeId && next[0]) {
        updateSettings({ activeThemeId: next[0].id });
      }
      return next;
    });
  };

  const handleResetPresetTheme = (themeId: string) => {
    const original = PRESET_THEMES.find((t) => t.id === themeId);
    if (!original) return;
    setThemes((prev) => prev.map((t) => (t.id === themeId ? { ...original } : t)));
  };

  const handleAddPersonalWord = (word: string) => {
    if (incognitoActive || INPUT_TYPE_META[settings.activeInputType].isSensitive) return;
    setPersonalDictionary((prev) => (prev.includes(word) ? prev : [word, ...prev]));
  };

  const handleWipeAllLocalData = () => {
    Object.values(STORAGE_KEYS).forEach((k) => localStorage.removeItem(k));
    void clearAllVaultBlobs().catch(() => {});
    setSettings(DEFAULT_SETTINGS);
    setThemes(PRESET_THEMES);
    setClipboardEntries([]);
    setFolders(DEFAULT_FOLDERS);
    setShortcuts(DEFAULT_SHORTCUTS);
    setPersonalDictionary([]);
    setImageBlobCache({});
    setMessages([]);
    setTextValue('');
    setSelectionStart(0);
    setSelectionEnd(0);
    showBanner('All local data cleared.');
  };

  const handleExportZip = async () => {
    setExporting(true);
    try {
      const zip = new JSZip();
      for (const file of ANDROID_PROJECT_FILES) {
        zip.file(file.path, file.content);
      }
      zip.file(
        'themes/active-kora-theme.json',
        JSON.stringify(activeTheme, null, 2)
      );
      zip.file(
        'shortcuts/exported-shortcuts.json',
        JSON.stringify(shortcuts, null, 2)
      );
      const blob = await zip.generateAsync({ type: 'blob' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'kora-keys-android.zip';
      a.click();
      URL.revokeObjectURL(url);
      showBanner('Exported kora-keys-android.zip (includes Kotlin source, docs, theme & shortcuts).');
    } catch {
      showBanner('Could not generate ZIP export in this browser context.');
    } finally {
      setExporting(false);
    }
  };

  return (
    <div className="min-h-screen bg-[var(--canvas)] text-[var(--ink)]">
      <TopNav
        route={route}
        onNavigate={setRoute}
        onExportZip={handleExportZip}
        exporting={exporting}
      />

      <main className="kora-panel-enter">
        {route === 'studio' && (
          <StudioView
            theme={activeTheme}
            allThemes={themes}
            settings={settings}
            clipboardEntries={clipboardEntries}
            imageBlobCache={imageBlobCache}
            shortcuts={shortcuts}
            personalDictionary={personalDictionary}
            textValue={textValue}
            selectionStart={selectionStart}
            selectionEnd={selectionEnd}
            incognitoActive={incognitoActive}
            messages={messages}
            lastAutocorrect={lastAutocorrect}
            statusBanner={statusBanner}
            onTextChange={(next, start, end) => {
              setTextValue(next);
              setSelectionStart(start);
              setSelectionEnd(end);
            }}
            onInsertText={handleInsertText}
            onReplaceBeforeCursor={handleReplaceBeforeCursor}
            onBackspace={handleBackspace}
            onEnter={handleEnter}
            onMoveCursor={handleMoveCursor}
            onSelectAll={handleSelectAll}
            onCopyToClipboard={handleCopyToClipboard}
            onCutSelection={handleCutSelection}
            onPasteClipboard={handlePasteClipboard}
            onUndoAutocorrect={handleUndoAutocorrect}
            onUpdateSettings={updateSettings}
            onUpdateSoundEnabled={(enabled) => updateSound({ enabled })}
            onToggleIncognito={() => setIncognitoActive((p) => !p)}
            onAddPersonalWord={handleAddPersonalWord}
            onOpenSettings={() => setRoute('settings')}
            onOpenFullClipboard={() => setRoute('clipboard')}
            onOpenThemes={() => setRoute('themes')}
            onClearMessages={() => setMessages([])}
            onToggleShellAppearance={() =>
              updateSettings({
                shellAppearance: settings.shellAppearance === 'dark' ? 'light' : 'dark',
              })
            }
            onOpenOnboarding={() => setOnboardingOpen(true)}
          />
        )}

        {route === 'themes' && (
          <ThemesView
            activeTheme={activeTheme}
            allThemes={themes}
            settings={settings}
            clipboardEntries={clipboardEntries}
            imageBlobCache={imageBlobCache}
            shortcuts={shortcuts}
            personalDictionary={personalDictionary}
            onSelectTheme={(themeId) => updateSettings({ activeThemeId: themeId })}
            onUpdateTheme={handleUpdateTheme}
            onCreateCustomTheme={handleCreateCustomTheme}
            onDeleteCustomTheme={handleDeleteCustomTheme}
            onResetPresetTheme={handleResetPresetTheme}
            onUpdateSettings={updateSettings}
          />
        )}

        {route === 'clipboard' && (
          <ClipboardView
            entries={clipboardEntries}
            folders={folders}
            imageBlobCache={imageBlobCache}
            activeInputType={settings.activeInputType}
            historyLimit={settings.clipboardHistoryLimit}
            expiryHours={settings.clipboardExpiryHours}
            encryptEnabled={settings.encryptSensitiveClips}
            onAddTextClip={(t, c, f, p) => {
              void addTextClip(t, c, f, p);
            }}
            onImportImage={handleImportImage}
            onTogglePin={handleTogglePin}
            onMovePin={handleMovePin}
            onToggleFavorite={(id) =>
              setClipboardEntries((prev) =>
                prev.map((e) => (e.id === id ? { ...e, favorite: !e.favorite } : e))
              )
            }
            onUpdateEntry={(id, patch) =>
              setClipboardEntries((prev) =>
                prev.map((e) =>
                  e.id === id
                    ? {
                        ...e,
                        ...patch,
                        category:
                          e.kind === 'text' && patch.content
                            ? detectClipboardCategory(patch.content)
                            : e.category,
                      }
                    : e
                )
              )
            }
            onDeleteEntries={handleDeleteEntries}
            onClearHistory={handleClearHistory}
            onAddFolder={(name) =>
              setFolders((prev) => [...prev, { id: `folder_${Date.now()}`, name }])
            }
            onDeleteFolder={(id) => {
              setFolders((prev) => prev.filter((f) => f.id !== id));
              setClipboardEntries((prev) =>
                prev.map((e) => (e.folderId === id ? { ...e, folderId: null } : e))
              );
            }}
            onPasteToStudio={handlePasteClipboard}
          />
        )}

        {route === 'settings' && (
          <SettingsView
            settings={settings}
            shortcuts={shortcuts}
            personalDictionary={personalDictionary}
            onUpdateSettings={updateSettings}
            onUpdateSound={updateSound}
            onAddShortcut={(sc) =>
              setShortcuts((prev) => [{ ...sc, id: `sc_${Date.now()}` }, ...prev])
            }
            onDeleteShortcut={(id) =>
              setShortcuts((prev) => prev.filter((s) => s.id !== id))
            }
            onImportShortcuts={(items) => setShortcuts((prev) => [...items, ...prev])}
            onAddPersonalWord={handleAddPersonalWord}
            onRemovePersonalWord={(word) =>
              setPersonalDictionary((prev) => prev.filter((w) => w !== word))
            }
            onClearPersonalDictionary={() => setPersonalDictionary([])}
            onClearClipboardHistory={handleClearHistory}
            onWipeAllLocalData={handleWipeAllLocalData}
            onOpenOnboarding={() => setOnboardingOpen(true)}
          />
        )}

        {route === 'docs' && (
          <AndroidDocsView onExportZip={handleExportZip} exporting={exporting} />
        )}
      </main>

      <OnboardingModal
        open={onboardingOpen}
        settings={settings}
        allThemes={themes}
        onClose={() => setOnboardingOpen(false)}
        onComplete={() => updateSettings({ onboardingCompleted: true })}
        onUpdateSettings={updateSettings}
        onUpdateSound={updateSound}
      />

      {/* Quiet local footer */}
      <footer className="mt-12 border-t border-[var(--hairline)] py-6">
        <div className="mx-auto flex max-w-[1400px] flex-col items-start justify-between gap-2 px-4 text-[12px] text-[var(--ink-muted)] sm:flex-row sm:items-center sm:px-6">
          <span>Kora Keys · Offline-first · Zero Firebase · Permissive licenses only</span>
          <span>Local browser storage active for themes, clipboard vault, shortcuts, and dictionary</span>
        </div>
      </footer>
    </div>
  );
}
