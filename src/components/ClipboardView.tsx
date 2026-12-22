import {
  ArrowDown,
  ArrowUp,
  Check,
  Copy,
  Download,
  Edit3,
  FolderPlus,
  ImagePlus,
  Lock,
  Pin,
  Plus,
  Search,
  Send,
  Star,
  Trash2,
  X,
} from 'lucide-react';
import { useMemo, useRef, useState } from 'react';
import { INPUT_TYPE_META } from '../data/keyboardLayouts';
import { formatBytes, formatRelativeTime } from '../lib/storage';
import type {
  ClipboardCategory,
  ClipboardEntry,
  ClipboardFolder,
  InputFieldType,
} from '../types';

interface ClipboardViewProps {
  entries: ClipboardEntry[];
  folders: ClipboardFolder[];
  imageBlobCache: Record<string, string>;
  activeInputType: InputFieldType;
  historyLimit: number;
  expiryHours: number;
  encryptEnabled: boolean;
  onAddTextClip: (title: string, content: string, folderId: string | null, pinned: boolean) => void;
  onImportImage: (file: File, title?: string) => void;
  onTogglePin: (id: string) => void;
  onMovePin: (id: string, dir: -1 | 1) => void;
  onToggleFavorite: (id: string) => void;
  onUpdateEntry: (id: string, patch: Partial<ClipboardEntry>) => void;
  onDeleteEntries: (ids: string[]) => void;
  onClearHistory: () => void;
  onAddFolder: (name: string) => void;
  onDeleteFolder: (id: string) => void;
  onPasteToStudio: (entry: ClipboardEntry) => void;
}

type FilterKey = 'all' | 'pinned' | 'favorites' | ClipboardCategory;

export function ClipboardView({
  entries,
  folders,
  imageBlobCache,
  activeInputType,
  historyLimit,
  expiryHours,
  encryptEnabled,
  onAddTextClip,
  onImportImage,
  onTogglePin,
  onMovePin,
  onToggleFavorite,
  onUpdateEntry,
  onDeleteEntries,
  onClearHistory,
  onAddFolder,
  onDeleteFolder,
  onPasteToStudio,
}: ClipboardViewProps) {
  const fileRef = useRef<HTMLInputElement>(null);
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState<FilterKey>('all');
  const [folderFilter, setFolderFilter] = useState<string>('all');
  const [sortBy, setSortBy] = useState<'newest' | 'oldest' | 'title'>('newest');
  const [selectedIds, setSelectedIds] = useState<string[]>([]);
  const [editingEntry, setEditingEntry] = useState<ClipboardEntry | null>(null);
  const [previewEntry, setPreviewEntry] = useState<ClipboardEntry | null>(null);
  const [newClipTitle, setNewClipTitle] = useState('');
  const [newClipContent, setNewClipContent] = useState('');
  const [newClipFolder, setNewClipFolder] = useState<string>('');
  const [newFolderName, setNewFolderName] = useState('');
  const [showAddForm, setShowAddForm] = useState(false);
  const [copiedId, setCopiedId] = useState<string | null>(null);

  const acceptsImages = INPUT_TYPE_META[activeInputType].acceptsImages;

  const pinnedEntries = useMemo(
    () =>
      entries
        .filter((e) => e.pinned)
        .sort((a, b) => a.pinOrder - b.pinOrder),
    [entries]
  );

  const filteredEntries = useMemo(() => {
    const q = search.trim().toLowerCase();
    return entries
      .filter((e) => {
        if (filter === 'pinned' && !e.pinned) return false;
        if (filter === 'favorites' && !e.favorite) return false;
        if (
          filter !== 'all' &&
          filter !== 'pinned' &&
          filter !== 'favorites' &&
          e.category !== filter
        ) {
          return false;
        }
        if (folderFilter !== 'all' && e.folderId !== folderFilter) return false;
        if (q) {
          return (
            e.title.toLowerCase().includes(q) ||
            e.content.toLowerCase().includes(q) ||
            e.category.toLowerCase().includes(q)
          );
        }
        return true;
      })
      .sort((a, b) => {
        if (a.pinned !== b.pinned) return a.pinned ? -1 : 1;
        if (a.pinned && b.pinned && sortBy === 'newest') return a.pinOrder - b.pinOrder;
        if (sortBy === 'title') return a.title.localeCompare(b.title);
        if (sortBy === 'oldest') return a.createdAt - b.createdAt;
        return b.createdAt - a.createdAt;
      });
  }, [entries, filter, folderFilter, search, sortBy]);

  const toggleSelect = (id: string) => {
    setSelectedIds((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]
    );
  };

  const handleCopyAgain = async (entry: ClipboardEntry) => {
    if (entry.kind === 'text') {
      try {
        await navigator.clipboard.writeText(entry.content);
      } catch {
        // Clipboard permission restricted in iframe
      }
      setCopiedId(entry.id);
      window.setTimeout(() => setCopiedId(null), 1600);
    }
  };

  const handleImageInput = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files ?? []);
    files.forEach((f) => {
      if (f.type.startsWith('image/')) {
        onImportImage(f);
      }
    });
    e.target.value = '';
  };

  return (
    <div className="mx-auto max-w-[1400px] px-4 py-6 sm:px-6 lg:py-8">
      <div className="mb-6 flex flex-col gap-4 border-b border-[var(--hairline)] pb-5 md:flex-row md:items-end md:justify-between">
        <div>
          <p className="text-[12px] text-[var(--ink-muted)] tabular-nums">
            Local vault · {pinnedEntries.length} pinned · {entries.length - pinnedEntries.length} history · Limit {historyLimit} · Expiry {expiryHours === 0 ? 'Never' : `${expiryHours}h`}
            {encryptEnabled ? ' · AES-GCM encrypted' : ''}
          </p>
          <h1 className="mt-1 text-[28px] font-semibold tracking-tight text-[var(--ink)] sm:text-[32px]">
            Clipboard vault
          </h1>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <input
            ref={fileRef}
            type="file"
            accept="image/png,image/jpeg,image/webp,image/gif"
            multiple
            onChange={handleImageInput}
            className="hidden"
          />
          <button
            type="button"
            onClick={() => fileRef.current?.click()}
            className="inline-flex items-center gap-1.5 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3.5 py-2 text-[13px] font-medium text-[var(--ink)] whitespace-nowrap hover:bg-[var(--surface-subtle)]"
          >
            <ImagePlus className="h-4 w-4" />
            Import screenshot
          </button>
          <button
            type="button"
            onClick={() => setShowAddForm((prev) => !prev)}
            className="inline-flex items-center gap-1.5 rounded-md bg-[var(--action-bg)] px-3.5 py-2 text-[13px] font-semibold text-[var(--action-fg)] whitespace-nowrap hover:opacity-90"
          >
            <Plus className="h-4 w-4" />
            New clip
          </button>
        </div>
      </div>

      {/* Add Text Clip Form */}
      {showAddForm && (
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!newClipContent.trim()) return;
            onAddTextClip(
              newClipTitle.trim() || newClipContent.trim().slice(0, 32),
              newClipContent,
              newClipFolder || null,
              false
            );
            setNewClipTitle('');
            setNewClipContent('');
            setNewClipFolder('');
            setShowAddForm(false);
          }}
          className="mb-6 rounded-lg border border-[var(--hairline)] bg-[var(--surface)] p-4"
        >
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
            <input
              type="text"
              value={newClipTitle}
              onChange={(e) => setNewClipTitle(e.target.value)}
              placeholder="Optional title"
              className="rounded-md border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2 text-[13px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
            />
            <select
              value={newClipFolder}
              onChange={(e) => setNewClipFolder(e.target.value)}
              className="rounded-md border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2 text-[13px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
            >
              <option value="">No folder</option>
              {folders.map((f) => (
                <option key={f.id} value={f.id}>
                  {f.name}
                </option>
              ))}
            </select>
            <div className="flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowAddForm(false)}
                className="rounded-md border border-[var(--hairline)] px-3 py-2 text-[13px] text-[var(--ink-muted)] hover:text-[var(--ink)]"
              >
                Cancel
              </button>
              <button
                type="submit"
                className="rounded-md bg-[var(--action-bg)] px-4 py-2 text-[13px] font-semibold text-[var(--action-fg)]"
              >
                Save locally
              </button>
            </div>
          </div>
          <textarea
            rows={3}
            required
            value={newClipContent}
            onChange={(e) => setNewClipContent(e.target.value)}
            placeholder="Paste text, link, email, address, or snippet. Type is detected locally."
            className="mt-3 w-full rounded-md border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2 text-[13px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
          />
        </form>
      )}

      {/* Honest Android Screenshot Limitation Note */}
      <div className="mb-6 border-b border-[var(--hairline)] pb-4 text-[13px] leading-relaxed text-[var(--ink-muted)]">
        <strong className="font-medium text-[var(--ink)]">How screenshot import works:</strong>{' '}
        Android screenshot apps vary by manufacturer and do not universally copy new screenshots to
        the system clipboard. Kora Keys never uses screen recording, Accessibility Services, or
        hidden gallery monitoring. Import screenshots explicitly via Share, Photo Picker, or the
        file picker above. Current studio field ({INPUT_TYPE_META[activeInputType].label}):{' '}
        <span className="font-medium text-[var(--ink)]">
          {acceptsImages
            ? 'accepts image insertion via commitContent().'
            : 'plain text only — image paste triggers a share/download fallback.'}
        </span>
      </div>

      {/* Main Split: Folders Sidebar + Vault Table/Grid */}
      <div className="grid grid-cols-1 gap-8 lg:grid-cols-12">
        <aside className="lg:col-span-3 space-y-6">
          <div>
            <h2 className="mb-2 text-[13px] font-semibold text-[var(--ink)]">Collections</h2>
            <div className="flex flex-col divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
              <button
                type="button"
                onClick={() => setFolderFilter('all')}
                className={`flex items-center justify-between py-2.5 text-left text-[13px] ${
                  folderFilter === 'all' ? 'font-semibold text-[var(--ink)]' : 'text-[var(--ink-muted)] hover:text-[var(--ink)]'
                }`}
              >
                <span>All collections</span>
                <span className="tabular-nums text-[12px]">{entries.length}</span>
              </button>
              {folders.map((folder) => {
                const count = entries.filter((e) => e.folderId === folder.id).length;
                return (
                  <div key={folder.id} className="flex items-center justify-between py-2">
                    <button
                      type="button"
                      onClick={() => setFolderFilter(folder.id)}
                      className={`flex-1 truncate text-left text-[13px] ${
                        folderFilter === folder.id
                          ? 'font-semibold text-[var(--ink)]'
                          : 'text-[var(--ink-muted)] hover:text-[var(--ink)]'
                      }`}
                    >
                      {folder.name}
                    </button>
                    <div className="flex items-center gap-2 shrink-0">
                      <span className="tabular-nums text-[12px] text-[var(--ink-muted)]">{count}</span>
                      <button
                        type="button"
                        aria-label={`Delete folder ${folder.name}`}
                        onClick={() => {
                          if (folderFilter === folder.id) setFolderFilter('all');
                          onDeleteFolder(folder.id);
                        }}
                        className="p-1 text-[var(--ink-muted)] hover:text-red-700 dark:hover:text-red-400"
                      >
                        <X className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                if (!newFolderName.trim()) return;
                onAddFolder(newFolderName.trim());
                setNewFolderName('');
              }}
              className="mt-3 flex gap-1.5"
            >
              <input
                type="text"
                value={newFolderName}
                onChange={(e) => setNewFolderName(e.target.value)}
                placeholder="New folder…"
                className="min-w-0 flex-1 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-2.5 py-1.5 text-[12px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
              />
              <button
                type="submit"
                aria-label="Create folder"
                className="inline-flex h-[34px] w-[34px] shrink-0 items-center justify-center rounded-md border border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
              >
                <FolderPlus className="h-4 w-4" />
              </button>
            </form>
          </div>

          <div className="space-y-2 border-t border-[var(--hairline)] pt-4">
            <button
              type="button"
              onClick={onClearHistory}
              className="w-full rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[13px] font-medium text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
            >
              Clear history (keep pins)
            </button>
            {selectedIds.length > 0 && (
              <button
                type="button"
                onClick={() => {
                  onDeleteEntries(selectedIds);
                  setSelectedIds([]);
                }}
                className="w-full rounded-md border border-red-300 bg-red-50 px-3 py-2 text-[13px] font-medium text-red-800 dark:border-red-900 dark:bg-red-950/40 dark:text-red-300"
              >
                Delete selected ({selectedIds.length})
              </button>
            )}
          </div>
        </aside>

        <div className="lg:col-span-9">
          {/* Search, Category Filter & Sort */}
          <div className="mb-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div className="relative flex-1 max-w-md">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--ink-muted)]" />
              <input
                type="search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search titles, text, links, emails…"
                className="w-full rounded-md border border-[var(--hairline)] bg-[var(--surface)] py-2 pl-9 pr-3 text-[13px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
              />
            </div>
            <select
              aria-label="Sort clipboard entries"
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value as 'newest' | 'oldest' | 'title')}
              className="rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-3 py-2 text-[13px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
            >
              <option value="newest">Newest first</option>
              <option value="oldest">Oldest first</option>
              <option value="title">Title A–Z</option>
            </select>
          </div>

          <div className="mb-5 flex items-center gap-1 overflow-x-auto rounded-lg bg-[var(--surface-subtle)] p-1">
            {(
              [
                ['all', 'All'],
                ['pinned', 'Pinned'],
                ['favorites', 'Favorites'],
                ['image', 'Images'],
                ['link', 'Links'],
                ['email', 'Emails'],
                ['address', 'Addresses'],
                ['snippet', 'Snippets'],
                ['text', 'Text'],
              ] as [FilterKey, string][]
            ).map(([key, label]) => (
              <button
                key={key}
                type="button"
                onClick={() => setFilter(key)}
                className={`rounded-md px-3 py-1.5 text-[12px] whitespace-nowrap transition-colors ${
                  filter === key
                    ? 'bg-[var(--surface)] font-semibold text-[var(--ink)] shadow-sm'
                    : 'text-[var(--ink-muted)] hover:text-[var(--ink)]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          {/* Entries List */}
          {filteredEntries.length === 0 ? (
            <div className="rounded-lg border border-[var(--hairline)] bg-[var(--surface)] py-12 text-center">
              <p className="text-[14px] font-medium text-[var(--ink)]">No matching clipboard entries</p>
              <p className="mt-1 text-[13px] text-[var(--ink-muted)]">
                Add a text snippet or import a local screenshot to store it privately here.
              </p>
            </div>
          ) : (
            <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
              {filteredEntries.map((entry) => {
                const selected = selectedIds.includes(entry.id);
                const imgUrl = entry.imageBlobKey ? imageBlobCache[entry.imageBlobKey] : undefined;
                const folderName = entry.folderId
                  ? folders.find((f) => f.id === entry.folderId)?.name
                  : null;

                return (
                  <article
                    key={entry.id}
                    className={`flex flex-col gap-3 py-4 sm:flex-row sm:items-start sm:justify-between ${
                      selected ? 'bg-[var(--surface-subtle)]/70 -mx-2 px-2 rounded-md' : ''
                    }`}
                  >
                    <div className="flex min-w-0 flex-1 items-start gap-3">
                      <input
                        type="checkbox"
                        aria-label={`Select ${entry.title}`}
                        checked={selected}
                        onChange={() => toggleSelect(entry.id)}
                        className="mt-1 h-4 w-4 shrink-0 accent-[var(--ink)]"
                      />

                      {entry.kind === 'image' && (
                        <button
                          type="button"
                          onClick={() => setPreviewEntry(entry)}
                          className="h-14 w-14 shrink-0 overflow-hidden rounded-md border border-[var(--hairline)] bg-[var(--surface-subtle)]"
                        >
                          {imgUrl ? (
                            <img
                              src={imgUrl}
                              alt={entry.title}
                              referrerPolicy="no-referrer"
                              className="h-full w-full object-cover"
                            />
                          ) : (
                            <span className="flex h-full w-full items-center justify-center text-[10px] text-[var(--ink-muted)]">
                              IMG
                            </span>
                          )}
                        </button>
                      )}

                      <div className="min-w-0 flex-1">
                        <div className="flex flex-wrap items-center gap-x-2 gap-y-0.5">
                          <h3 className="text-[14px] font-semibold text-[var(--ink)]">
                            {entry.title}
                          </h3>
                          <span className="text-[12px] text-[var(--ink-muted)]">
                            {entry.category}
                            {folderName ? ` · ${folderName}` : ''}
                            {entry.pinned ? ' · Pinned' : ''}
                            {entry.encrypted ? ' · Encrypted' : ''}
                            {` · ${formatRelativeTime(entry.createdAt)}`}
                          </span>
                        </div>
                        {entry.kind === 'image' ? (
                          <p className="mt-1 text-[13px] text-[var(--ink-muted)] tabular-nums">
                            {entry.imageMime ?? 'image'}
                            {entry.imageDimensions ? ` · ${entry.imageDimensions}` : ''}
                            {entry.imageSizeBytes ? ` · ${formatBytes(entry.imageSizeBytes)}` : ''}
                          </p>
                        ) : (
                          <p className="mt-1 line-clamp-2 break-words text-[13px] text-[var(--ink-muted)]">
                            {entry.content}
                          </p>
                        )}
                      </div>
                    </div>

                    {/* Item Actions */}
                    <div className="flex flex-wrap items-center gap-1 pl-7 sm:pl-0 shrink-0">
                      <button
                        type="button"
                        onClick={() => onPasteToStudio(entry)}
                        title={
                          entry.kind === 'image' && !acceptsImages
                            ? 'Test unsupported-field fallback in studio'
                            : 'Insert into studio field'
                        }
                        className="inline-flex items-center gap-1 rounded-md border border-[var(--hairline)] bg-[var(--surface)] px-2.5 py-1.5 text-[12px] font-medium text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                      >
                        <Send className="h-3.5 w-3.5" />
                        {entry.kind === 'image' && !acceptsImages ? 'Try insert' : 'Insert'}
                      </button>

                      {entry.kind === 'text' && (
                        <button
                          type="button"
                          onClick={() => handleCopyAgain(entry)}
                          title="Copy text"
                          className="inline-flex h-8 w-8 items-center justify-center rounded-md text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                        >
                          {copiedId === entry.id ? (
                            <Check className="h-4 w-4" />
                          ) : (
                            <Copy className="h-4 w-4" />
                          )}
                        </button>
                      )}

                      <button
                        type="button"
                        aria-label={entry.pinned ? 'Unpin entry' : 'Pin entry'}
                        onClick={() => onTogglePin(entry.id)}
                        className={`inline-flex h-8 w-8 items-center justify-center rounded-md ${
                          entry.pinned
                            ? 'bg-[var(--action-bg)] text-[var(--action-fg)]'
                            : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]'
                        }`}
                      >
                        <Pin className="h-3.5 w-3.5" />
                      </button>

                      {entry.pinned && (
                        <>
                          <button
                            type="button"
                            aria-label="Move pin up"
                            onClick={() => onMovePin(entry.id, -1)}
                            className="inline-flex h-8 w-7 items-center justify-center rounded-md text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                          >
                            <ArrowUp className="h-3.5 w-3.5" />
                          </button>
                          <button
                            type="button"
                            aria-label="Move pin down"
                            onClick={() => onMovePin(entry.id, 1)}
                            className="inline-flex h-8 w-7 items-center justify-center rounded-md text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                          >
                            <ArrowDown className="h-3.5 w-3.5" />
                          </button>
                        </>
                      )}

                      <button
                        type="button"
                        aria-label={entry.favorite ? 'Remove favorite' : 'Favorite entry'}
                        onClick={() => onToggleFavorite(entry.id)}
                        className={`inline-flex h-8 w-8 items-center justify-center rounded-md ${
                          entry.favorite
                            ? 'text-[var(--ink)]'
                            : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]'
                        }`}
                      >
                        <Star className={`h-3.5 w-3.5 ${entry.favorite ? 'fill-current' : ''}`} />
                      </button>

                      <button
                        type="button"
                        aria-label="Edit entry"
                        onClick={() => setEditingEntry(entry)}
                        className="inline-flex h-8 w-8 items-center justify-center rounded-md text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                      >
                        <Edit3 className="h-3.5 w-3.5" />
                      </button>

                      <button
                        type="button"
                        aria-label="Delete entry"
                        onClick={() => onDeleteEntries([entry.id])}
                        className="inline-flex h-8 w-8 items-center justify-center rounded-md text-[var(--ink-muted)] hover:bg-red-50 hover:text-red-700 dark:hover:bg-red-950/40 dark:hover:text-red-400"
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  </article>
                );
              })}
            </div>
          )}

          {encryptEnabled && (
            <p className="mt-4 flex items-center gap-1.5 text-[12px] text-[var(--ink-muted)]">
              <Lock className="h-3.5 w-3.5" />
              New text clips store an AES-256-GCM ciphertext payload using a non-extractable Web Crypto key stored separately in IndexedDB (mirroring Android Keystore separation).
            </p>
          )}
        </div>
      </div>

      {/* Edit Modal */}
      {editingEntry && (
        <div
          role="dialog"
          aria-modal="true"
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4"
        >
          <div className="w-full max-w-lg rounded-xl border border-[var(--hairline)] bg-[var(--surface)] p-5 shadow-xl">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-[16px] font-semibold text-[var(--ink)]">Edit clipboard entry</h2>
              <button
                type="button"
                aria-label="Close"
                onClick={() => setEditingEntry(null)}
                className="p-1 text-[var(--ink-muted)] hover:text-[var(--ink)]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="space-y-3">
              <div>
                <label className="mb-1 block text-[12px] text-[var(--ink-muted)]">Title</label>
                <input
                  type="text"
                  value={editingEntry.title}
                  onChange={(e) => setEditingEntry({ ...editingEntry, title: e.target.value })}
                  className="w-full rounded-md border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2 text-[13px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
                />
              </div>
              <div>
                <label className="mb-1 block text-[12px] text-[var(--ink-muted)]">Collection</label>
                <select
                  value={editingEntry.folderId ?? ''}
                  onChange={(e) =>
                    setEditingEntry({ ...editingEntry, folderId: e.target.value || null })
                  }
                  className="w-full rounded-md border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2 text-[13px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
                >
                  <option value="">No folder</option>
                  {folders.map((f) => (
                    <option key={f.id} value={f.id}>
                      {f.name}
                    </option>
                  ))}
                </select>
              </div>
              {editingEntry.kind === 'text' && (
                <div>
                  <label className="mb-1 block text-[12px] text-[var(--ink-muted)]">Content</label>
                  <textarea
                    rows={4}
                    value={editingEntry.content}
                    onChange={(e) =>
                      setEditingEntry({ ...editingEntry, content: e.target.value })
                    }
                    className="w-full rounded-md border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2 text-[13px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
                  />
                </div>
              )}
            </div>
            <div className="mt-5 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setEditingEntry(null)}
                className="rounded-md border border-[var(--hairline)] px-3.5 py-2 text-[13px] text-[var(--ink-muted)]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onUpdateEntry(editingEntry.id, {
                    title: editingEntry.title,
                    folderId: editingEntry.folderId,
                    content: editingEntry.content,
                  });
                  setEditingEntry(null);
                }}
                className="rounded-md bg-[var(--action-bg)] px-4 py-2 text-[13px] font-semibold text-[var(--action-fg)]"
              >
                Save changes
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Image Preview Modal */}
      {previewEntry && (
        <div
          role="dialog"
          aria-modal="true"
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4"
          onClick={() => setPreviewEntry(null)}
        >
          <div
            className="w-full max-w-2xl overflow-hidden rounded-xl border border-[var(--hairline)] bg-[var(--surface)] shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between border-b border-[var(--hairline)] px-4 py-3">
              <div>
                <h3 className="text-[15px] font-semibold text-[var(--ink)]">{previewEntry.title}</h3>
                <p className="text-[12px] text-[var(--ink-muted)] tabular-nums">
                  {previewEntry.imageMime} · {previewEntry.imageDimensions} · {formatBytes(previewEntry.imageSizeBytes)}
                </p>
              </div>
              <button
                type="button"
                aria-label="Close preview"
                onClick={() => setPreviewEntry(null)}
                className="p-1.5 text-[var(--ink-muted)] hover:text-[var(--ink)]"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <div className="flex max-h-[60vh] items-center justify-center bg-[var(--canvas)] p-4">
              {previewEntry.imageBlobKey && imageBlobCache[previewEntry.imageBlobKey] ? (
                <img
                  src={imageBlobCache[previewEntry.imageBlobKey]}
                  alt={previewEntry.title}
                  referrerPolicy="no-referrer"
                  className="max-h-[55vh] rounded object-contain"
                />
              ) : (
                <p className="text-[13px] text-[var(--ink-muted)]">Image blob unavailable</p>
              )}
            </div>
            <div className="flex flex-wrap items-center justify-between gap-2 border-t border-[var(--hairline)] px-4 py-3">
              <a
                href={
                  previewEntry.imageBlobKey ? imageBlobCache[previewEntry.imageBlobKey] : '#'
                }
                download={`${previewEntry.title}.png`}
                className="inline-flex items-center gap-1.5 rounded-md border border-[var(--hairline)] px-3 py-2 text-[13px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
              >
                <Download className="h-4 w-4" />
                Save / share copy
              </a>
              <button
                type="button"
                onClick={() => {
                  onPasteToStudio(previewEntry);
                  setPreviewEntry(null);
                }}
                className="rounded-md bg-[var(--action-bg)] px-4 py-2 text-[13px] font-semibold text-[var(--action-fg)]"
              >
                {acceptsImages ? 'Insert via commitContent()' : 'Test fallback in Studio'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
